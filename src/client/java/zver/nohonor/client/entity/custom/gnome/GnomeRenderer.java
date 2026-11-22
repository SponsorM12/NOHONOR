package zver.nohonor.client.entity.custom.gnome;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import zver.nohonor.NOHONOR;
import zver.nohonor.client.entity.ModModelLayerLocations;
import zver.nohonor.entity.custom.GnomeEntity;

public class GnomeRenderer extends MobRenderer<GnomeEntity, GnomeRenderState, GnomeModel> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(NOHONOR.MOD_ID, "textures/entity/gnome/gnome.png");

    public GnomeRenderer(EntityRendererProvider.Context context) {
        super(context, new GnomeModel(context.bakeLayer(ModModelLayerLocations.GNOME)), 0.375f); // 0.375 shadow radius
    }

    @Override
    public GnomeRenderState createRenderState() {
        return new GnomeRenderState();
    }

    @Override
    public Identifier getTextureLocation(GnomeRenderState state) {
        return TEXTURE;
    }

    @Override
    public void extractRenderState(GnomeEntity entity, GnomeRenderState state, float tickProgress) {
        super.extractRenderState(entity, state, tickProgress);
        state.dancingAnimationState.copyFrom(entity.dancingAnimationState);
    }

}
