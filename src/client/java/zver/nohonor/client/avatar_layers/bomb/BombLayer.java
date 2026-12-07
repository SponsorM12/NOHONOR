package zver.nohonor.client.avatar_layers.bomb;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import zver.nohonor.NOHONOR;
import zver.nohonor.client.avatar_layers.bomb.model.BombModel;

//Бомба над головой игрока с эффектом nohonor:bomb. Рисуется поверх любого скина, пока на игроке висит эффект
//(уровень приходит с сервера: BombData -> BombAvatarRendererMixin -> BombRenderStateAccessor).
//Регистрируется в AvatarCustomLayersMixin
public class BombLayer extends RenderLayer<AvatarRenderState, PlayerModel> {

    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(NOHONOR.MOD_ID, "textures/entity/bomb/bomb.png");

    private final BombModel model;
    private final RenderType renderType = RenderTypes.entityCutout(TEXTURE);

    public BombLayer(RenderLayerParent<AvatarRenderState, PlayerModel> renderer, EntityRendererProvider.Context context) {
        super(renderer);
        this.model = new BombModel(context.bakeLayer(BombModelLayers.BOMB));
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, AvatarRenderState state, float yRot, float xRot) {
        if (((BombRenderStateAccessor) state).nohonor$getBombLevel() <= 0) {
            return; //эффекта нет - ничего не рисуем (бомба видна и на невидимом игроке: она предупреждает остальных)
        }
        submitNodeCollector.submitModel(this.model, state, poseStack,
                this.renderType, lightCoords, OverlayTexture.NO_OVERLAY,
                state.outlineColor, (ModelFeatureRenderer.CrumblingOverlay) null);
    }

}
