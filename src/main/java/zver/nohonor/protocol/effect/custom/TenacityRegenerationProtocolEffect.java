
package zver.nohonor.protocol.effect.custom;

import net.minecraft.server.level.ServerPlayer;
import zver.nohonor.custom_mechanics.tenacity.TenacityData;
import zver.nohonor.protocol.effect.ProtocolEffect;
import zver.nohonor.protocol.effect.ProtocolEffectEntry;
import zver.nohonor.protocol.effect.util.PlayerState;

import java.util.List;

// Tenacity Regeneration:
// Каждые 10 секунд восстанавливает 1 единицу Стойкости.
//
// Таймер начинается заново при надевании протокола.
// После снятия протокола его состояние удаляется.
//give @s nohonor:protocol_neutral[nohonor:protocol_data={effects:[{effect:"tenacity_regeneration"}]}] 1
public class TenacityRegenerationProtocolEffect implements ProtocolEffect {

    private static final int REGEN_INTERVAL_TICKS = 10 * 20;
    private static final float REGEN_AMOUNT = 1.0f;

    private static final PlayerState<TimerState> STATE =
            new PlayerState<>(TimerState::new);

    private static final class TimerState {
        int ticks;
    }

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.tenacity_regeneration.desc";
    }

    @Override
    public List<zver.nohonor.protocol.effect.ParamSpec> params() {
        return List.of();
    }

    @Override
    public void onEquipped(ServerPlayer player, List<ProtocolEffectEntry> entries) {
        STATE.remove(player);
    }

    @Override
    public void onUnequipped(ServerPlayer player) {
        STATE.remove(player);
    }

    @Override
    public void onTick(ServerPlayer player, List<ProtocolEffectEntry> entries) {
        TimerState state = STATE.get(player);
        state.ticks++;

        if (state.ticks < REGEN_INTERVAL_TICKS) {
            return;
        }

        state.ticks = 0;

        TenacityData tenacity = (TenacityData) player;

        float current = tenacity.getTenacity();
        float maximum = tenacity.getMaxTenacity();

        tenacity.setTenacity(
                Math.min(maximum, current + REGEN_AMOUNT)
        );
    }

}
