package zver.nohonor.protocol.effect.custom;

import net.minecraft.server.level.ServerPlayer;
import zver.nohonor.custom_mechanics.protocol.OffhandAttackManager;
import zver.nohonor.protocol.effect.ProtocolEffect;
import zver.nohonor.protocol.effect.ProtocolEffectEntry;

import java.util.List;

//Ambidextrous: ПКМ по сущности бьёт второй рукой, если она пуста или предмету в ней нечего применить
//(еда, лук, щит, зелья и прочее со своим применением работают как обычно).
//Сама логика удара - в OffhandAttackManager (её вызывают два миксина); здесь только счётчик перезарядки второй руки.
public class AmbidextrousProtocolEffect implements ProtocolEffect {

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.ambidextrous.desc";
    }

    @Override
    public void onTick(ServerPlayer player, List<ProtocolEffectEntry> entries) {
        OffhandAttackManager.tick(player);
    }

}