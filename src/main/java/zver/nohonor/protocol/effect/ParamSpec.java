package zver.nohonor.protocol.effect;

//Описание одного именованного параметра эффекта - того, что пишется в params в /give.
//Имя, значение по умолчанию и границы лежат в одном месте: число в коде и число в описании не расходятся,
//а опечатку в имени ProtocolManager находит сам и пишет в лог (см. ProtocolEffect.params).
//Три вида:
//  NUMBER - число:          params:{bonus_percent:8f}
//  TOGGLE - переключатель:  params:{sunburn:false}   (в NBT это 0b/1b, читается как число 0/1)
//  TEXT   - строка:         params:{biome_tag:"nohonor:forest_biomes"}
//Читать значение из флага: entry.number(SPEC) / entry.toggle(SPEC) / entry.text(SPEC)
public final class ParamSpec {

    public enum Kind {
        NUMBER, TOGGLE, TEXT
    }

    private final String key;
    private final Kind kind;
    private final float defaultNumber;
    private final String defaultText;
    private final float min;
    private final float max;

    private ParamSpec(String key, Kind kind, float defaultNumber, String defaultText, float min, float max) {
        this.key = key;
        this.kind = kind;
        this.defaultNumber = defaultNumber;
        this.defaultText = defaultText;
        this.min = min;
        this.max = max;
    }

    //Число. Значение из /give обрезается до [min, max] - защита от опечатки вроде лишнего нуля
    public static ParamSpec number(String key, float defaultValue, float min, float max) {
        return new ParamSpec(key, Kind.NUMBER, defaultValue, "", min, max);
    }

    //Число без границ
    public static ParamSpec number(String key, float defaultValue) {
        return number(key, defaultValue, -Float.MAX_VALUE, Float.MAX_VALUE);
    }

    public static ParamSpec toggle(String key, boolean defaultValue) {
        return new ParamSpec(key, Kind.TOGGLE, defaultValue ? 1.0f : 0.0f, "", 0.0f, 1.0f);
    }

    public static ParamSpec text(String key, String defaultValue) {
        return new ParamSpec(key, Kind.TEXT, 0.0f, defaultValue, 0.0f, 0.0f);
    }

    public String key() {
        return this.key;
    }

    public Kind kind() {
        return this.kind;
    }

    public float defaultNumber() {
        return this.defaultNumber;
    }

    public boolean defaultToggle() {
        return this.defaultNumber != 0.0f;
    }

    public String defaultText() {
        return this.defaultText;
    }

    //Обрезает число до границ. NaN (бывает, если в NBT написали NaNf) заменяется значением по умолчанию
    public float clamp(float value) {
        if (Float.isNaN(value)) {
            return this.defaultNumber;
        }
        return Math.max(this.min, Math.min(this.max, value));
    }

}
