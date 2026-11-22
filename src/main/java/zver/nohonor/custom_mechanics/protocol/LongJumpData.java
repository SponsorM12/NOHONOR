package zver.nohonor.custom_mechanics.protocol;

//Данные "прыжка в длину" игрока (протокол Forward Sprint Jump Bonus), которые клиент получает от сервера.
//Игрока двигает его клиент, а слоты протоколов на клиенте пусты (заполнены, только пока открыто меню протоколов),
//поэтому сервер каждый тик сам пишет сюда итог по надетым протоколам (ForwardSprintJumpBonusProtocolEffect),
//а синхронизирует его SynchedEntityData - так же, как Стойкость (TenacityData). Реализует PlayerLongJumpMixin.
//Единица - БЛОКИ дополнительной дальности прыжка на ровном месте. Как они превращаются в толчок - см. LongJumpHandler.
public interface LongJumpData {

    //Блоки, которые добавляются только при прыжке в спринте
    float getLongJumpSprint();

    void setLongJumpSprint(float blocks);

    //Блоки, которые добавляются при любом прыжке на ходу (флаги с require_sprint:false)
    float getLongJumpAlways();

    void setLongJumpAlways(float blocks);

}
