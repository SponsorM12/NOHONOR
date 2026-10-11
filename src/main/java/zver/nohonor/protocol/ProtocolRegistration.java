package zver.nohonor.protocol;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import zver.nohonor.item.ModDataComponents;
import zver.nohonor.protocol.effect.ProtocolEffect;
import zver.nohonor.protocol.effect.ProtocolEffectEntry;

import java.util.List;
import java.util.function.Supplier;

public record ProtocolRegistration(
        String id,
        int stars,
        Supplier<Item> item,
        String nameKey,
        Supplier<ProtocolEffect> effect
) {

    //Готовый стак этого протокола
    public ItemStack createStack() {
        ItemStack stack = new ItemStack(this.item.get());
        stack.set(ModDataComponents.PROTOCOL_DATA, new ProtocolData(List.of(
                new ProtocolEffectEntry(this.id, this.effect.get().defaultValue())
        )));
        return stack;
    }

}