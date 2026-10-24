package zver.nohonor.custom_mechanics.protocol;

import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import zver.nohonor.effect.ModEffects;
import zver.nohonor.protocol.ModProtocols;
import zver.nohonor.protocol.effect.ProtocolEffectEntry;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

//AMBIDEXTROUS: удар второй рукой по ПКМ. Всё на сервере - клиентский код и свои пакеты не нужны.
//
//Откуда берётся событие. Ванильный клиент при ПКМ по сущности шлёт для каждой руки по очереди пакет Interact,
//а для НЕпустой руки, если Interact ничего не дал, ещё и пакет UseItem. Основная рука идёт первой, и если она что-то
//сделала (предмет или сущность отреагировали) - до второй дело не доходит, как в ванили. Поэтому:
//  - вторая рука ПУСТА: Interact(вторая) вернул PASS -> бьём сразу (PlayerAmbidextrousMixin);
//  - во второй руке предмет: Interact(вторая) вернул PASS -> запоминаем цель; если следом UseItem(вторая) тоже
//    вернул PASS (у предмета нет применения) -> бьём (ServerPlayerGameModeAmbidextrousMixin).
//    Еда, лук, щит, зелья и т.п. дают не PASS - ими не бьют.
//
//Как бьём. Ванильный Player.attack берёт всё из ОСНОВНОЙ руки: оружие, атрибуты урона/скорости, зачарования,
//проверку меча для размаха. Поэтому на время удара:
//  1) руки меняются местами (setItemSlot);
//  2) атрибуты предметов переключаются так же, как ваниль делает при смене предмета в руке
//     (LivingEntity.collectEquipmentChanges: снять модификаторы старого, навесить нового);
//  3) в attackStrengthTicker подставляется счётчик второй руки;
//  4) зовётся обычный Player.attack - со всеми ванильными расчётами и всеми нашими миксинами урона;
//  5) всё возвращается обратно. Если оружие сломалось от удара, оно уходит из второй руки.
//Перезарядка у каждой руки СВОЯ: удар второй рукой не сбрасывает основную, и наоборот.
//
//НАСТРОЙКИ флага (params в /give):
//  min_charge - 0.0..1.0, с какой заряженностью оружие второй руки бьёт по ПКМ (шкала getAttackStrengthScale).
//               По умолчанию 0.9 = граница "полного" удара в ванили: зажатый ПКМ бьёт сам, как только оружие
//               перезарядилось, а лишние клики во время перезарядки не тратятся впустую.
//               0.0 = бить сразу, как ЛКМ в ванили (слабые удары на сниженном уроне с обнулением перезарядки).
//               Несколько надетых Ambidextrous: берётся самый низкий порог.
//  Пример: /give @s nohonor:protocol_neutral[nohonor:protocol_data={effects:[{effect:"ambidextrous",params:{min_charge:0.0f}}]}]
//
//Ограничения: индикатор перезарядки на экране показывает только основную руку; анимация замаха второй руки приходит
//с сервера (с задержкой на пинг); пока игрок Обезоружен (Disarm), вторая рука не бьёт.
public final class OffhandAttackManager {

    public static final String PARAM_MIN_CHARGE = "min_charge";
    public static final float DEFAULT_MIN_CHARGE = 0.9F;

    //Запас дальности в проверке удара - тот же, что у ванильного handleAttack
    private static final double RANGE_BUFFER = 3.0;

    //Сколько тиков цель ПКМ ждёт пакета UseItem. Оба пакета уходят из одного тика клиента,
    //но сервер может принять их в соседних тиках
    private static final int PENDING_TTL_TICKS = 2;

    //Потолок счётчика второй руки (чтобы не рос бесконечно)
    private static final int MAX_TICKER = 1200;

    //Состояние игроков. Ключи слабые: объект игрока исчезает (смерть, выход) - запись уходит сама
    private static final Map<ServerPlayer, State> STATES = new WeakHashMap<>();

    private static final class State {
        //Тики с последнего удара второй рукой (аналог attackStrengthTicker у основной руки)
        int ticker = MAX_TICKER;
        //Игровое время прошлого tick() - чтобы учесть время, пока протокол был снят
        long lastTime;
        //Копия предмета во второй руке: смена предмета сбрасывает перезарядку (как lastItemInMainHand в ваниле)
        ItemStack lastOffhand = ItemStack.EMPTY;
        //Цель ПКМ, ожидающая пакета UseItem (-1 = нет)
        int pendingTargetId = -1;
        long pendingTime;
    }

