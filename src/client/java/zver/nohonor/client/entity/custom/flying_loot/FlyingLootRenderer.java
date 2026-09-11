package zver.nohonor.client.entity.custom.flying_loot;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import zver.nohonor.entity.custom.flying_loot.FlyingLootEntity;

//По образцу PedestalBlockEntityRenderer - ItemModelResolver напрямую,
//без полноценного ItemEntity/ItemEntityRenderer (см. комментарий в FlyingLootEntity)
public class FlyingLootRenderer extends EntityRenderer<FlyingLootEntity, FlyingLootRenderState> {

    private final ItemModelResolver itemModelResolver;

    public FlyingLootRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.itemModelResolver = context.getItemModelResolver();
    }

    @Override
    public FlyingLootRenderState createRenderState() {
        return new FlyingLootRenderState();
    }

    @Override
    public void extractRenderState(FlyingLootEntity entity, FlyingLootRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.age = entity.tickCount;
        this.itemModelResolver.updateForTopItem(state.itemStackRenderState,
                entity.getItem(), ItemDisplayContext.GROUND, entity.level(), null, 0);
    }

    @Override
    public void submit(FlyingLootRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.scale(1.0f, 1.0f, 1.0f);
        poseStack.mulPose(Axis.YP.rotationDegrees((state.age * 6.0f) % 360.0f));

        state.itemStackRenderState.submit(poseStack, submitNodeCollector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);

        poseStack.popPose();
    }

}