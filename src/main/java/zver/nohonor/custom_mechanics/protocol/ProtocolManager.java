package zver.nohonor.custom_mechanics.protocol;

import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.minecraft.core.NonNullList;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import zver.nohonor.item.ModDataComponents;
import zver.nohonor.protocol.ModProtocols;
import zver.nohonor.protocol.ProtocolData;
import zver.nohonor.protocol.ProtocolRegistration;
import zver.nohonor.protocol.effect.ProtocolEffectEntry;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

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
    }

    //============================== СОХРАНЕНИЕ ПРИ СМЕРТИ ==============================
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

    //============================== ЗАПРОСЫ: ЧТО АКТИВНО ==============================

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

    //============================== ХУКИ ДЛЯ МИКСИНОВ ==============================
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

}