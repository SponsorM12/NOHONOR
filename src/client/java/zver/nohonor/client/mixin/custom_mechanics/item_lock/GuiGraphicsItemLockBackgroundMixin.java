package zver.nohonor.client.mixin.custom_mechanics.item_lock;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zver.nohonor.NOHONOR;
import zver.nohonor.item.ModDataComponents;

//Рамка лока должна попасть в render-ноду НИЖЕ иконки предмета. В новом
//submission-пайплайне (GuiRenderState/страты/ноды) элементы с пересекающимися
//bounds не сортируются как попало - тот, кто засабмитился РАНЬШЕ, гарантированно
//получает более раннюю (нижнюю) ноду и рисуется первым, т.е. "позади". Поэтому
//сабмитим рамку в HEAD у item(...) - ДО того, как ванильный код засабмитит
//саму иконку предмета
//
//renderItem тоже переименовали вместе с классом - теперь это просто item(...).
//Все три public-перегрузки (ItemStack,x,y / +seed / +LivingEntity) сходятся
//в один private item(LivingEntity owner, Level level, ItemStack, x, y, seed) -
//хукаем именно его, чтобы поймать вызов независимо от того, какую перегрузку
//дёрнул конкретный экран
@Mixin(GuiGraphicsExtractor.class)
public abstract class GuiGraphicsItemLockBackgroundMixin {

    private static final Identifier LOCK_FRAME_TEXTURE =
            Identifier.fromNamespaceAndPath(NOHONOR.MOD_ID, "textures/gui/item_decoration/lock_item.png");

    @Inject(
            method = "item(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;III)V",
            at = @At("HEAD")
    )

    private void nohonor$drawLockFrameBehindItem(LivingEntity owner, Level level, ItemStack stack, int x, int y, int seed, CallbackInfo ci) {
        if (!stack.has(ModDataComponents.LOCKED)) return;

        GuiGraphicsExtractor self = (GuiGraphicsExtractor) (Object) this;
        self.blit(RenderPipelines.GUI_TEXTURED, LOCK_FRAME_TEXTURE, x, y, 0.0f, 0.0f, 16, 16, 16, 16);
    }

}
