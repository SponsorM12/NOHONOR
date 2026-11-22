package zver.nohonor.protocol.effect.custom;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import zver.nohonor.protocol.effect.ParamSpec;
import zver.nohonor.protocol.effect.ProtocolEffect;
import zver.nohonor.protocol.effect.ProtocolEffectEntry;
import zver.nohonor.protocol.effect.TotemUse;
import zver.nohonor.protocol.effect.util.TotemUtil;

import java.util.List;

//Auto Totem Equip: когда Тотем бессмертия в руке сработал, следующий тотем из инвентаря сам встаёт В ЭТУ ЖЕ руку.
//Берётся первый тотем основного инвентаря (хотбар слева направо, потом сумка). Если тотем сработал не из руки
//(Inventory Totem Activation) или в руке после срабатывания что-то осталось - ничего не происходит.
//Параметров нет.
public class AutoTotemEquipProtocolEffect implements ProtocolEffect {

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.auto_totem_equip.desc";
    }

    @Override
    public List<ParamSpec> params() {
        return List.of();
    }

    @Override
    public void onTotemUsed(ServerPlayer owner, TotemUse use, List<ProtocolEffectEntry> entries) {
        InteractionHand hand = use.hand();
        if (use.user() != owner || hand == null) {
            return;
        }
        //Рука должна опустеть: у модовых тотемов стопка может быть больше одного предмета
        if (!owner.getItemInHand(hand).isEmpty()) {
            return;
        }
        int slot = TotemUtil.findInventoryTotem(owner);
        if (slot < 0) {
            return;
        }
        Inventory inventory = owner.getInventory();
        ItemStack next = inventory.getItem(slot);
        inventory.setItem(slot, ItemStack.EMPTY);
        owner.setItemInHand(hand, next);
    }

}
