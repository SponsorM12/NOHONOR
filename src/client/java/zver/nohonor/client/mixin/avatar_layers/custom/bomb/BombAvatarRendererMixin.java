package zver.nohonor.client.mixin.avatar_layers.custom.bomb;

import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zver.nohonor.client.avatar_layers.bomb.BombRenderStateAccessor;
import zver.nohonor.custom_mechanics.avatar_layers.bomb.BombData;

@Mixin(AvatarRenderer.class)
public abstract class BombAvatarRendererMixin {

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void nohonor$extractBomb(Avatar entity, AvatarRenderState state, float partialTicks, CallbackInfo ci) {
        BombRenderStateAccessor accessor = (BombRenderStateAccessor) state;
        if (entity instanceof Player player) {
            accessor.nohonor$setBombLevel(((BombData) player).getBombLevel());
        } else {
            accessor.nohonor$setBombLevel(0);
        }
    }

}
