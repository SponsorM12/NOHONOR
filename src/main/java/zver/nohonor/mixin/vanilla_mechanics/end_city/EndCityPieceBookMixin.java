package zver.nohonor.mixin.vanilla_mechanics.end_city;

import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.levelgen.structure.structures.EndCityPieces;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import zver.nohonor.vanilla_mechanics.end_city.TridentCoalitionBooks;

@Mixin(EndCityPieces.EndCityPiece.class)
public class EndCityPieceBookMixin {

    //КОРАБЛЬ ЭНДА: вместо Элитры - записная книжка Трезубцевой Коалиции.
    //В ваниле метка "Elytra" в файле корабля (ship_without_elytra.nbt) создаёт рамку: itemFrame.setItem(new ItemStack(Items.ELYTRA), false) в методе handleDataMarker.
    //Подменяем только первый аргумент этого вызова; сама рамка, её положение и поворот остаются ванильными.
    //Проверка на Элитру - страховка: любой другой предмет, если Mojang когда-нибудь положит его в рамку, остаётся как есть.
    @ModifyArg(method = "handleDataMarker", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/decoration/ItemFrame;setItem(Lnet/minecraft/world/item/ItemStack;Z)V"),
            index = 0)
    private ItemStack nohonor$coalitionBookInsteadOfElytra(ItemStack original) {
        if (original.getItem() != Items.ELYTRA) {
            return original;
        }
        return TridentCoalitionBooks.create(RandomSource.create());
    }

}
