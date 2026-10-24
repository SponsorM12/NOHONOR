package zver.nohonor.protocol.effect;

import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

//Один модификатор атрибута, который эффект протокола накладывает на игрока, пока протокол надет.
//amount == 0 значит "сейчас модификатора быть не должно" (менеджер его снимет)
public record ProtocolAttributeModifier(Holder<Attribute> attribute, Identifier id,
                                        double amount, AttributeModifier.Operation operation) {

}