package zver.nohonor.protocol.effect.custom;

import zver.nohonor.protocol.effect.ParamSpec;
import zver.nohonor.protocol.effect.ProtocolEffect;

import java.util.List;

//Inventory Totem Activation: Тотемы бессмертия срабатывают из основного инвентаря (хотбар и сумка), а не только из рук.
//Сам эффект - переключатель: всю работу делает LivingEntityTotemMixin, он спрашивает ProtocolManager.isActive(..., INVENTORY_TOTEM_ACTIVATION).
//Порядок: тотем в руке всегда раньше (его берёт ваниль), и только если в руках тотемов нет - первый тотем инвентаря.
//Работает так же, как ванильный тотем: тратится один предмет, считается статистика и достижения, здоровье 1, эффекты тотема, анимация.
//Не работает под Блоком воскрешения (NO_REVIVE) и вместе с Inventory Preservation (тот выключает предметные тотемы).
//Параметров нет.
public class InventoryTotemActivationProtocolEffect implements ProtocolEffect {

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.inventory_totem_activation.desc";
    }

    @Override
    public List<ParamSpec> params() {
        return List.of();
    }

}
