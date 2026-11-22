package zver.nohonor.protocol.effect.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import zver.nohonor.protocol.effect.ProtocolEffect;
import zver.nohonor.protocol.effect.ProtocolEffectEntry;

import java.util.List;
import java.util.Set;

//Undead: игра считает игрока нежитью.
//  - Небесная кара: treatedAsTags -> #minecraft:undead (чару нужен #sensitive_to_smite = #undead);
//  - иммунитет к утоплению (onTick: воздух всегда полный);
//  - иммунитет к Голоду, Яду и Регенерации (allowEffect + onTick снимает уже висящие);
//  - Мгновенное исцеление вредит, Мгновенный урон лечит: invertsHealAndHarm (его спрашивает миксин
//    LivingEntityProtocolDamageMixin через ProtocolManager.invertsHealAndHarm);
//  - горение на солнце без шлема (шлем изнашивается, как у зомби): burnInSunlight ниже.
//
//Каждую часть можно включить и выключить в /give через params флага (см. PARAM_* ниже).
//ВСЕ части по умолчанию ВКЛЮЧЕНЫ: флаг без params работает целиком, как раньше.
//Пример (всё, кроме горения на солнце):
//  /give @s nohonor:protocol_silence[nohonor:protocol_data={effects:[{effect:"undead",params:{sunburn:false}}]}]
//Несколько надетых Undead складываются по ИЛИ: часть работает, если она включена хотя бы у одного из них
//
//Класс - основа и для Undead Lich Transformation: тот же набор "черт", но с другими значениями по умолчанию
//(см. defaultOn) и своим снижением урона и лечения.
public class UndeadProtocolEffect implements ProtocolEffect {

    public static final String PARAM_SMITE = "smite";                        //игра считает игрока нежитью (Небесная кара)
    public static final String PARAM_DROWNING = "drowning";                  //иммунитет к утоплению
    public static final String PARAM_HUNGER = "hunger";                      //иммунитет к Голоду
    public static final String PARAM_POISON = "poison";                      //иммунитет к Яду
    public static final String PARAM_REGENERATION = "regeneration";          //иммунитет к Регенерации
    public static final String PARAM_INVERTED_HEALING = "inverted_healing";  //исцеление вредит, урон лечит
    public static final String PARAM_SUNBURN = "sunburn";                    //горит на солнце без шлема

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.undead.desc";
    }

    //Включена ли часть, если во флаге она не задана. У Undead - все части. Undead Lich Transformation переопределяет
    protected boolean defaultOn(String param) {
        return true;
    }

    //Включена ли часть у надетых флагов (хотя бы у одного)
    protected final boolean on(List<ProtocolEffectEntry> entries, String param) {
        return ProtocolEffectEntry.anyToggle(entries, param, defaultOn(param));
    }

    @Override
    public boolean invertsHealAndHarm(List<ProtocolEffectEntry> entries) {
        return on(entries, PARAM_INVERTED_HEALING);
    }

    @Override
    public Set<TagKey<EntityType<?>>> treatedAsTags(List<ProtocolEffectEntry> entries) {
        return on(entries, PARAM_SMITE) ? Set.of(EntityTypeTags.UNDEAD) : Set.of();
    }

    //Яд и Регенерация - как у ванильной нежити (#ignores_poison_and_regen), Голод - наше дополнение
    private boolean blocks(MobEffectInstance effect, List<ProtocolEffectEntry> entries) {
        return (effect.is(MobEffects.HUNGER) && on(entries, PARAM_HUNGER))
                || (effect.is(MobEffects.POISON) && on(entries, PARAM_POISON))
                || (effect.is(MobEffects.REGENERATION) && on(entries, PARAM_REGENERATION));
    }

    @Override
    public boolean allowEffect(ServerPlayer player, MobEffectInstance effect, List<ProtocolEffectEntry> entries) {
        return !blocks(effect, entries);
    }

    @Override
    public void onTick(ServerPlayer player, List<ProtocolEffectEntry> entries) {
        //Утопление: воздух не убывает
        if (on(entries, PARAM_DROWNING)) {
            int maxAir = player.getMaxAirSupply();
            if (player.getAirSupply() < maxAir) {
                player.setAirSupply(maxAir);
            }
        }

        //Эффекты, которые УЖЕ висели (протокол надели позже, игрок зашёл в мир с эффектом)
        if (on(entries, PARAM_HUNGER) && player.hasEffect(MobEffects.HUNGER)) {
            player.removeEffect(MobEffects.HUNGER);
        }
        if (on(entries, PARAM_POISON) && player.hasEffect(MobEffects.POISON)) {
            player.removeEffect(MobEffects.POISON);
        }
        if (on(entries, PARAM_REGENERATION) && player.hasEffect(MobEffects.REGENERATION)) {
            player.removeEffect(MobEffects.REGENERATION);
        }

        if (on(entries, PARAM_SUNBURN)) {
            burnInSunlight(player);
        }
    }

    //============================== ГОРЕНИЕ НА СОЛНЦЕ ==============================
    //Повторяет ванильную нежить (Mob.burnUndead / Mob.isSunBurnTick, декомпил 26.2).
    //Шлем: ЛЮБОЙ предмет в слоте головы защищает от огня; прочный при этом изнашивается
    //(0 или 1 за срабатывание), а когда прочность кончилась - ломается. Без шлема игрок загорается на 8 секунд.
    //Креатив: шлем не изнашивается (предметы в креативе не тратятся), огонь визуально остаётся.
    private static void burnInSunlight(ServerPlayer player) {
        if (!isSunBurnTick(player)) {
            return;
        }
        EquipmentSlot slot = EquipmentSlot.HEAD;
        ItemStack helmet = player.getItemBySlot(slot);
        if (helmet.isEmpty()) {
            player.igniteForSeconds(8.0F);
        } else if (helmet.isDamageableItem() && !player.isCreative()) {
            Item item = helmet.getItem();
            helmet.setDamageValue(helmet.getDamageValue() + player.getRandom().nextInt(2));
            if (helmet.getDamageValue() >= helmet.getMaxDamage()) {
                player.onEquippedItemBroken(item, slot);
                player.setItemSlot(slot, ItemStack.EMPTY);
            }
        }
    }

    //Условия один в один как Mob.isSunBurnTick: сейчас "день" (атрибут среды MONSTERS_BURN: в Верхнем мире
    //включается таймлайном днём, в Незере и Энде его нет), светло, небо над головой видно,
    //игрок не в воде/под дождём/в снежной пыли; плюс случайность (~4% за тик при полном свете)
    private static boolean isSunBurnTick(ServerPlayer player) {
        Level level = player.level();
        if (!level.environmentAttributes().getValue(EnvironmentAttributes.MONSTERS_BURN, player.position())) {
            return false;
        }
        float brightness = player.getLightLevelDependentMagicValue();
        BlockPos eyePos = BlockPos.containing(player.getX(), player.getEyeY(), player.getZ());
        boolean shielded = player.isInWaterOrRain() || player.isInPowderSnow || player.wasInPowderSnow;
        return brightness > 0.5F
                && player.getRandom().nextFloat() * 30.0F < (brightness - 0.4F) * 2.0F
                && !shielded
                && level.canSeeSky(eyePos);
    }

}
