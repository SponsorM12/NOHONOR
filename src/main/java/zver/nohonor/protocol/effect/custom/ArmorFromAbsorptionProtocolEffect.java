package zver.nohonor.protocol.effect.custom;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import zver.nohonor.protocol.effect.AttributeProtocolEffect;
import zver.nohonor.protocol.effect.ParamSpec;
import zver.nohonor.protocol.effect.ProtocolAttributeModifier;
import zver.nohonor.protocol.effect.ProtocolEffectEntry;

import java.util.List;

//Armor From Absorption: броня растёт на столько же, сколько у игрока сейчас Поглощения (золотые сердца), 1 к 1.
//ARMOR, ADD_VALUE, сумма пересчитывается каждый тик: съел золотое яблоко - броня выросла,
//Поглощение потратилось на удар - броня упала.
//Параметров нет. Несколько протоколов складываются (два протокола = +2 брони за каждую единицу Поглощения).
//Потолок брони в ванили - 30 (атрибут ARMOR).
//Пример: /give @s nohonor:protocol_neutral[nohonor:protocol_data={effects:[{effect:"armor_from_absorption"}]}]
public class ArmorFromAbsorptionProtocolEffect extends AttributeProtocolEffect {

    private static final Slot ARMOR = slot(Attributes.ARMOR, "protocol_armor_from_absorption",
            AttributeModifier.Operation.ADD_VALUE);
    private static final List<Slot> SLOTS = List.of(ARMOR);

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.armor_from_absorption.desc";
    }

    @Override
    public List<ParamSpec> params() {
        return List.of();
    }

    @Override
    protected List<Slot> slots() {
        return SLOTS;
    }

    @Override
    protected List<ProtocolAttributeModifier> modifiers(ServerPlayer player, List<ProtocolEffectEntry> entries) {
        return List.of(ARMOR.with((double) player.getAbsorptionAmount() * entries.size()));
    }

}
