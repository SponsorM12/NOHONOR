package zver.nohonor.client.entity.custom.capybara;

import com.google.common.collect.Maps;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import zver.nohonor.NOHONOR;
import zver.nohonor.client.entity.ModModelLayerLocations;
import zver.nohonor.entity.custom.CapybaraEntity;
import zver.nohonor.entity.variant.CapybaraVariant;

import java.util.Map;

public class CapybaraRenderer extends MobRenderer<CapybaraEntity, CapybaraRenderState, CapybaraModel> {
    private static final Map<CapybaraVariant, Identifier> VARIANT_TO_TEXTURE =
            Util.make(Maps.newEnumMap(CapybaraVariant.class), map -> {
                map.put(CapybaraVariant.BROWN, Identifier.fromNamespaceAndPath(NOHONOR.MOD_ID, "textures/entity/capybara/capybara.png"));
                map.put(CapybaraVariant.SNOW, Identifier.fromNamespaceAndPath(NOHONOR.MOD_ID, "textures/entity/capybara/capybara_snow.png"));
            });

    public CapybaraRenderer(EntityRendererProvider.Context context) {
        super(context, new CapybaraModel(context.bakeLayer(ModModelLayerLocations.CAPYBARA)), 0.45f);
    }

    @Override
    public Identifier getTextureLocation(CapybaraRenderState state) {
        //return VARIANT_TO_TEXTURE.get(state.variant); // Identifier.fromNamespaceAndPath(TutorialMod.MOD_ID, "textures/entity/capybara/capybara.png");
        return VARIANT_TO_TEXTURE.getOrDefault(state.variant, VARIANT_TO_TEXTURE.get(CapybaraVariant.BROWN));
    }

    @Override
    public CapybaraRenderState createRenderState() {
        return new CapybaraRenderState();
    }

    @Override
    public void extractRenderState(CapybaraEntity entity, CapybaraRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);

        state.idleAnimationState.copyFrom(entity.idleAnimationState);
        state.variant = entity.getVariant();
    }
}
