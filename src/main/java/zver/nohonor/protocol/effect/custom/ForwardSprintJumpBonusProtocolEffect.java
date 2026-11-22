package zver.nohonor.protocol.effect.custom;

import net.minecraft.server.level.ServerPlayer;
import zver.nohonor.custom_mechanics.protocol.LongJumpData;
import zver.nohonor.protocol.effect.ParamSpec;
import zver.nohonor.protocol.effect.ProtocolEffect;
import zver.nohonor.protocol.effect.ProtocolEffectEntry;

import java.util.List;

//Forward Sprint Jump Bonus (прыжок в длину): в момент прыжка игрока толкает вперёд по ходу движения, и прыжок на ровном месте
//становится длиннее на N БЛОКОВ. Высота прыжка НЕ меняется - ни атрибутом, ни иначе: это чистый горизонтальный толчок
//(для высоты есть Jump Height Bonus; вместе они складываются: выше и дальше).
//
//Как работает. Игрока двигает его клиент, поэтому толчок прибавляется на КЛИЕНТЕ сразу после ванильного прыжка (без задержки
//на пинг): см. LongJumpHandler и клиентский миксин LivingEntityLongJumpMixin. Слоты протоколов на клиенте пусты, поэтому
//этот эффект каждый тик пишет итог по надетым флагам в синхронизируемые данные игрока (LongJumpData, PlayerLongJumpMixin).
//Величина толчка подбирается под реальную силу прыжка (JumpMath), так что "+3 блока" остаются +3 блока с Прыгучестью и т.п.
//
//Параметры:
//  jump_length_bonus - на сколько блоков дальше прыжок на ровном месте. По умолчанию 3 (ванильный прыжок в спринте ~3.6 блока)
//  require_sprint    - true (по умолчанию): толчок только при прыжке в спринте; false: при любом прыжке на ходу (стоя на месте
//                      направления движения нет, и толчка тоже нет). У разных флагов настройка своя: блоки считаются раздельно
//Несколько флагов складывают блоки.
//Пример: /give @s nohonor:protocol_neutral[nohonor:protocol_data={effects:[{effect:"forward_sprint_jump_bonus",params:{jump_length_bonus:5f,require_sprint:false}}]}]
public class ForwardSprintJumpBonusProtocolEffect implements ProtocolEffect {

    public static final ParamSpec JUMP_LENGTH_BONUS = ParamSpec.number("jump_length_bonus", 3.0f, 0.0f, 32.0f);
    public static final ParamSpec REQUIRE_SPRINT = ParamSpec.toggle("require_sprint", true);

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.forward_sprint_jump_bonus.desc";
    }

    @Override
    public List<ParamSpec> params() {
        return List.of(JUMP_LENGTH_BONUS, REQUIRE_SPRINT);
    }

    //Каждый тик: если заменить один предмет с этим эффектом другим, onEquipped не сработает, а значение должно обновиться.
    //SynchedEntityData.set клиенту отправляет только настоящее изменение, так что запись каждый тик ничего не стоит
    @Override
    public void onTick(ServerPlayer player, List<ProtocolEffectEntry> entries) {
        float sprintOnly = 0.0f;
        float always = 0.0f;
        for (ProtocolEffectEntry entry : entries) {
            float blocks = entry.number(JUMP_LENGTH_BONUS);
            if (entry.toggle(REQUIRE_SPRINT)) {
                sprintOnly += blocks;
            } else {
                always += blocks;
            }
        }
        publish(player, sprintOnly, always);
    }

    @Override
    public void onUnequipped(ServerPlayer player) {
        publish(player, 0.0f, 0.0f);
    }

    private static void publish(ServerPlayer player, float sprintOnly, float always) {
        LongJumpData data = (LongJumpData) player;
        data.setLongJumpSprint(sprintOnly);
        data.setLongJumpAlways(always);
    }

}