    private OffhandAttackManager() {
    }

    //Порог заряженности для надетых Ambidextrous (entries - все флаги этого протокола у игрока)
    public static float minCharge(List<ProtocolEffectEntry> entries) {
        float lowest = Float.MAX_VALUE;
        for (ProtocolEffectEntry entry : entries) {
            lowest = Math.min(lowest, entry.number(PARAM_MIN_CHARGE, DEFAULT_MIN_CHARGE));
        }
        return lowest == Float.MAX_VALUE ? DEFAULT_MIN_CHARGE : Mth.clamp(lowest, 0.0F, 1.0F);
    }

    //Раз в серверный тик, пока протокол надет (AmbidextrousProtocolEffect.onTick)
    public static void tick(ServerPlayer player) {
        State state = state(player);
        long now = player.level().getGameTime();
        state.ticker = (int) Math.min(MAX_TICKER, state.ticker + Math.max(1L, now - state.lastTime));
        state.lastTime = now;

        ItemStack offhand = player.getOffhandItem();
        if (!ItemStack.matches(state.lastOffhand, offhand)) {
            if (!ItemStack.isSameItem(state.lastOffhand, offhand)) {
                state.ticker = 0;
            }
            state.lastOffhand = offhand.copy();
        }
    }

    //Вызывается после Player.interactOn(вторая рука, цель), который НЕ потратил действие
    public static void onOffhandInteractPass(ServerPlayer player, Entity target) {
        if (player.isSpectator()) {
            return;
        }
        List<ProtocolEffectEntry> entries = ProtocolManager.entriesOf(player, ModProtocols.AMBIDEXTROUS);
        if (entries.isEmpty()) {
            return;
        }
        if (player.getOffhandItem().isEmpty()) {
            //Рука пуста: клиент UseItem для неё не пришлёт, больше ничего не будет - бьём сразу
            attack(player, target, minCharge(entries));
            return;
        }
        State state = state(player);
        state.pendingTargetId = target.getId();
        state.pendingTime = player.level().getGameTime();
    }

    //Вызывается после ServerPlayerGameMode.useItem(вторая рука): result - что получилось у предмета
    public static void onOffhandUse(ServerPlayer player, InteractionResult result) {
        State state = STATES.get(player);
        if (state == null || state.pendingTargetId < 0) {
            return;
        }
        int targetId = state.pendingTargetId;
        boolean fresh = player.level().getGameTime() - state.pendingTime <= PENDING_TTL_TICKS;
        state.pendingTargetId = -1;
        if (!fresh || result != InteractionResult.PASS) {
            return;
        }
        Entity target = player.level().getEntityOrPart(targetId);
        if (target == null) {
            return;
        }
        List<ProtocolEffectEntry> entries = ProtocolManager.entriesOf(player, ModProtocols.AMBIDEXTROUS);
        if (!entries.isEmpty()) {
            attack(player, target, minCharge(entries));
        }
    }

    private static State state(ServerPlayer player) {
        return STATES.computeIfAbsent(player, p -> {
            State created = new State();
            created.lastTime = p.level().getGameTime();
            created.lastOffhand = p.getOffhandItem().copy();
            return created;
        });
    }

    //============================== УДАР ==============================

    private static void attack(ServerPlayer player, Entity target, float minCharge) {
        //Те же отсечки, что у ванильного handleAttack (там за такие цели выкидывают из игры - здесь просто игнорируем)
        if (!player.isAlive() || player.isSpectator() || target == player || target.isRemoved()
                || target instanceof ItemEntity || target instanceof ExperienceOrb) {
            return;
        }
        //Обезоруженный не бьёт. Player.attack и так отменяется миксином Disarm, но тогда мы зря потратили бы перезарядку
        if (player.hasEffect(ModEffects.DISARM)) {
            return;
        }
        ServerLevel level = player.level();
        ItemStack weapon = player.getOffhandItem();
        //Копья бьют не обычным ударом, а выпадом - как и в ванили, обычным ударом ими не бьём
        if (weapon.has(DataComponents.PIERCING_WEAPON)
                || !weapon.isItemEnabled(level.enabledFeatures())
                || !player.isWithinAttackRange(weapon, target.getBoundingBox(), RANGE_BUFFER)) {
            return;
        }

        State state = state(player);
        if (swapAndAttack(player, target, state, minCharge)) {
            state.ticker = 0;
            player.swing(InteractionHand.OFF_HAND, true);
        }
    }

