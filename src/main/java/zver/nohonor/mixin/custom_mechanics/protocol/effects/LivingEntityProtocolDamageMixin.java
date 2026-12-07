package zver.nohonor.mixin.custom_mechanics.protocol.effects;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zver.nohonor.custom_mechanics.protocol.ProtocolManager;
import zver.nohonor.effect.custom.BleedingEffect;
import zver.nohonor.protocol.ModProtocols;
import zver.nohonor.protocol.effect.util.AttackContext;

@Mixin(LivingEntity.class)
public abstract class LivingEntityProtocolDamageMixin {

    //ПРОТОКОЛЫ: слежение за ударом игрока - нужно хуку "после урона" (ProtocolEffect.afterDamageDealt).
    //Заполняется в самом начале hurtServer, очищается в самом конце. Живёт на жертве, а не в static: у каждой цели своё
    @Unique
    private ServerPlayer nohonor$hitAttacker;
    //урон удара на входе в ваниль-расчёт (с бонусами самого бьющего, до срезов жертвы и до брони)
    @Unique
    private float nohonor$hitDamage;
    //здоровье + золотые сердца жертвы ДО удара: разница с "после" = сколько цель реально потеряла
    @Unique
    private float nohonor$hitTotalBefore;
    //урон на входе в расчёт брони (getDamageAfterArmorAbsorb): нужен хуку "пробитие брони" - ваниль перезаписывает аргумент
    @Unique
    private float nohonor$armorInput;

