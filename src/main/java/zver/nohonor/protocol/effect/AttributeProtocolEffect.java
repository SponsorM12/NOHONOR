package zver.nohonor.protocol.effect;

import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import zver.nohonor.NOHONOR;

import java.util.ArrayList;
import java.util.List;

//База для эффектов, которые целиком состоят из модификаторов атрибутов (как зелья Силы, Скорости, Гиганта).
//
//Как писать новый эффект:
//  1. Объяви "слоты" - постоянные тройки (атрибут, id модификатора, операция): static final Slot X = slot(...)
//  2. slots()     - верни список всех своих слотов (один и тот же всегда)
//  3. modifiers() - для надетого протокола верни X.with(сумма) по КАЖДОМУ слоту.
//                   Считать можно что угодно (параметры, биом, здоровье игрока) - меняется только сумма, а не набор слотов
//  4. params()    - перечисли параметры (ParamSpec), чтобы опечатки в /give попадали в лог
//
//Что делает база за тебя:
//  - если протокол НЕ надет (entries пустой), modifiers() не вызывается вообще: возвращаются слоты с нулевой суммой,
//    менеджер их снимает. Поэтому дорогие проверки (биом, инвентарь, ...) внутри modifiers() ничего не стоят
//    для тех, у кого протокола нет - а ProtocolManager спрашивает каждый эффект у каждого игрока каждый тик;
//  - набор слотов не зависит от состояния игрока по построению (требование ProtocolEffect.attributeModifiers).
//
//Операции атрибутов (как в ваниле):
//  ADD_VALUE             - прибавляется к базе (+4 здоровья)
//  ADD_MULTIPLIED_BASE   - проценты от БАЗЫ, все такие складываются между собой (+8% и +10% = +18% базы)
//  ADD_MULTIPLIED_TOTAL  - множитель ко всему итогу, каждый действует отдельно (x1.5 и x2 = x3)
public abstract class AttributeProtocolEffect implements ProtocolEffect {

    //Один модификатор: атрибут + id + операция фиксированы навсегда, меняется только сумма (with)
    public record Slot(Holder<Attribute> attribute, Identifier id, AttributeModifier.Operation operation) {

        public ProtocolAttributeModifier with(double amount) {
            return new ProtocolAttributeModifier(this.attribute, this.id, amount, this.operation);
        }
    }

    //idPath - уникальный в моде, формат protocol_<эффект>_<что>. Модификаторы транзитные (в NBT не пишутся),
    //поэтому переименовать id безопасно, но два эффекта с одним id испортят друг другу значения
    protected static Slot slot(Holder<Attribute> attribute, String idPath, AttributeModifier.Operation operation) {
        return new Slot(attribute, Identifier.fromNamespaceAndPath(NOHONOR.MOD_ID, idPath), operation);
    }

    //Все слоты эффекта. Всегда один и тот же набор
    protected abstract List<Slot> slots();

    //Суммы по слотам для НАДЕТОГО протокола (entries не пустой). Вернуть нужно with(...) по каждому слоту
    protected abstract List<ProtocolAttributeModifier> modifiers(ServerPlayer player, List<ProtocolEffectEntry> entries);

    @Override
    public final List<ProtocolAttributeModifier> attributeModifiers(ServerPlayer player, List<ProtocolEffectEntry> entries) {
        if (entries.isEmpty()) {
            List<Slot> slots = slots();
            List<ProtocolAttributeModifier> idle = new ArrayList<>(slots.size());
            for (Slot slot : slots) {
                idle.add(slot.with(0.0));
            }
            return idle;
        }
        return modifiers(player, entries);
    }

    //Сумма числового параметра по всем флагам (дубликаты складываются)
    protected static double sum(List<ProtocolEffectEntry> entries, ParamSpec spec) {
        double total = 0.0;
        for (ProtocolEffectEntry entry : entries) {
            total += entry.number(spec);
        }
        return total;
    }

    //Сумма процентного параметра, уже в долях: 12.5 -> 0.125
    protected static double percentSum(List<ProtocolEffectEntry> entries, ParamSpec spec) {
        return sum(entries, spec) / 100.0;
    }

    //Произведение числового параметра по всем флагам (множители перемножаются)
    protected static double product(List<ProtocolEffectEntry> entries, ParamSpec spec) {
        double total = 1.0;
        for (ProtocolEffectEntry entry : entries) {
            total *= entry.number(spec);
        }
        return total;
    }

}