    //true - удар состоялся
    private static boolean swapAndAttack(ServerPlayer player, Entity target, State state, float minCharge) {
        AttackTickerAccess tickerAccess = (AttackTickerAccess) player;
        ItemStack mainBefore = player.getMainHandItem();
        ItemStack offBefore = player.getOffhandItem();
        //Что сейчас "навешено" на атрибуты - КОПИИ предметов, как lastEquipmentItems в ванили: если предмет
        //сломается от удара и опустеет, модификаторы с него всё равно нужно снять
        ItemStack mainSnapshot = mainBefore.copy();
        ItemStack offSnapshot = offBefore.copy();
        int mainTicker = tickerAccess.nohonor$getAttackStrengthTicker();

        boolean swapped = false;
        boolean attributesSwitched = false;
        boolean attacked = false;
        try {
            player.setItemSlot(EquipmentSlot.MAINHAND, offBefore);
            player.setItemSlot(EquipmentSlot.OFFHAND, mainBefore);
            swapped = true;

            detach(player, mainSnapshot, EquipmentSlot.MAINHAND);
            detach(player, offSnapshot, EquipmentSlot.OFFHAND);
            attach(player, offBefore, EquipmentSlot.MAINHAND);
            attach(player, mainBefore, EquipmentSlot.OFFHAND);
            attributesSwitched = true;

            int swappedTicker = Math.max(1, state.ticker);
            tickerAccess.nohonor$setAttackStrengthTicker(swappedTicker);
            if (!player.cannotAttackWithItem(offBefore, 0)
                    && player.getAttackStrengthScale(0.5F) >= minCharge) {
                player.attack(target);
                //Ванильный Player.attack обнуляет счётчик (onAttack), когда удар состоялся. Не обнулил - удар отменён
                //(цель не бьётся рукой, событие отменил мод защиты и т.п.): тогда ни замаха, ни перезарядки
                attacked = tickerAccess.nohonor$getAttackStrengthTicker() != swappedTicker;
            }
        } finally {
            if (swapped) {
                //Читаем руки заново: оружие могло сломаться (стало пустым), а в руках что-то поменяться
                ItemStack weaponNow = player.getMainHandItem();
                ItemStack otherNow = player.getOffhandItem();
                if (attributesSwitched) {
                    detach(player, offSnapshot, EquipmentSlot.MAINHAND);
                    detach(player, mainSnapshot, EquipmentSlot.OFFHAND);
                }
                player.setItemSlot(EquipmentSlot.MAINHAND, otherNow);
                player.setItemSlot(EquipmentSlot.OFFHAND, weaponNow);
                if (attributesSwitched) {
                    attach(player, otherNow, EquipmentSlot.MAINHAND);
                    attach(player, weaponNow, EquipmentSlot.OFFHAND);
                }
            }
            //Ванильный Player.attack обнулил подставленный счётчик - основной руке возвращаем её собственный
            tickerAccess.nohonor$setAttackStrengthTicker(mainTicker);
        }
        return attacked;
    }

    //Снять с игрока всё, что давал предмет в этом слоте (повторяет LivingEntity.stopLocationBasedEffects)
    private static void detach(ServerPlayer player, ItemStack stack, EquipmentSlot slot) {
        if (stack.isEmpty()) {
            return;
        }
        stack.forEachModifier(slot, (attribute, modifier) -> {
            AttributeInstance instance = player.getAttribute(attribute);
            if (instance != null) {
                instance.removeModifier(modifier);
            }
        });
        EnchantmentHelper.stopLocationBasedEffects(stack, player, slot);
    }

    //Навесить на игрока всё, что даёт предмет в этом слоте (повторяет вторую половину LivingEntity.collectEquipmentChanges)
    private static void attach(ServerPlayer player, ItemStack stack, EquipmentSlot slot) {
        if (stack.isEmpty() || stack.isBroken()) {
            return;
        }
        stack.forEachModifier(slot, (attribute, modifier) -> {
            AttributeInstance instance = player.getAttribute(attribute);
            if (instance != null) {
                instance.removeModifier(modifier.id());
                instance.addTransientModifier(modifier);
            }
        });
        EnchantmentHelper.runLocationChangedEffects(player.level(), stack, player, slot);
    }

}