package zver.nohonor.custom_mechanics.avatar_layers.bomb;

//Состояние эффекта Бомба для отрисовки над игроком (клиент читает то, что сервер синхронизирует).
//Реализует PlayerBombMixin. Значение ставит BombSync - не вызывай setBombLevel откуда попало
public interface BombData {

    //0 - эффекта Бомба нет; иначе уровень эффекта (amplifier + 1)
    int getBombLevel();

    void setBombLevel(int level);

}
