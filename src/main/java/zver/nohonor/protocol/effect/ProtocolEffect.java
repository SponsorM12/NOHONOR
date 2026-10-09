package zver.nohonor.protocol.effect;

public interface ProtocolEffect {
    String descriptionKey();

    //null по умолчанию - у эффекта просто нет расширенного описания,
    //существующие DamageBoostProtocolEffect/UndeadProtocolEffect/заглушки
    //трогать не нужно вообще
    default String extendedDescriptionKey() {
        return null;
    }

}