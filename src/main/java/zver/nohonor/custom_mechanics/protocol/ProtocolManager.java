package zver.nohonor.custom_mechanics.protocol;

import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.entity.event.v1.effect.ServerMobEffectEvents;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import zver.nohonor.item.ModDataComponents;
import zver.nohonor.protocol.ModProtocols;
import zver.nohonor.protocol.ProtocolData;
import zver.nohonor.protocol.ProtocolRegistration;
import zver.nohonor.protocol.effect.ProtocolAttributeModifier;
import zver.nohonor.protocol.effect.ProtocolEffectEntry;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static net.minecraft.world.item.enchantment.EnchantmentHelper.tickEffects;

//Единая точка работы с ЭКИПИРОВАННЫМИ протоколами игрока (5 слотов из ProtocolContainerAccess):
//  1. переносит слоты на нового игрока при смерти / возврате из Энда;
//  2. отвечает на вопросы "какие эффекты сейчас активны у игрока" - для любых механик и миксинов;
//  3. раздаёт эффектам хуки (пока - урон, см. ProtocolEffect.modifyDealtDamage).
//
//ВАЖНО: слоты лежат в поле объекта Player и на КЛИЕНТЕ заполнены только пока открыто меню протоколов.
//Поэтому все запросы ниже имеют смысл на СЕРВЕРЕ (логика эффектов - серверная).
//Если эффекту понадобится клиент (визуальные слои) - его состояние придётся синхронизировать отдельно.
public final class ProtocolManager {

    private ProtocolManager() {
    }

    public static void initialize() {
        ServerPlayerEvents.COPY_FROM.register(ProtocolManager::copyProtocols);
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                syncAttributes(player);
                tickEffects(player);
            }
        });
        //Иммунитеты к эффектам зелий (Undead и т.п.): false = эффект не накладывается
        ServerMobEffectEvents.ALLOW_ADD.register((effect, entity, context) ->
                !(entity instanceof ServerPlayer player) || allowEffect(player, effect));
    }

//==================================СОХРАНЕНИЕ ПРИ СМЕРТИ===============================
    //Fabric вызывает это в конце ServerPlayer.restoreFrom - когда ванилька создаёт НОВОГО игрока
    //(смерть/респаун, возврат из Энда после титров). Смена измерения через портал создаёт того же
    //самого игрока, поэтому там копировать ничего не нужно.
    //alive == false -> смерть. Протоколы остаются у игрока независимо от gamerule keepInventory:
    //они не выпадают и не пропадают (если понадобится "выпадают при смерти" - условие ставить здесь)
    private static void copyProtocols(ServerPlayer oldPlayer, ServerPlayer newPlayer, boolean alive) {
        NonNullList<ItemStack> from = ((ProtocolContainerAccess) oldPlayer).getItems();
        NonNullList<ItemStack> to = ((ProtocolContainerAccess) newPlayer).getItems();
        for (int i = 0; i < to.size(); i++) {
            to.set(i, i < from.size() ? from.get(i).copy() : ItemStack.EMPTY);
        }
    }

