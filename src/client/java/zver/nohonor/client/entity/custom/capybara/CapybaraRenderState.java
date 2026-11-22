package zver.nohonor.client.entity.custom.capybara;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.AnimationState;
import zver.nohonor.entity.variant.CapybaraVariant;

public class CapybaraRenderState extends LivingEntityRenderState {
    public final AnimationState idleAnimationState = new AnimationState();
    public CapybaraVariant variant;

}