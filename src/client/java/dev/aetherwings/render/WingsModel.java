package dev.aetherwings.render;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.util.Mth;

public final class WingsModel extends EntityModel<AvatarRenderState> {
    private final ModelPart root;
    private final ModelPart leftWing;
    private final ModelPart rightWing;
    private final ModelPart[] leftFeathers = new ModelPart[7];
    private final ModelPart[] rightFeathers = new ModelPart[7];
    private final ModelPart[] leftTips = new ModelPart[7];
    private final ModelPart[] rightTips = new ModelPart[7];

    public WingsModel(ModelPart root) {
        super(root);
        this.root = root;
        this.leftWing = root.getChild("left_wing");
        this.rightWing = root.getChild("right_wing");
        for (int i = 0; i < 7; i++) {
            leftFeathers[i] = leftWing.getChild("feather_" + i);
            rightFeathers[i] = rightWing.getChild("feather_" + i);
            leftTips[i] = leftFeathers[i].getChild("tip");
            rightTips[i] = rightFeathers[i].getChild("tip");
        }
    }

    public static LayerDefinition createLayerDefinition() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        createWing(root, "left_wing", -1);
        createWing(root, "right_wing", 1);
        return LayerDefinition.create(mesh, 128, 64);
    }

    private static void createWing(PartDefinition root, String name, int side) {
        PartDefinition wing = root.addOrReplaceChild(
                name,
                CubeListBuilder.create(),
                PartPose.offset(side * 3.1F, -9.0F, 2.35F)
        );

        wing.addOrReplaceChild(
                "root_plate",
                CubeListBuilder.create().texOffs(0, 0)
                        .addBox(-1.25F, -1.7F, -0.45F, 2.5F, 3.4F, 1.0F),
                PartPose.ZERO
        );

        for (int i = 0; i < 7; i++) {
            float length = 7.2F + i * 0.62F;
            float y = -1.9F + i * 0.9F;
            int u = (i % 4) * 24;
            PartDefinition feather = wing.addOrReplaceChild(
                    "feather_" + i,
                    CubeListBuilder.create().texOffs(u, 12)
                            .addBox(side < 0 ? -length : 0.0F, -0.72F, -0.35F,
                                    length, 1.44F, 0.7F),
                    PartPose.offset(0.0F, y, 0.0F)
            );
            feather.addOrReplaceChild(
                    "tip",
                    CubeListBuilder.create().texOffs(u, 20)
                            .addBox(side < 0 ? -2.8F : 0.0F, -0.55F, -0.3F,
                                    2.8F, 1.1F, 0.6F),
                    PartPose.offset(side * length, 0.0F, 0.0F)
            );
        }
    }

    @Override
    public void setupAnim(AvatarRenderState state) {
        root.resetPose();
        float time = state.ageInTicks;
        float movement = Mth.clamp(state.walkAnimationSpeed, 0.0F, 1.0F);
        float stride = state.walkAnimationPos;

        float open = 0.27F + movement * 0.11F;
        float flap = Mth.sin(time * 0.16F + stride * 0.55F)
                * (0.025F + movement * 0.14F);
        if (state.isCrouching) {
            open += 0.13F;
        }
        if (state.isFallFlying || state.isVisuallySwimming) {
            open = 0.035F;
            flap *= 0.28F;
        }

        leftWing.zRot = open - flap;
        rightWing.zRot = -open + flap;
        leftWing.xRot = -0.10F + Mth.sin(time * 0.075F) * 0.025F;
        rightWing.xRot = -0.10F - Mth.sin(time * 0.075F) * 0.025F;
        leftWing.yRot = -0.08F;
        rightWing.yRot = 0.08F;

        animateFeathers(leftFeathers, leftTips, time, movement, -1.0F);
        animateFeathers(rightFeathers, rightTips, time, movement, 1.0F);
    }

    private static void animateFeathers(
            ModelPart[] feathers,
            ModelPart[] tips,
            float time,
            float movement,
            float side
    ) {
        for (int i = 0; i < feathers.length; i++) {
            float phase = time * 0.23F + i * 0.72F + side * 0.4F;
            float flutter = Mth.sin(phase) * (0.012F + movement * 0.035F);
            feathers[i].zRot = -side * (0.075F - i * 0.012F) + flutter;
            feathers[i].xRot = Mth.sin(phase * 0.8F) * 0.025F;
            tips[i].zRot = side * -0.035F
                    + Mth.sin(phase + 0.8F) * (0.025F + movement * 0.04F);
            tips[i].xRot = Mth.sin(phase + 1.3F) * 0.035F;
        }
    }
}
