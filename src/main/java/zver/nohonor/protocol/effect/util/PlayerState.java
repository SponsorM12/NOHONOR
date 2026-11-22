package zver.nohonor.protocol.effect.util;

import net.minecraft.server.level.ServerPlayer;

import java.lang.ref.WeakReference;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;

//Состояние эффекта на одного игрока (таймеры, прошлые значения, ...). Лежит в static-поле эффекта:
//  private static final PlayerState<MyState> STATE = new PlayerState<>(MyState::new);
//  MyState state = STATE.get(player);
//
//Зачем это, а не Map<ServerPlayer, ...> или Map<UUID, ...>:
//  - Entity.equals/hashCode в ванили сравнивают только id сущности, а при респауне новому объекту игрока
//    достаётся тот же id: ключ-игрок "узнаёт" состояние прошлой жизни (WeakHashMap этого не лечит);
//  - UUID переживает и респаун, и выход с сервера: прошлая жизнь так же "прилипает".
//Здесь состояние привязано именно к ОБЪЕКТУ игрока (сравнение по ==): новый объект (вход в мир, респаун,
//возврат из Энда) получает чистое состояние, запись старого объекта выбрасывается. Смена измерения
//через портал объект не меняет - состояние сохраняется.
//Только серверный поток (как и вся логика протоколов).
public final class PlayerState<T> {

    private record Slot<T>(WeakReference<ServerPlayer> owner, T value) {
    }

    private final Map<UUID, Slot<T>> slots = new HashMap<>();
    private final Supplier<T> factory;

    //factory создаёт чистое состояние для нового объекта игрока
    public PlayerState(Supplier<T> factory) {
        this.factory = factory;
    }

    //Состояние этого объекта игрока; если его ещё нет (или объект новый) - создаётся чистое
    public T get(ServerPlayer player) {
        Slot<T> slot = this.slots.get(player.getUUID());
        if (slot == null || slot.owner().get() != player) {
            //Объект игрока новый. Заодно выбрасываем записи тех, кто давно вышел (их объект уже собран сборщиком мусора)
            this.slots.values().removeIf(old -> old.owner().get() == null);
            slot = new Slot<>(new WeakReference<>(player), this.factory.get());
            this.slots.put(player.getUUID(), slot);
        }
        return slot.value();
    }

    //Состояние этого объекта игрока или null, если его нет (ничего не создаёт)
    public T peek(ServerPlayer player) {
        Slot<T> slot = this.slots.get(player.getUUID());
        return slot != null && slot.owner().get() == player ? slot.value() : null;
    }

    //Забыть состояние этого объекта игрока
    public void remove(ServerPlayer player) {
        Slot<T> slot = this.slots.get(player.getUUID());
        if (slot != null && slot.owner().get() == player) {
            this.slots.remove(player.getUUID());
        }
    }

    //Нет ни одной записи (быстрая проверка "некого обрабатывать"). Записи вышедших игроков могут
    //ещё какое-то время висеть - тогда вернётся false, это безвредно
    public boolean isEmpty() {
        return this.slots.isEmpty();
    }

}
