package zver.nohonor.protocol.effect;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;

import java.util.List;
import java.util.Set;

public interface ProtocolEffect {
    String descriptionKey();

    //null по умолчанию - у эффекта просто нет расширенного описания,
    //существующие DamageBoostProtocolEffect/UndeadProtocolEffect/заглушки
    //трогать не нужно вообще
    default String extendedDescriptionKey() {
        return null;
    }

    //Значение, которое берётся, если во флаге не задано value (value == 0, см. ProtocolEffectEntry.CODEC).
    //Им же заполняется стак в креатив-вкладке (ProtocolRegistration.createStack)
    default float defaultValue() {
        return 0.0f;
    }

    //Итоговое value одного флага с учётом значения по умолчанию
    default float valueOf(ProtocolEffectEntry entry) {
        return entry.value() != 0.0f ? entry.value() : defaultValue();
    }

    //ХУК: игрок с этим протоколом наносит урон.
    //Вызывается на сервере из LivingEntityProtocolDamageMixin ДО брони/чар/Стойкости
    //(в самом начале hurtServer), поэтому изменённый урон честно проходит все ваниль-расчёты.
    //  entries - ВСЕ флаги именно этого эффекта у атакующего (по всем 5 слотам, в порядке слотов):
    //            так эффект сам решает, как складывать дубликаты (сумма, максимум, ...)
    //Вернуть нужно новое значение урона (по умолчанию - без изменений).
    default float modifyDealtDamage(ServerPlayer attacker, LivingEntity victim, DamageSource source,
                                    float damage, List<ProtocolEffectEntry> entries) {
        return damage;
    }

    //ХУК (атрибуты): модификаторы атрибутов, которые игрок получает, пока протокол надет
    //(как у зелий: Сила, Гигант и т.д.). Добавлять и снимать вручную ничего не нужно:
    //ProtocolManager.syncAttributes раз в тик сам ставит, обновляет и снимает их.
    //  entries - все флаги этого эффекта у игрока (пустой список, если протокол не надет)
    //ВАЖНО: набор модификаторов (атрибут + id) НЕ должен зависеть от entries, иначе менеджер не поймёт,
    //что снимать, когда протокол сняли. От entries и от состояния игрока может зависеть только amount.
    //id должен быть уникален в моде (формат: protocol_<эффект>_<что>)
    default List<ProtocolAttributeModifier> attributeModifiers(ServerPlayer player, List<ProtocolEffectEntry> entries) {
        return List.of();
    }

    //ХУК: игрок с этим протоколом умирает.
    //Вызывается на сервере из ServerPlayerProtocolMixin в самом начале ServerPlayer.die:
    //инвентарь ещё цел, лут ещё не выпал. НЕ вызывается, если смерть отменил Тотем бессмертия.
    default void onDeath(ServerPlayer player, DamageSource source, List<ProtocolEffectEntry> entries) {
    }

    //ХУК: игрок с этим протоколом получает урон.
    //Вызывается на сервере из LivingEntityProtocolDamageMixin в самом начале hurtServer -
    //ДО брони/чар/Стойкости (как и modifyDealtDamage), поэтому изменённый урон проходит все ваниль-расчёты.
    //  entries - ВСЕ флаги именно этого эффекта у жертвы (по слотам, в порядке слотов)
    //Вернуть нужно новое значение урона (по умолчанию - без изменений).
    default float modifyIncomingDamage(ServerPlayer victim, DamageSource source,
                                       float damage, List<ProtocolEffectEntry> entries) {
        return damage;
    }

    //ХУК (тик): раз в серверный тик, пока игрок жив (не наблюдатель) и протокол надет.
    default void onTick(ServerPlayer player, List<ProtocolEffectEntry> entries) {
    }

    //ХУК (эффекты зелий): можно ли наложить на игрока этот эффект. false = иммунитет.
    //Вызывается из Fabric-события ServerMobEffectEvents.ALLOW_ADD. Уже висящие эффекты не снимает - для этого onTick.
    default boolean allowEffect(ServerPlayer player, MobEffectInstance effect, List<ProtocolEffectEntry> entries) {
        return true;
    }

    //ХУК ("игра считает игрока кем-то"): теги типов сущностей, к которым игрок относится, пока протокол надет.
    //Действует на data-driven проверки типа сущности (EntityTypePredicate), в первую очередь на чары.
    default Set<TagKey<EntityType<?>>> treatedAsTags() {
        return Set.of();
    }

    default Set<TagKey<EntityType<?>>> treatedAsTags(List<ProtocolEffectEntry> entries) {
        return treatedAsTags();
    }

}