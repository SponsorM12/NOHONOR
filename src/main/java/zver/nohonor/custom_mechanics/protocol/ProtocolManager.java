package zver.nohonor.custom_mechanics.protocol;

import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.entity.event.v1.effect.ServerMobEffectEvents;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import zver.nohonor.NOHONOR;
import zver.nohonor.attribute.ModAttributes;
import zver.nohonor.effect.ModEffects;
import zver.nohonor.item.ModDataComponents;
import zver.nohonor.protocol.ModProtocols;
import zver.nohonor.protocol.ProtocolData;
import zver.nohonor.protocol.ProtocolRegistration;
import zver.nohonor.protocol.effect.*;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import zver.nohonor.protocol.effect.util.PlayerState;


import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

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
                trackEquipment(player);
                syncAttributes(player);
                tickEffects(player);
                PermanentEffectProtocolEffect.sweepOrphans(player);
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

        //Смерть (не возврат из Энда): эффекты переносят на нового игрока своё - например, Inventory Preservation: инвентарь и опыт (см. ProtocolEffect.onRespawn)
        if (!alive) {
            for (Map.Entry<String, List<ProtocolEffectEntry>> group : collectActive(newPlayer).entrySet()) {
                ProtocolRegistration protocol = ModProtocols.get(group.getKey());
                protocol.effect().get().onRespawn(oldPlayer, newPlayer, group.getValue());
            }
        }
    }