//===================================ЗАПРОСЫ: ЧТО АКТИВНО==================================

    //Все флаги всех надетых протоколов, сгруппированные по id эффекта.
    //Порядок - по слотам (LinkedHashMap), поэтому "тот, что выше/раньше, главный" соблюдается.
    //Неизвестные id (удалённый эффект) и пустые слоты молча пропускаются
    private static Map<String, List<ProtocolEffectEntry>> collectActive(Player player) {
        Map<String, List<ProtocolEffectEntry>> result = new LinkedHashMap<>();
        for (ItemStack stack : ((ProtocolContainerAccess) player).getItems()) {
            if (stack.isEmpty()) {
                continue;
            }
            ProtocolData data = stack.get(ModDataComponents.PROTOCOL_DATA);
            if (data == null) {
                continue;
            }
            for (ProtocolEffectEntry entry : data.effects()) {
                if (ModProtocols.get(entry.effectId()) == null) {
                    continue;
                }
                result.computeIfAbsent(entry.effectId(), id -> new ArrayList<>()).add(entry);
            }
        }
        return result;
    }

    //Флаги одного конкретного протокола у игрока (пустой список, если его нет)
    public static List<ProtocolEffectEntry> entriesOf(Player player, ProtocolRegistration protocol) {
        List<ProtocolEffectEntry> entries = collectActive(player).get(protocol.id());
        return entries != null ? entries : List.of();
    }

    //Есть ли у игрока этот протокол хотя бы в одном слоте.
    //Так "переключатель" вроде Undead читают другие механики:
    //  if (ProtocolManager.isActive(player, ModProtocols.UNDEAD)) { ... }
    public static boolean isActive(Player player, ProtocolRegistration protocol) {
        return !entriesOf(player, protocol).isEmpty();
    }

    //Сумма value по всем флагам этого протокола (с учётом defaultValue эффекта)
    public static float totalValue(Player player, ProtocolRegistration protocol) {
        float total = 0.0f;
        for (ProtocolEffectEntry entry : entriesOf(player, protocol)) {
            total += protocol.effect().get().valueOf(entry);
        }
        return total;
    }

