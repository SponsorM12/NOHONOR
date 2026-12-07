package zver.nohonor.client.avatar_layers.bomb.model;

import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.AnimationState;
import zver.nohonor.client.avatar_layers.bomb.BombAnimations;

//Модель бомбы (из Blockbench): корпус 8x8x8, колпачок и плоский фитиль. Часть "Body" стоит на 22 пикселя выше начала координат
//модели, то есть бомба висит над головой игрока. Текстура 32x32: textures/entity/bomb/bomb.png
public class BombModel extends EntityModel<AvatarRenderState> {
    private static final String BODY = "Body";
    private final KeyframeAnimation animation;

    public BombModel(ModelPart root) {
        super(root);
        this.animation = BombAnimations.BOMB.bake(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        partdefinition.addOrReplaceChild(BODY, CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4.0F, -4.0F, -5.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.0F))
                        .texOffs(0, 16).addBox(-2.0F, -5.0F, -3.0F, 4.0F, 1.0F, 4.0F, new CubeDeformation(0.0F))
                        .texOffs(16, 16).addBox(-2.0F, -11.0F, -1.0F, 4.0F, 6.0F, 0.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, -22.0F, 0.0F));

        return LayerDefinition.create(meshdefinition, 32, 32);
    }

    @Override
    public void setupAnim(AvatarRenderState state) {
        this.root().getAllParts().forEach(ModelPart::resetPose);
        //Модель одна на всех игроков, а время анимации у каждого своё: берём возраст игрока (state.ageInTicks) и отсчитываем от нуля.
        //Свежее состояние на каждый вызов - чтобы время одного игрока не влияло на другого
        AnimationState clock = new AnimationState();
        clock.start(0);
        this.animation.apply(clock, state.ageInTicks, 1.0F);
    }

}
