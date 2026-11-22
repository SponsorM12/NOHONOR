package zver.nohonor.protocol.effect.custom;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import zver.nohonor.protocol.effect.AttributeProtocolEffect;
import zver.nohonor.protocol.effect.ParamSpec;
import zver.nohonor.protocol.effect.ProtocolAttributeModifier;
import zver.nohonor.protocol.effect.ProtocolEffectEntry;
import zver.nohonor.protocol.effect.util.ItemMatcher;

import java.util.List;

//Small Body Bonus: игрок становится ниже, а если при этом в инвентаре нет мечей и топоров - ещё и быстрее и крепче.
//  1. Рост меньше на height_reduction блоков (SCALE, ADD_MULTIPLIED_BASE). Масштаб считается от роста игрока 1.8:
//     -0.35 блока = -0.194 масштаба. Меняется и ширина (она масштабируется вместе с ростом) - так делает сам атрибут.
//  2. Пока в инвентаре НЕТ оружия из списка weapons: +movement_speed_bonus_percent% к скорости (MOVEMENT_SPEED, BASE)
//     и -damage_reduction_percent% ко всему получаемому урону (modifyIncomingDamage, до брони).
//  "В инвентаре" = весь инвентарь: все слоты (хотбар тоже), обе руки и слоты брони. Предмет на курсоре не считается.
//Параметры:
//  height_reduction             - на сколько блоков ниже. По умолчанию 0.35
//  movement_speed_bonus_percent - бонус скорости без оружия, %. По умолчанию 40
//  damage_reduction_percent     - срез урона без оружия, %. По умолчанию 50
//  weapons                      - что считается оружием (строка: ID и #теги через запятую). По умолчанию "#minecraft:swords,#minecraft:axes"
//Несколько флагов: рост и скорость складываются, срезы урона перемножаются; каждый флаг сам смотрит на свой список weapons.
//Пример (оружием считать ещё и булаву): /give @s nohonor:protocol_neutral[nohonor:protocol_data={effects:[{effect:"small_body_bonus",params:{weapons:"#minecraft:swords,#minecraft:axes,minecraft:mace"}}]}]
public class SmallBodyBonusProtocolEffect extends AttributeProtocolEffect {

    public static final ParamSpec HEIGHT_REDUCTION = ParamSpec.number("height_reduction", 0.35f, 0.0f, 1.6f);
    public static final ParamSpec MOVEMENT_SPEED_BONUS_PERCENT =
            ParamSpec.number("movement_speed_bonus_percent", 40.0f, -100.0f, 1000.0f);
    public static final ParamSpec DAMAGE_REDUCTION_PERCENT =
            ParamSpec.number("damage_reduction_percent", 50.0f, 0.0f, 100.0f);
    public static final ParamSpec WEAPONS = ParamSpec.text("weapons", "#minecraft:swords,#minecraft:axes");

    //Рост игрока в блоках: от него считается масштаб
    private static final double PLAYER_HEIGHT = 1.8;

    private static final Slot SCALE = slot(Attributes.SCALE, "protocol_small_body_bonus_scale",
            AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
    private static final Slot SPEED = slot(Attributes.MOVEMENT_SPEED, "protocol_small_body_bonus_speed",
            AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
    private static final List<Slot> SLOTS = List.of(SCALE, SPEED);

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.small_body_bonus.desc";
    }

    @Override
    public List<ParamSpec> params() {
        return List.of(HEIGHT_REDUCTION, MOVEMENT_SPEED_BONUS_PERCENT, DAMAGE_REDUCTION_PERCENT, WEAPONS);
    }

    @Override
    protected List<Slot> slots() {
        return SLOTS;
    }

    //Нет ли у игрока ни одного предмета из списка weapons этого флага
    private static boolean unarmed(ServerPlayer player, ProtocolEffectEntry entry) {
        return !ItemMatcher.parse(entry.text(WEAPONS)).anyIn(player);
    }

    @Override
    protected List<ProtocolAttributeModifier> modifiers(ServerPlayer player, List<ProtocolEffectEntry> entries) {
        double scale = 0.0;
        double speed = 0.0;
        for (ProtocolEffectEntry entry : entries) {
            scale -= entry.number(HEIGHT_REDUCTION) / PLAYER_HEIGHT;
            if (unarmed(player, entry)) {
                speed += entry.number(MOVEMENT_SPEED_BONUS_PERCENT) / 100.0;
            }
        }
        return List.of(SCALE.with(scale), SPEED.with(speed));
    }

    //Срез урона: до брони и чар (так проходят все ваниль-расчёты), по ЛЮБОМУ источнику урона
    @Override
    public float modifyIncomingDamage(ServerPlayer victim, DamageSource source,
                                      float damage, List<ProtocolEffectEntry> entries) {
        float multiplier = 1.0f;
        for (ProtocolEffectEntry entry : entries) {
            if (unarmed(victim, entry)) {
                multiplier *= 1.0f - entry.number(DAMAGE_REDUCTION_PERCENT) / 100.0f;
            }
        }
        return damage * multiplier;
    }

}
