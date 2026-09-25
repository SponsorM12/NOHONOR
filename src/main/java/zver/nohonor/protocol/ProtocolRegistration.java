package zver.nohonor.protocol;

import net.minecraft.world.item.Item;
import zver.nohonor.protocol.effect.ProtocolEffect;

import java.util.function.Supplier;

public record ProtocolRegistration(
        String id,
        int stars,
        Supplier<Item> item,
        String nameKey,
        Supplier<ProtocolEffect> effect
) {

}