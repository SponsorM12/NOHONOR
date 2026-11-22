package zver.nohonor.protocol.effect.custom;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import zver.nohonor.protocol.effect.ParamSpec;
import zver.nohonor.protocol.effect.ProtocolEffect;
import zver.nohonor.protocol.effect.ProtocolEffectEntry;

import java.util.List;

//Inventory Preservation: Тотемы бессмертия у игрока НЕ работают, зато при смерти он сохраняет весь инвентарь и опыт.
//Это ванильное keepInventory=true, включённое только для этого игрока. Из чего складывается:
//  - тотемы-предметы выключены: LivingEntityTotemMixin (п.4 порядка решений) отвечает "не спасён";
//  - вещи не выпадают и опыт не падает шарами: PlayerKeepInventoryMixin (Player.dropEquipment и Player.getBaseExperienceReward);
//  - на новом игроке после возрождения: onRespawn (ниже) возвращает все слоты инвентаря, выбранный слот, опыт и счёт.
//    Ваниль сама это делает только для настоящего keepInventory.
//Void Curse главнее: он очищает инвентарь при смерти раньше, сохранять нечего.
//Протоколы переносятся и без этого эффекта (они лежат вне инвентаря).
//True Immortality (спасение без предмета) работает: выключены только предметные тотемы.
//Параметров нет.
public class InventoryPreservationProtocolEffect implements ProtocolEffect {

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.inventory_preservation.desc";
    }

    @Override
    public List<ParamSpec> params() {
        return List.of();
    }

    //Возрождение: новый игрок получает копию инвентаря и опыта прежнего.
    //Если включено ванильное keepInventory, ваниль уже сделала то же самое - повтор безвреден (слоты просто перезаписываются копиями тех же вещей)
    @Override
    public void onRespawn(ServerPlayer oldPlayer, ServerPlayer newPlayer, List<ProtocolEffectEntry> entries) {
        Inventory from = oldPlayer.getInventory();
        Inventory to = newPlayer.getInventory();
        int slots = Math.min(from.getContainerSize(), to.getContainerSize());
        for (int slot = 0; slot < slots; slot++) {
            to.setItem(slot, from.getItem(slot).copy());
        }
        to.setSelectedSlot(from.getSelectedSlot());
        newPlayer.experienceLevel = oldPlayer.experienceLevel;
        newPlayer.totalExperience = oldPlayer.totalExperience;
        newPlayer.experienceProgress = oldPlayer.experienceProgress;
        newPlayer.setScore(oldPlayer.getScore());
    }

}
