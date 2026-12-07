package zver.nohonor.client.avatar_layers.bomb;

public interface BombRenderStateAccessor {

    //0 - эффекта Бомба нет; иначе уровень эффекта (amplifier + 1)
    int nohonor$getBombLevel();
    void nohonor$setBombLevel(int level);

}