    //ПРОТОКОЛЫ: эффекты, которые ОТМЕНЯЮТ входящий урон игрока целиком (ProtocolEffect.allowIncomingDamage).
    //Самое начало hurtServer: нет ни потери здоровья, ни вспышки, ни отбрасывания, ни окна неуязвимости.
    //Cancellable-инжект на жертве-игроке; чужие инжекты на этом методе ему не мешают
    @Inject(method = "hurtServer", at = @At("HEAD"), cancellable = true)
    private void nohonor$protocolDamageGate(ServerLevel level, DamageSource source, float amount,
                                            CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof ServerPlayer victim && !ProtocolManager.allowIncomingDamage(victim, source, amount)) {
            cir.setReturnValue(false);
        }
    }

    //ПРОТОКОЛЫ: эффекты, меняющие урон. Сначала исходящий урон игрока-атакующего, потом входящий урон игрока-жертвы
    //(порядок один и тот же всегда - важно для "плоских" прибавок против срезов).
    //Меняем аргумент amount в самом начале hurtServer (а не глубже, в actuallyHurt):
    //тогда изменённый урон честно проходит окно неуязвимости (lastHurt), броню, чары и Стойкость,
    //а бонус не прибавляется повторно к "разнице" урона внутри окна неуязвимости.
    //Не cancellable - с чужими cancellable-инжектами на этом методе не конфликтует.
    @ModifyVariable(method = "hurtServer", at = @At("HEAD"), argsOnly = true)
    private float nohonor$applyProtocolDamage(float amount, ServerLevel level, DamageSource source) {
        this.nohonor$hitAttacker = null;
        if (amount <= 0.0f) {
            return amount;
        }
        LivingEntity self = (LivingEntity) (Object) this;
        if (source.getEntity() instanceof ServerPlayer attacker) {
            amount = ProtocolManager.modifyDealtDamage(attacker, self, source, amount);
            //Запоминаем удар для хука "после урона" (урон самому себе не отслеживается)
            if (attacker != self) {
                this.nohonor$hitAttacker = attacker;
                this.nohonor$hitDamage = amount;
                this.nohonor$hitTotalBefore = self.getHealth() + self.getAbsorptionAmount();
            }
        }
        if (amount > 0.0f && self instanceof ServerPlayer victim) {
            amount = ProtocolManager.modifyIncomingDamage(victim, source, amount);
        }
        return amount;
    }

    //ПРОТОКОЛЫ: хуки "после урона". Самый конец hurtServer: если удар ПРОШЁЛ (hurtServer вернул true), то
    //  1) бьющему игроку: сколько урона нанесено и сколько цель реально потеряла (здоровье + золотые сердца) - afterDamageDealt;
    //  2) игроку-жертве, если он жив: "тебя ударили" - afterDamageTaken. Он вызывается ПОСЛЕ хука бьющего,
    //     поэтому эффекты, которые удар только что наложил на жертву (Хрупкость от крита), жертва уже может снять.
    //Меряем по hurtServer, а не по actuallyHurt: у игрока-жертвы ваниль может подменять actuallyHurt, а hurtServer общий для всех
    @Inject(method = "hurtServer", at = @At("RETURN"))
    private void nohonor$afterProtocolDamage(ServerLevel level, DamageSource source, float amount,
                                             CallbackInfoReturnable<Boolean> cir) {
        ServerPlayer attacker = this.nohonor$hitAttacker;
        this.nohonor$hitAttacker = null;
        if (!cir.getReturnValue()) {
            return;
        }
        LivingEntity self = (LivingEntity) (Object) this;
        if (attacker != null) {
            float dealt = Math.max(0.0f, this.nohonor$hitTotalBefore - (self.getHealth() + self.getAbsorptionAmount()));
            ProtocolManager.afterDamageDealt(attacker, self, source, this.nohonor$hitDamage, dealt);
        }
        if (self instanceof ServerPlayer victim && victim.isAlive()) {
            ProtocolManager.afterDamageTaken(victim, source);
        }
    }

    //ПРОТОКОЛЫ: пробитие брони (ProtocolEffect.armorPenetration). Расчёт брони в ванили - getDamageAfterArmorAbsorb:
    //он перезаписывает аргумент урона, поэтому урон на входе запоминаем в самом начале, а в конце смешиваем "с бронёй" и "без брони":
    //результат = вход - (вход - с_бронёй) * (1 - игнор). Это ровно то, что делает ванильный Пролом (Breach).
    //Урон, который броню обходит (тег bypasses_armor, Чистый урон), сюда не доходит или возвращается без изменений
    @Inject(method = "getDamageAfterArmorAbsorb", at = @At("HEAD"))
    private void nohonor$rememberArmorInput(DamageSource source, float damage, CallbackInfoReturnable<Float> cir) {
        this.nohonor$armorInput = damage;
    }

    @Inject(method = "getDamageAfterArmorAbsorb", at = @At("RETURN"), cancellable = true)
    private void nohonor$armorPenetration(DamageSource source, float damage, CallbackInfoReturnable<Float> cir) {
        if (!(source.getEntity() instanceof ServerPlayer attacker)) {
            return;
        }
        LivingEntity self = (LivingEntity) (Object) this;
        if (attacker == self) {
            return;
        }
        float ignored = ProtocolManager.armorPenetration(attacker, self, source);
        if (ignored <= 0.0f) {
            return;
        }
        float input = this.nohonor$armorInput;
        float withArmor = cir.getReturnValue();
        if (withArmor < input) {
            cir.setReturnValue(input - (input - withArmor) * (1.0f - ignored));
        }
    }

    //ПРОТОКОЛЫ: потолок урона одного удара (ProtocolEffect.capIncomingDamage). getDamageAfterMagicAbsorb - последний этап расчёта
    //ПЕРЕД золотыми сердцами: урон здесь уже после брони, Сопротивления и чар Защиты. Обработчик стоит раньше Стойкости
    //(порядок миксинов в nohonor.mixins.json), поэтому Стойкость уже работает с урезанным уроном.
    //Урон, пробивающий неуязвимость (/kill, Пустота), не ограничивается
    @Inject(method = "getDamageAfterMagicAbsorb", at = @At("RETURN"), cancellable = true)
    private void nohonor$capIncomingDamage(DamageSource source, float damage, CallbackInfoReturnable<Float> cir) {
        if (!((Object) this instanceof ServerPlayer victim) || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return;
        }
        float before = cir.getReturnValue();
        if (before <= 0.0f) {
            return;
        }
        float capped = ProtocolManager.capIncomingDamage(victim, source, before);
        if (capped < before) {
            cir.setReturnValue(capped);
        }
    }

    //ПРОТОКОЛЫ: множители лечения (ProtocolEffect.modifyHealing). LivingEntity.heal - то, чем ваниль лечит Регенерацией,
    //Мгновенным исцелением, едой, золотыми яблоками. Меняем аргумент в самом начале. Прямую установку здоровья (setHealth,
    //воскрешение Тотемом) это не затрагивает
    @ModifyVariable(method = "heal", at = @At("HEAD"), argsOnly = true)
    private float nohonor$protocolHealing(float amount) {
        if (amount > 0.0f && (Object) this instanceof ServerPlayer player) {
            amount = ProtocolManager.modifyHealing(player, amount);
        }
        //Кровотечение (ModEffects.BLEEDING) режет лечение у ЛЮБОГО существа и всегда ПОСЛЕ множителей протоколов
        return BleedingEffect.reduceHealing((LivingEntity) (Object) this, amount);
    }

    //ПРОТОКОЛЫ: добавка к отбрасыванию критического удара (ProtocolEffect.criticalKnockback). getKnockback - то, что ваниль
    //считает как силу отбрасывания удара по чарам (Отбрасывание I = 0.5): добавка складывается с ним и применяется ванильным
    //causeExtraKnockback - так цель отлетает по взгляду бьющего, а цели-игроки получают скорость тем же путём, что от чара
    @Inject(method = "getKnockback", at = @At("RETURN"), cancellable = true)
    private void nohonor$criticalKnockback(Entity target, DamageSource damageSource, CallbackInfoReturnable<Float> cir) {
        if ((Object) this instanceof ServerPlayer attacker && AttackContext.isCritical(attacker, target)) {
            float extra = ProtocolManager.criticalKnockback(attacker, target);
            if (extra > 0.0f) {
                cir.setReturnValue(cir.getReturnValue() + extra);
            }
        }
    }

    //ПРОТОКОЛЫ Undead и Undead Lich Transformation: Мгновенное исцеление вредит, Мгновенный урон лечит - как у ванильной нежити.
    //Ваниль спрашивает об этом у isInvertedHealAndHarm() (тег #inverted_healing_and_harm), для игрока там всегда false.
    //Какие протоколы это включают - решают сами эффекты (ProtocolEffect.invertsHealAndHarm)
    @Inject(method = "isInvertedHealAndHarm", at = @At("HEAD"), cancellable = true)
    private void nohonor$undeadInvertedHealing(CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof ServerPlayer player && ProtocolManager.invertsHealAndHarm(player)) {
            cir.setReturnValue(true);
        }
    }

    //ПРОТОКОЛ shatter_and_powder_snow_freeze_immunity: иммунитет к ванильному замерзанию в рыхлом снегу.
    //canFreeze() - то самое "может ли существо мёрзнуть": ваниль спрашивает его и при накоплении льда, и перед ледяным уроном
    //(для кожаных ботинок он тоже возвращает false). Без льда нет ни замедления от шкалы, ни урона от замерзания
    @Inject(method = "canFreeze", at = @At("HEAD"), cancellable = true)
    private void nohonor$freezeImmunity(CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof ServerPlayer player
                && ProtocolManager.isActive(player, ModProtocols.SHATTER_AND_POWDER_SNOW_FREEZE_IMMUNITY)) {
            cir.setReturnValue(false);
        }
    }

}
