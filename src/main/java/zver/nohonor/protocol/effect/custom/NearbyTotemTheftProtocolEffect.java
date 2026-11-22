package zver.nohonor.protocol.effect.custom;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import zver.nohonor.protocol.effect.ParamSpec;
import zver.nohonor.protocol.effect.ProtocolEffect;
import zver.nohonor.protocol.effect.ProtocolEffectEntry;
import zver.nohonor.protocol.effect.TotemUse;

import java.util.List;

//Nearby Totem Theft: если ДРУГОЙ игрок в радиусе активирует Тотем бессмертия, его тотем срабатывает как обычно (игрок спасён),
//а владелец протокола получает КОПИЮ этого тотема в инвентарь. Нет места - копия пропадает (на землю не падает).
//Если рядом несколько воров, тотем достаётся одному - тому, кто ближе к владельцу тотема (остальные видят TotemUse.isClaimed()).
//Если у обоих игроков есть этот протокол, каждый срабатывающий тотем копируется другому: "борьба за тотем" задумана так.
//Тотем моба и собственный тотем не воруются; расстояние - от ног до ног.
//Параметры:
//  radius - радиус кражи в блоках (по умолчанию 32)
//Несколько флагов - берётся наибольший радиус.
//Пример (радиус 16): /give @s nohonor:protocol_neutral[nohonor:protocol_data={effects:[{effect:"nearby_totem_theft",params:{radius:16f}}]}]
public class NearbyTotemTheftProtocolEffect implements ProtocolEffect {

    public static final ParamSpec RADIUS = ParamSpec.number("radius", 32.0f, 0.0f, 256.0f);

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.nearby_totem_theft.desc";
    }

    @Override
    public List<ParamSpec> params() {
        return List.of(RADIUS);
    }

    @Override
    public void onTotemUsed(ServerPlayer owner, TotemUse use, List<ProtocolEffectEntry> entries) {
        if (use.isClaimed() || use.user() == owner || !(use.user() instanceof ServerPlayer victim)) {
            return;
        }
        double radius = largest(entries, RADIUS);
        if (owner.distanceToSqr(victim) > radius * radius) {
            return;
        }
        //Тотем занят этим вором, даже если места нет: тогда он пропадает и дальним ворам не достаётся
        use.claim();
        ItemStack loot = use.totem().copy();
        owner.getInventory().add(loot);
    }

    private static float largest(List<ProtocolEffectEntry> entries, ParamSpec spec) {
        float best = 0.0f;
        for (ProtocolEffectEntry entry : entries) {
            best = Math.max(best, entry.number(spec));
        }
        return best;
    }

}
