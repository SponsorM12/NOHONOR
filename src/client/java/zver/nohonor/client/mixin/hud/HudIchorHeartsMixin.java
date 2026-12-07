package zver.nohonor.client.mixin.hud;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zver.nohonor.client.hud.ichor.IchorHeartSprites;
import zver.nohonor.effect.ModEffects;

@Mixin(Hud.class)
public abstract class HudIchorHeartsMixin {

    @Shadow
    @Final
    private Minecraft minecraft;

    //Сердечки при эффекте Ихор. Ваниль рисует каждое сердце отдельным вызовом extractHeart: сначала подложку (CONTAINER), потом само
    //сердце цвета "Обычное / Отравление / Иссушение / Заморозка", потом золотые (ABSORBING). Пока на игроке Ихор, "цветные" сердца
    //заменяем на свои (поверх Яда и Иссушения - Ихор главнее); подложку и золотые сердца не трогаем.
    //Параметры как у ванили: hardcore - хардкорный мир, blinking - белая вспышка после урона, half - половинка сердца
    @Inject(method = "extractHeart", at = @At("HEAD"), cancellable = true)
    private void nohonor$ichorHeart(GuiGraphicsExtractor graphics, Hud.HeartType type, int x, int y,
                                    boolean hardcore, boolean blinking, boolean half, CallbackInfo ci) {
        Player player = this.minecraft.player;
        if (player == null || !player.hasEffect(ModEffects.ICHOR)) {
            return;
        }
        //Имя, а не константа: так сборка не зависит от точного написания имён остальных типов сердец
        if (type == Hud.HeartType.CONTAINER || type.name().equals("ABSORBING")) {
            return;
        }
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, IchorHeartSprites.get(hardcore, half, blinking), x, y, 9, 9);
        ci.cancel();
    }

}
