package zver.nohonor.client.entity.custom.capybara;

import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.util.Mth;

public class CapybaraModel extends EntityModel<CapybaraRenderState> {
    private final ModelPart Body;
    private final ModelPart Head;
    private final ModelPart EarL;
    private final ModelPart EarR;
    private final ModelPart LegBR;
    private final ModelPart LegBL;
    private final ModelPart LegFL;
    private final ModelPart LegFR;
    private final ModelPart Fur;

    private final KeyframeAnimation walkingAnimation;
    private final KeyframeAnimation idlingAnimation;

    public CapybaraModel(ModelPart root) {
        super(root);

        this.Body = root.getChild("Body");
        this.Head = this.Body.getChild("Head");
        this.EarL = this.Head.getChild("EarL");
        this.EarR = this.Head.getChild("EarR");
        this.LegBR = this.Body.getChild("LegBR");
        this.LegBL = this.Body.getChild("LegBL");
        this.LegFL = this.Body.getChild("LegFL");
        this.LegFR = this.Body.getChild("LegFR");
        this.Fur = this.Body.getChild("Fur");

        this.walkingAnimation = CapybaraAnimations.WALK.bake(root);
        this.idlingAnimation = CapybaraAnimations.IDLE.bake(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition Body = partdefinition.addOrReplaceChild("Body", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -5.0F, -9.0F, 10.0F, 10.0F, 18.0F, new CubeDeformation(0.0F)), PartPose.offset(1.0F, 11.9F, -1.5F));

        PartDefinition Head = Body.addOrReplaceChild("Head", CubeListBuilder.create().texOffs(0, 28).addBox(-3.0F, -3.0F, -9.5F, 6.0F, 6.0F, 10.0F, new CubeDeformation(0.0F)), PartPose.offset(-1.0F, -2.9F, -8.0F));

        PartDefinition EarL = Head.addOrReplaceChild("EarL", CubeListBuilder.create(), PartPose.offset(2.7F, -2.9F, -2.5F));

        PartDefinition EarL_r1 = EarL.addOrReplaceChild("EarL_r1", CubeListBuilder.create().texOffs(0, 2).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(0.5F, -0.7F, 0.0F, 0.0369F, -0.2062F, -0.1784F));

        PartDefinition EarR = Head.addOrReplaceChild("EarR", CubeListBuilder.create(), PartPose.offset(-2.7F, -2.9F, -2.5F));

        PartDefinition EarR_r1 = EarR.addOrReplaceChild("EarR_r1", CubeListBuilder.create().texOffs(0, 0).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(-0.5F, -0.7F, 0.0F, 0.0369F, 0.2062F, 0.1784F));

        PartDefinition LegBR = Body.addOrReplaceChild("LegBR", CubeListBuilder.create().texOffs(32, 28).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 8.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(-3.8F, 5.1F, 5.9F));

        PartDefinition LegBL = Body.addOrReplaceChild("LegBL", CubeListBuilder.create().texOffs(0, 0).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 8.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(1.8F, 5.1F, 5.9F));

        PartDefinition LegFL = Body.addOrReplaceChild("LegFL", CubeListBuilder.create().texOffs(28, 40).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 8.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(1.8F, 5.1F, -4.7F));

        PartDefinition LegFR = Body.addOrReplaceChild("LegFR", CubeListBuilder.create().texOffs(38, 0).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 8.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(-3.8F, 5.1F, -4.7F));

        PartDefinition Fur = Body.addOrReplaceChild("Fur", CubeListBuilder.create().texOffs(-4, 56).addBox(-4.4571F, -6.6536F, -6.0571F, 8.0F, 0.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(-0.7429F, 1.5536F, -3.0429F));

        PartDefinition cube_r1 = Fur.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(24, 40).mirror().addBox(-2.0F, -4.0F, -8.0F, 0.0F, 6.0F, 16.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(-3.4571F, 6.7464F, 2.5429F, 0.0F, 0.0F, 0.0524F));

        PartDefinition cube_r2 = Fur.addOrReplaceChild("cube_r2", CubeListBuilder.create().texOffs(24, 40).mirror().addBox(-2.0F, -4.0F, -8.0F, 0.0F, 6.0F, 16.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(-4.0571F, 5.9464F, 2.1429F, 0.0F, 0.0F, 0.3316F));

        PartDefinition cube_r3 = Fur.addOrReplaceChild("cube_r3", CubeListBuilder.create().texOffs(24, 40).mirror().addBox(-2.0F, -4.0F, -8.0F, 0.0F, 6.0F, 16.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(-4.0571F, 5.1464F, 3.7429F, 0.0F, 0.0F, 0.2269F));

        PartDefinition cube_r4 = Fur.addOrReplaceChild("cube_r4", CubeListBuilder.create().texOffs(24, 40).addBox(2.0F, -4.0F, -8.0F, 0.0F, 6.0F, 16.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(3.5429F, 5.9464F, 2.5429F, 0.0F, 0.0F, -0.3316F));

        PartDefinition cube_r5 = Fur.addOrReplaceChild("cube_r5", CubeListBuilder.create().texOffs(24, 40).mirror().addBox(-2.0F, -4.0F, -8.0F, 0.0F, 6.0F, 16.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(-3.4571F, 7.5464F, 2.5429F, 0.0F, 0.0F, 0.1571F));

        PartDefinition cube_r6 = Fur.addOrReplaceChild("cube_r6", CubeListBuilder.create().texOffs(24, 40).addBox(2.0F, -4.0F, -8.0F, 0.0F, 6.0F, 16.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(3.5429F, 5.1464F, 3.5429F, 0.0F, 0.0F, -0.2269F));

        PartDefinition cube_r7 = Fur.addOrReplaceChild("cube_r7", CubeListBuilder.create().texOffs(24, 40).addBox(2.0F, -4.0F, -8.0F, 0.0F, 6.0F, 16.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(2.9429F, 6.7464F, 2.5429F, 0.0F, 0.0F, -0.0524F));

        PartDefinition cube_r8 = Fur.addOrReplaceChild("cube_r8", CubeListBuilder.create().texOffs(-4, 56).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 0.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.4571F, -6.6536F, -3.0571F, 0.0873F, 0.0F, 0.0F));

        PartDefinition cube_r9 = Fur.addOrReplaceChild("cube_r9", CubeListBuilder.create().texOffs(-4, 56).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 0.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(1.1429F, -6.6536F, -3.0571F, 0.2618F, 0.0F, 0.0F));

        PartDefinition cube_r10 = Fur.addOrReplaceChild("cube_r10", CubeListBuilder.create().texOffs(-4, 56).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 0.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.3429F, -6.6536F, -4.4571F, 0.2356F, 0.0F, 0.0F));

        PartDefinition cube_r11 = Fur.addOrReplaceChild("cube_r11", CubeListBuilder.create().texOffs(-4, 56).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 0.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(1.1429F, -6.6536F, -4.0571F, 0.1745F, 0.0F, 0.0F));

        PartDefinition cube_r12 = Fur.addOrReplaceChild("cube_r12", CubeListBuilder.create().texOffs(-4, 56).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 0.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.3429F, -6.6536F, -3.4571F, 0.4102F, 0.0F, 0.0F));

        PartDefinition cube_r13 = Fur.addOrReplaceChild("cube_r13", CubeListBuilder.create().texOffs(24, 40).addBox(2.0F, -4.0F, -8.0F, 0.0F, 6.0F, 16.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(2.9429F, 7.5464F, 2.5429F, 0.0F, 0.0F, -0.1571F));

        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    @Override
    public void setupAnim(CapybaraRenderState state) {
        this.root().getAllParts().forEach(ModelPart::resetPose);
        this.applyHeadRotation(state.yRot, state.xRot);

        this.walkingAnimation.applyWalk(state.walkAnimationPos, state.walkAnimationSpeed, 6f, 3.5f);
        this.idlingAnimation.apply(state.idleAnimationState, state.ageInTicks, 1f);
    }

    private void applyHeadRotation(float headYaw, float headPitch) {
        headYaw = Mth.clamp(headYaw, -30f, 30f);
        headPitch = Mth.clamp(headPitch, -25f, 45);

        this.Head.yRot = headYaw * ((float)Math.PI / 180f);
        this.Head.xRot = headPitch * ((float)Math.PI / 180f);
    }
}