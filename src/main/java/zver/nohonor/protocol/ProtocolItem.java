package zver.nohonor.protocol;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import zver.nohonor.item.ModDataComponents;
import zver.nohonor.protocol.ModProtocols;
import zver.nohonor.protocol.ProtocolData;
import zver.nohonor.protocol.ProtocolRegistration;
import zver.nohonor.protocol.effect.ProtocolEffectEntry;

import java.util.function.Consumer;

public class ProtocolItem extends Item {

    public ProtocolItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    private static ProtocolData dataOf(ItemStack stack) {
        return stack.has(ModDataComponents.PROTOCOL_DATA)
                ? stack.get(ModDataComponents.PROTOCOL_DATA)
                : ProtocolData.EMPTY;
    }

    @Override
    public Component getName(ItemStack stack) {
        ProtocolData data = dataOf(stack);
        if (data.effects().isEmpty()) {
            return super.getName(stack);
        }
        ProtocolRegistration first = ModProtocols.get(data.effects().get(0).effectId());
        return first != null ? Component.translatable(first.nameKey()) : super.getName(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, tooltip, flag);

        for (ProtocolEffectEntry entry : dataOf(stack).effects()) {
            ProtocolRegistration registration = ModProtocols.get(entry.effectId());
            if (registration == null) {
                continue; //неизвестный/устаревший id - молча пропускаем, не валим тултип целиком
            }
            tooltip.accept(Component.translatable(registration.effect().get().descriptionKey()));
        }
    }

}