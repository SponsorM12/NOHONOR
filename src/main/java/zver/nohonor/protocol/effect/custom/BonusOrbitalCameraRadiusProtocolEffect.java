package zver.nohonor.protocol.effect.custom;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import zver.nohonor.protocol.effect.AttributeProtocolEffect;
import zver.nohonor.protocol.effect.ParamSpec;
import zver.nohonor.protocol.effect.ProtocolAttributeModifier;
import zver.nohonor.protocol.effect.ProtocolEffectEntry;

import java.util.List;

//Bonus Orbital Camera Radius: камера от третьего лица отъезжает дальше. CAMERA_DISTANCE, ADD_VALUE.
//Ванильный атрибут camera_distance (по умолчанию 4, максимум 32) синхронизируется клиенту штатно,
//отдельная клиентская часть не нужна. Виден только в режиме от третьего лица (F5).
//Параметры:
//  camera_distance_bonus - на сколько блоков дальше. По умолчанию 4 (камера на расстоянии 8)
//Несколько протоколов складываются.
//Пример: /give @s nohonor:protocol_neutral[nohonor:protocol_data={effects:[{effect:"bonus_orbital_camera_radius",params:{camera_distance_bonus:10f}}]}]
public class BonusOrbitalCameraRadiusProtocolEffect extends AttributeProtocolEffect {

    public static final ParamSpec CAMERA_DISTANCE_BONUS = ParamSpec.number("camera_distance_bonus", 4.0f, -100.0f, 100.0f);

    private static final Slot CAMERA = slot(Attributes.CAMERA_DISTANCE, "protocol_bonus_orbital_camera_radius",
            AttributeModifier.Operation.ADD_VALUE);
    private static final List<Slot> SLOTS = List.of(CAMERA);

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.bonus_orbital_camera_radius.desc";
    }

    @Override
    public List<ParamSpec> params() {
        return List.of(CAMERA_DISTANCE_BONUS);
    }

    @Override
    protected List<Slot> slots() {
        return SLOTS;
    }

    @Override
    protected List<ProtocolAttributeModifier> modifiers(ServerPlayer player, List<ProtocolEffectEntry> entries) {
        return List.of(CAMERA.with(sum(entries, CAMERA_DISTANCE_BONUS)));
    }

}