//===================================ХУКИ ДЛЯ МИКСИНОВ==================================
    //Вызывается из LivingEntityProtocolDamageMixin: игрок-атакующий наносит damage.
    //Эффекты применяются по очереди в порядке слотов, каждый получает результат предыдущего
    public static float modifyDealtDamage(ServerPlayer attacker, LivingEntity victim, DamageSource source, float damage) {
        Map<String, List<ProtocolEffectEntry>> active = collectActive(attacker);
        if (active.isEmpty()) {
            return damage;
        }
        for (Map.Entry<String, List<ProtocolEffectEntry>> group : active.entrySet()) {
            ProtocolRegistration protocol = ModProtocols.get(group.getKey());
            damage = protocol.effect().get().modifyDealtDamage(attacker, victim, source, damage, group.getValue());
        }
        return damage;
    }

    //Вызывается из ServerPlayerProtocolMixin в самом начале ServerPlayer.die
    public static void onPlayerDeath(ServerPlayer player, DamageSource source) {
        for (Map.Entry<String, List<ProtocolEffectEntry>> group : collectActive(player).entrySet()) {
            ProtocolRegistration protocol = ModProtocols.get(group.getKey());
            protocol.effect().get().onDeath(player, source, group.getValue());
        }
    }

    //Вызывается из EntityTypePredicateMixin: подходит ли игрок под предикат типа сущности
    //благодаря протоколам, которые "делают игрока кем-то" (см. ProtocolEffect.treatedAsTags)
    public static boolean isTreatedAs(ServerPlayer player, HolderSet<EntityType<?>> types) {
        for (Map.Entry<String, List<ProtocolEffectEntry>> group : collectActive(player).entrySet()) {
            ProtocolRegistration protocol = ModProtocols.get(group.getKey());
            for (TagKey<EntityType<?>> tag : protocol.effect().get().treatedAsTags(group.getValue())) {
                if (coversTag(types, tag)) {
                    return true;
                }
            }
        }
        return false;
    }

    //Предикат "покрывает" тег, если в нём есть ВСЕ типы этого тега (#sensitive_to_smite = #undead -> покрывает).
    //Точечный предикат "тип = zombie" - нет. Состав тега берётся из реестра сейчас, датапаки и /reload учитываются
    private static boolean coversTag(HolderSet<EntityType<?>> types, TagKey<EntityType<?>> tag) {
        List<Holder.Reference<EntityType<?>>> members = BuiltInRegistries.ENTITY_TYPE.listElements()
                .filter(holder -> holder.is(tag))
                .toList();
        return !members.isEmpty() && members.stream().allMatch(types::contains);
    }

    //Вызывается из ServerMobEffectEvents.ALLOW_ADD. Один запретивший протокол - и эффект не накладывается
    private static boolean allowEffect(ServerPlayer player, MobEffectInstance effect) {
        for (Map.Entry<String, List<ProtocolEffectEntry>> group : collectActive(player).entrySet()) {
            ProtocolRegistration protocol = ModProtocols.get(group.getKey());
            if (!protocol.effect().get().allowEffect(player, effect, group.getValue())) {
                return false;
            }
        }
        return true;
    }

    //Покадровая логика эффектов (ProtocolEffect.onTick). Мёртвым и наблюдателям не нужна
    private static void tickEffects(ServerPlayer player) {
        if (!player.isAlive() || player.isSpectator()) {
            return;
        }
        for (Map.Entry<String, List<ProtocolEffectEntry>> group : collectActive(player).entrySet()) {
            ProtocolRegistration protocol = ModProtocols.get(group.getKey());
            protocol.effect().get().onTick(player, group.getValue());
        }
    }

    //Вызывается из LivingEntityProtocolDamageMixin: игрок-жертва получает damage.
    //Эффекты применяются по очереди в порядке слотов, каждый получает результат предыдущего
    public static float modifyIncomingDamage(ServerPlayer victim, DamageSource source, float damage) {
        Map<String, List<ProtocolEffectEntry>> active = collectActive(victim);
        if (active.isEmpty()) {
            return damage;
        }
        for (Map.Entry<String, List<ProtocolEffectEntry>> group : active.entrySet()) {
            ProtocolRegistration protocol = ModProtocols.get(group.getKey());
            damage = protocol.effect().get().modifyIncomingDamage(victim, source, damage, group.getValue());
        }
        return damage;
    }
    //============================== АТРИБУТЫ ==============================
    //Приводит модификаторы атрибутов игрока в соответствие с надетыми протоколами
    //(что именно хочет каждый эффект - см. ProtocolEffect.attributeModifiers).
    //Модификаторы ТРАНЗИТНЫЕ (не пишутся в NBT): после входа/респауна их выставит ближайший тик,
    //а сами протоколы хранятся отдельно (слоты).
    private static void syncAttributes(ServerPlayer player) {
        Map<String, List<ProtocolEffectEntry>> active = collectActive(player);
        for (ProtocolRegistration protocol : ModProtocols.all()) {
            List<ProtocolEffectEntry> entries = active.getOrDefault(protocol.id(), List.of());
            for (ProtocolAttributeModifier wanted : protocol.effect().get().attributeModifiers(player, entries)) {
                //Протокол не надет -> модификатор должен исчезнуть (amount 0 = "снять")
                syncModifier(player, wanted, entries.isEmpty() ? 0.0 : wanted.amount());
            }
        }
    }

    private static void syncModifier(ServerPlayer player, ProtocolAttributeModifier wanted, double amount) {
        AttributeInstance attribute = player.getAttribute(wanted.attribute());
        if (attribute == null) {
            return;
        }
        AttributeModifier current = attribute.getModifier(wanted.id());
        double present = current != null ? current.amount() : 0.0;
        if (present == amount) {
            return;
        }

        //Если макс. здоровье меняется, а игрок был здоров, он остаётся здоровым
        //(иначе после респауна с Ogre было бы 20 из 22)
        boolean wasFull = wanted.attribute() == Attributes.MAX_HEALTH
                && player.getHealth() >= player.getMaxHealth();

        if (current != null) {
            attribute.removeModifier(wanted.id());
        }
        if (amount != 0.0) {
            attribute.addTransientModifier(new AttributeModifier(wanted.id(), amount, wanted.operation()));
        }

        if (wasFull && player.getHealth() < player.getMaxHealth()) {
            player.setHealth(player.getMaxHealth());
        }
    }

}