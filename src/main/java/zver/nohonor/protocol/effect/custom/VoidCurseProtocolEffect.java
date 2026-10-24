package zver.nohonor.protocol.effect.custom;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import zver.nohonor.protocol.effect.ProtocolEffect;
import zver.nohonor.protocol.effect.ProtocolEffectEntry;
import zver.nohonor.tag.ModTags;

import java.util.List;

public class VoidCurseProtocolEffect implements ProtocolEffect {

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.void_curse.desc";
    }

    //Всё, что есть у игрока, кроме протоколов, исчезает ДО того, как ваниль начнёт разбирать лут:
    //  keepInventory=false -> выбрасывать уже нечего;
    //  keepInventory=true  -> новому игроку (ServerPlayer.restoreFrom) копировать нечего.
    //Надетые протоколы лежат вне инвентаря (ProtocolContainerAccess) и не затрагиваются.
    @Override
    public void onDeath(ServerPlayer player, DamageSource source, List<ProtocolEffectEntry> entries) {
        //Inventory нумерует хотбар, основной инвентарь, броню и вторую руку одним списком слотов
        Inventory inventory = player.getInventory();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            if (!isProtocol(inventory.getItem(slot))) {
                inventory.setItem(slot, ItemStack.EMPTY);
            }
        }
        //Предмет "в руке" (на курсоре в открытом инвентаре) - тоже вещь игрока
        if (!isProtocol(player.containerMenu.getCarried())) {
            player.containerMenu.setCarried(ItemStack.EMPTY);
        }
    }

    //Протоколы, лежащие в инвентаре россыпью (не в слотах протоколов), Void Curse не трогает:
    //их судьбу решает ваниль (keepInventory). Тег включает и ядра
    private static boolean isProtocol(ItemStack stack) {
        return stack.is(ModTags.Items.PROTOCOLS);
    }

}