//===================================ЗАПРОСЫ: ЧТО АКТИВНО==================================

    //Все флаги всех надетых протоколов, сгруппированные по id эффекта.
    //Порядок - по слотам (LinkedHashMap), поэтому "тот, что выше/раньше, главный" соблюдается.
    //Неизвестные id (удалённый эффект) и пустые слоты молча пропускаются
    private static Map<String, List<ProtocolEffectEntry>> collectActive(Player player) {
        Map<String, List<ProtocolEffectEntry>> result = new LinkedHashMap<>();
        //Забвение (ModEffects.OBLIVION): пассивные протоколы выключены, работает только Core. Протоколы читаются только здесь,
        //поэтому ни хук, ни атрибут, ни иммунитет, ни покадровая логика забытого протокола уже не видят. Снимется эффект - всё вернётся само
        boolean oblivion = player.hasEffect(ModEffects.OBLIVION);
        NonNullList<ItemStack> slots = ((ProtocolContainerAccess) player).getItems();
        for (int slot = 0; slot < slots.size(); slot++) {
            if (oblivion && slot != ProtocolContainerAccess.CORE_SLOT_INDEX) {
                continue;
            }
            ItemStack stack = slots.get(slot);
            if (stack.isEmpty()) {
                continue;
            }
            ProtocolData data = stack.get(ModDataComponents.PROTOCOL_DATA);
            if (data == null) {
                continue;
            }
            for (ProtocolEffectEntry entry : data.effects()) {
                ProtocolRegistration protocol = ModProtocols.get(entry.effectId());
                if (protocol == null) {
                    continue;
                }
                checkParams(entry, protocol);
                result.computeIfAbsent(entry.effectId(), id -> new ArrayList<>()).add(entry);
            }
        }
        return result;
    }

    //Флаги, которые уже проверены на опечатки в params (чтобы не писать одно и то же предупреждение каждый тик)
    private static final Set<ProtocolEffectEntry> CHECKED_ENTRIES = ConcurrentHashMap.newKeySet();

    //Один раз на каждый уникальный флаг: пишет в лог про параметры, которых эффект не знает (опечатка в /give),
    //и про параметры не того типа (число вместо строки и наоборот). Сам флаг продолжает работать:
    //такие ключи просто игнорируются. Эффекты без ProtocolEffect.params() не проверяются.
    //Флаги без params/texts (обычный случай) не стоят ничего
    private static void checkParams(ProtocolEffectEntry entry, ProtocolRegistration protocol) {
        if (entry.params().isEmpty() && entry.texts().isEmpty()) {
            return;
        }
        if (!CHECKED_ENTRIES.add(entry)) {
            return;
        }
        List<ParamSpec> specs = protocol.effect().get().params();
        if (specs == null) {
            return;
        }
        Map<String, ParamSpec> known = new LinkedHashMap<>();
        for (ParamSpec spec : specs) {
            known.put(spec.key(), spec);
        }
        for (String key : entry.params().keySet()) {
            ParamSpec spec = known.get(key);
            if (spec == null) {
                warnUnknownParam(entry, key, known);
            } else if (spec.kind() == ParamSpec.Kind.TEXT) {
                NOHONOR.LOGGER.warn("Protocol '{}': param '{}' must be a string (\"...\"), but a number was given - ignored",
                        entry.effectId(), key);
            }
        }
        for (String key : entry.texts().keySet()) {
            ParamSpec spec = known.get(key);
            if (spec == null) {
                warnUnknownParam(entry, key, known);
            } else if (spec.kind() != ParamSpec.Kind.TEXT) {
                NOHONOR.LOGGER.warn("Protocol '{}': param '{}' must be a number or true/false, but a string was given - ignored",
                        entry.effectId(), key);
            }
        }
    }

    private static void warnUnknownParam(ProtocolEffectEntry entry, String key, Map<String, ParamSpec> known) {
        NOHONOR.LOGGER.warn("Protocol '{}': unknown param '{}' - ignored. Known params: {}",
                entry.effectId(), key, known.isEmpty() ? "(none)" : String.join(", ", known.keySet()));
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
//Вызывается из LivingEntityProtocolDamageMixin: игрок-атакующий наносит damage.
//Эффекты применяются по очереди, каждый получает результат предыдущего: сначала плоские прибавки, потом множители (см. ниже)
public static float modifyDealtDamage(ServerPlayer attacker, LivingEntity victim, DamageSource source, float damage) {
    //Урон самому себе (свой TNT, своя стрела) - не "исходящий": бонусы атаки на него не действуют
    if (victim == attacker) {
        return damage;
    }
    Map<String, List<ProtocolEffectEntry>> active = collectActive(attacker);
    if (active.isEmpty()) {
        return damage;
    }
    //Два прохода: сначала "плоские" прибавки (ProtocolEffect.flatDamage), потом процентные и множители.
    //Внутри прохода - в порядке слотов. Итог не зависит от того, в каком слоте что лежит
    for (int pass = 0; pass < 2; pass++) {
        boolean flatPass = pass == 0;
        for (Map.Entry<String, List<ProtocolEffectEntry>> group : active.entrySet()) {
            ProtocolEffect effect = ModProtocols.get(group.getKey()).effect().get();
            if (effect.flatDamage() == flatPass) {
                damage = effect.modifyDealtDamage(attacker, victim, source, damage, group.getValue());
            }
        }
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

    //Вызывается из LivingEntityTotemMixin в самом начале проверки Тотема бессмертия: спас ли игрока сам протокол (см. ProtocolEffect.preventDeath).
    //Эффекты спрашиваются по порядку слотов, первый же спасший решает дело
    public static boolean preventDeath(ServerPlayer player, DamageSource source) {
        for (Map.Entry<String, List<ProtocolEffectEntry>> group : collectActive(player).entrySet()) {
            ProtocolRegistration protocol = ModProtocols.get(group.getKey());
            if (protocol.effect().get().preventDeath(player, source, group.getValue())) {
                return true;
            }
        }
        return false;
    }

    //Вызывается из LivingEntityTotemMixin, когда Тотем бессмертия СРАБОТАЛ (см. ProtocolEffect.onTotemUsed).
    //Слушатели - все живые игроки измерения, кроме наблюдателей: сначала владелец тотема, потом остальные от ближнего к дальнему.
    //Один и тот же TotemUse обходит всех - так протоколы договариваются между собой (см. TotemUse.claim)
    public static void onTotemUsed(TotemUse use) {
        LivingEntity user = use.user();
        List<ServerPlayer> listeners = new ArrayList<>();
        if (user instanceof ServerPlayer userPlayer) {
            listeners.add(userPlayer);
        }
        if (user.level() instanceof ServerLevel level) {
            List<ServerPlayer> others = new ArrayList<>();
            //Player, а не ServerPlayer в заголовке цикла: так код не зависит от точного типа списка (List<ServerPlayer> или List<? extends Player>)
            for (Player candidate : level.players()) {
                if (candidate != user && candidate instanceof ServerPlayer other) {
                    others.add(other);
                }
            }
            others.sort(Comparator.comparingDouble(other -> other.distanceToSqr(user)));
            listeners.addAll(others);
        }
        for (ServerPlayer owner : listeners) {
            if (!owner.isAlive() || owner.isSpectator()) {
                continue;
            }
            for (Map.Entry<String, List<ProtocolEffectEntry>> group : collectActive(owner).entrySet()) {
                ProtocolRegistration protocol = ModProtocols.get(group.getKey());
                protocol.effect().get().onTotemUsed(owner, use, group.getValue());
            }
        }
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

    //Что было надето у игрока в прошлый тик (id протоколов). Привязано к объекту игрока (см. PlayerState):
    //у нового объекта (вход в мир, респаун) список пуст, поэтому уже надетые протоколы получат onEquipped
    private static final PlayerState<Set<String>> EQUIPPED = new PlayerState<>(HashSet::new);

    //Сравнивает надетые протоколы с прошлым тиком и сообщает эффектам: onUnequipped (снят) и onEquipped (надет).
    //Сначала снятые, потом надетые - так замена одного протокола другим отрабатывает в правильном порядке
    private static void trackEquipment(ServerPlayer player) {
        Map<String, List<ProtocolEffectEntry>> active = collectActive(player);
        if (active.isEmpty() && EQUIPPED.peek(player) == null) {
            return;
        }
        Set<String> before = EQUIPPED.get(player);
        if (before.equals(active.keySet())) {
            return;
        }
        for (String id : new ArrayList<>(before)) {
            if (!active.containsKey(id)) {
                ProtocolRegistration protocol = ModProtocols.get(id);
                if (protocol != null) {
                    protocol.effect().get().onUnequipped(player);
                }
            }
        }
        for (Map.Entry<String, List<ProtocolEffectEntry>> group : active.entrySet()) {
            if (!before.contains(group.getKey())) {
                ProtocolRegistration protocol = ModProtocols.get(group.getKey());
                protocol.effect().get().onEquipped(player, group.getValue());
            }
        }
        before.clear();
        before.addAll(active.keySet());
        if (before.isEmpty()) {
            EQUIPPED.remove(player);
        }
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

    //Вызывается из LivingEntityProtocolDamageMixin в конце hurtServer: игрок-атакующий НАНЁС удар, и он прошёл.
    //damage - урон на входе в ваниль-расчёт, dealt - сколько цель реально потеряла (см. ProtocolEffect.afterDamageDealt)
    public static void afterDamageDealt(ServerPlayer attacker, LivingEntity victim, DamageSource source,
                                        float damage, float dealt) {
        Map<String, List<ProtocolEffectEntry>> active = collectActive(attacker);
        if (active.isEmpty()) {
            return;
        }
        for (Map.Entry<String, List<ProtocolEffectEntry>> group : active.entrySet()) {
            ProtocolRegistration protocol = ModProtocols.get(group.getKey());
            protocol.effect().get().afterDamageDealt(attacker, victim, source, damage, dealt, group.getValue());
        }
    }

    //Вызывается из LivingEntityProtocolDamageMixin в самом начале hurtServer жертвы-игрока.
    //false = урон отменяется целиком (см. ProtocolEffect.allowIncomingDamage). Один запретивший протокол - и урона нет
    public static boolean allowIncomingDamage(ServerPlayer victim, DamageSource source, float damage) {
        Map<String, List<ProtocolEffectEntry>> active = collectActive(victim);
        if (active.isEmpty()) {
            return true;
        }
        for (Map.Entry<String, List<ProtocolEffectEntry>> group : active.entrySet()) {
            ProtocolRegistration protocol = ModProtocols.get(group.getKey());
            if (!protocol.effect().get().allowIncomingDamage(victim, source, damage, group.getValue())) {
                return false;
            }
        }
        return true;
    }

    //Вызывается из PlayerAttackChargeMixin, когда ваниль решила, критический ли ближний удар (Player.canCriticalAttack).
    //vanilla - что решила ваниль. Эффекты голосуют (ProtocolEffect.criticalVote): FORCE делает удар критическим, DENY запрещает крит.
    //DENY сильнее всего (даже ванильного крита); FORCE - только если нет DENY. Возвращает итоговое решение
    public static boolean decideCritical(ServerPlayer attacker, Entity target, boolean vanilla) {
        Map<String, List<ProtocolEffectEntry>> active = collectActive(attacker);
        if (active.isEmpty()) {
            return vanilla;
        }
        boolean force = false;
        boolean deny = false;
        for (Map.Entry<String, List<ProtocolEffectEntry>> group : active.entrySet()) {
            ProtocolRegistration protocol = ModProtocols.get(group.getKey());
            CritVote vote = protocol.effect().get().criticalVote(attacker, target, group.getValue());
            if (vote == CritVote.DENY) {
                deny = true;
            } else if (vote == CritVote.FORCE) {
                force = true;
            }
        }
        if (deny) {
            return false;
        }
        if (vanilla || force) {
            return true;
        }
        //АТРИБУТ: критический шанс. Бросается только если ни ваниль, ни протоколы крит не дали
        //(и запрет крита выше уже отработал). Значение - доля вероятности: 1.0 = 100%.
        double chance = attacker.getAttributeValue(ModAttributes.CRITICAL_HIT_CHANCE);
        return chance > 0.0 && attacker.getRandom().nextDouble() < chance;
    }

    //Вызывается из PlayerAttackChargeMixin, когда ваниль умножает урон критического удара на 1.5:
    //общий множитель протоколов к этому x1.5 (1.0 = протоколов с бонусом крита нет). Множители эффектов перемножаются
    public static float criticalMultiplier(ServerPlayer attacker, Entity target) {
        Map<String, List<ProtocolEffectEntry>> active = collectActive(attacker);
        float factor = 1.0f;
        for (Map.Entry<String, List<ProtocolEffectEntry>> group : active.entrySet()) {
            ProtocolRegistration protocol = ModProtocols.get(group.getKey());
            factor *= protocol.effect().get().criticalMultiplier(attacker, target, group.getValue());
        }
        return factor;
    }

    //Вызывается из LivingEntityProtocolDamageMixin, когда ваниль считает силу отбрасывания критического удара:
    //сумма добавок протоколов (0.0 = нет). См. ProtocolEffect.criticalKnockback
    public static float criticalKnockback(ServerPlayer attacker, Entity target) {
        Map<String, List<ProtocolEffectEntry>> active = collectActive(attacker);
        float total = 0.0f;
        for (Map.Entry<String, List<ProtocolEffectEntry>> group : active.entrySet()) {
            ProtocolRegistration protocol = ModProtocols.get(group.getKey());
            total += protocol.effect().get().criticalKnockback(attacker, target, group.getValue());
        }
        return total;
    }

    //Вызывается из LivingEntityProtocolDamageMixin на расчёте брони жертвы: какую долю действия брони игнорирует игрок-атакующий
    //(0.0 = никакую, 1.0 = всю). Доли протоколов объединяются по остаткам: 25% и 20% дают 40%. См. ProtocolEffect.armorPenetration
    public static float armorPenetration(ServerPlayer attacker, LivingEntity victim, DamageSource source) {
        Map<String, List<ProtocolEffectEntry>> active = collectActive(attacker);
        if (active.isEmpty()) {
            return 0.0f;
        }
        float kept = 1.0f;
        for (Map.Entry<String, List<ProtocolEffectEntry>> group : active.entrySet()) {
            ProtocolRegistration protocol = ModProtocols.get(group.getKey());
            float ignored = protocol.effect().get().armorPenetration(attacker, victim, source, group.getValue());
            kept *= 1.0f - Math.max(0.0f, Math.min(1.0f, ignored));
        }
        return 1.0f - kept;
    }

    //Вызывается из LivingEntityProtocolDamageMixin в начале LivingEntity.heal игрока: множители лечения протоколов.
    //Эффекты применяются по очереди, каждый получает результат предыдущего. См. ProtocolEffect.modifyHealing
    public static float modifyHealing(ServerPlayer player, float amount) {
        Map<String, List<ProtocolEffectEntry>> active = collectActive(player);
        if (active.isEmpty()) {
            return amount;
        }
        for (Map.Entry<String, List<ProtocolEffectEntry>> group : active.entrySet()) {
            ProtocolRegistration protocol = ModProtocols.get(group.getKey());
            amount = protocol.effect().get().modifyHealing(player, amount, group.getValue());
        }
        return amount;
    }

    //Вызывается из LivingEntityProtocolDamageMixin в конце расчёта урона игрока-жертвы (после брони, Сопротивления и чар, до золотых сердец):
    //потолок урона за один раз. Эффекты применяются по очереди - действует самый низкий потолок. См. ProtocolEffect.capIncomingDamage
    public static float capIncomingDamage(ServerPlayer victim, DamageSource source, float damage) {
        Map<String, List<ProtocolEffectEntry>> active = collectActive(victim);
        if (active.isEmpty()) {
            return damage;
        }
        for (Map.Entry<String, List<ProtocolEffectEntry>> group : active.entrySet()) {
            ProtocolRegistration protocol = ModProtocols.get(group.getKey());
            damage = protocol.effect().get().capIncomingDamage(victim, source, damage, group.getValue());
        }
        return damage;
    }

    //Вызывается из LivingEntityProtocolDamageMixin в конце hurtServer жертвы-игрока: удар прошёл, игрок жив (см. ProtocolEffect.afterDamageTaken)
    public static void afterDamageTaken(ServerPlayer victim, DamageSource source) {
        Map<String, List<ProtocolEffectEntry>> active = collectActive(victim);
        if (active.isEmpty()) {
            return;
        }
        for (Map.Entry<String, List<ProtocolEffectEntry>> group : active.entrySet()) {
            ProtocolRegistration protocol = ModProtocols.get(group.getKey());
            protocol.effect().get().afterDamageTaken(victim, source, group.getValue());
        }
    }

    //Вызывается из LivingEntityProtocolDamageMixin (isInvertedHealAndHarm): "исцеление вредит" у игрока включено хотя бы одним протоколом
    public static boolean invertsHealAndHarm(ServerPlayer player) {
        for (Map.Entry<String, List<ProtocolEffectEntry>> group : collectActive(player).entrySet()) {
            ProtocolRegistration protocol = ModProtocols.get(group.getKey());
            if (protocol.effect().get().invertsHealAndHarm(group.getValue())) {
                return true;
            }
        }
        return false;
    }

    //Считает ли игра игрока существом с этим тегом типа сущности из-за надетых протоколов (Undead, Undead Lich Transformation).
    //Так, например, Universal Smite понимает, что на этом игроке ванильную Кару уже посчитала сама ваниль
    public static boolean isTreatedAsTag(ServerPlayer player, TagKey<EntityType<?>> tag) {
        for (Map.Entry<String, List<ProtocolEffectEntry>> group : collectActive(player).entrySet()) {
            ProtocolRegistration protocol = ModProtocols.get(group.getKey());
            if (protocol.effect().get().treatedAsTags(group.getValue()).contains(tag)) {
                return true;
            }
        }
        return false;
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