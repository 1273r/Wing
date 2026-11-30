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
    private static final float[] PRIMARY_ANGLES = {
            -1.00F, -0.82F, -0.64F, -0.46F, -0.28F,
            -0.10F, 0.08F, 0.26F, 0.44F
    };
    private static final float[] PRIMARY_LENGTHS = {
            11.0F, 13.0F, 15.0F, 17.0F, 18.0F,
            18.0F, 16.0F, 14.0F, 11.0F
    };
    private static final float[] COVERT_ANGLES = {
            -0.82F, -0.67F, -0.52F, -0.37F,
            -0.22F, -0.07F, 0.08F, 0.23F
    };
    private static final float[] COVERT_LENGTHS = {
            7.0F, 8.0F, 9.0F, 10.0F, 10.0F, 9.0F, 8.0F, 7.0F
    };

    private final ModelPart root;
    private final ModelPart leftWing;
    private final ModelPart rightWing;
    private final ModelPart[] leftPrimaries = new ModelPart[PRIMARY_ANGLES.length];
    private final ModelPart[] rightPrimaries = new ModelPart[PRIMARY_ANGLES.length];
    private final ModelPart[] leftCoverts = new ModelPart[COVERT_ANGLES.length];
    private final ModelPart[] rightCoverts = new ModelPart[COVERT_ANGLES.length];

    public WingsModel(ModelPart root) {
        super(root);
        this.root = root;
        this.leftWing = root.getChild("left_wing");
        this.rightWing = root.getChild("right_wing");

        for (int i = 0; i < PRIMARY_ANGLES.length; i++) {
            leftPrimaries[i] = leftWing.getChild("primary_" + i);
            rightPrimaries[i] = rightWing.getChild("primary_" + i);
        }
        for (int i = 0; i < COVERT_ANGLES.length; i++) {
            leftCoverts[i] = leftWing.getChild("covert_" + i);
            rightCoverts[i] = rightWing.getChild("covert_" + i);
        }
    }

    public static LayerDefinition createLayerDefinition() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        createWing(root, "left_wing", -1);
        createWing(root, "right_wing", 1);
        return LayerDefinition.create(mesh, 128, 80);
    }

    private static void createWing(PartDefinition root, String name, int side) {
        PartDefinition wing = root.addOrReplaceChild(
                name,
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(side * 2.45F, -9.0F, 2.45F,
                        0.0F, side < 0 ? Mth.PI : 0.0F, 0.0F)
        );

        // Long, individually hinged primaries make the outer silhouette read as feathers.
        for (int i = 0; i < PRIMARY_ANGLES.length; i++) {
            int u = (i % 4) * 32;
            int v = (i / 4) * 16;
            float length = PRIMARY_LENGTHS[i];
            float angle = PRIMARY_ANGLES[i];

            wing.addOrReplaceChild(
                    "primary_" + i,
                    CubeListBuilder.create().texOffs(u, v)
                            .addBox(0.0F, -2.15F, -0.42F,
                                    length, 4.3F, 0.84F),
                    PartPose.offsetAndRotation(0.1F, 0.0F, 0.0F,
                            0.0F, 0.0F, angle)
            );
        }

        // Shorter overlapping coverts give the wing a rounded shoulder and layered body.
        for (int i = 0; i < COVERT_ANGLES.length; i++) {
            int tileIndex = PRIMARY_ANGLES.length + i;
            int u = (tileIndex % 4) * 32;
            int v = (tileIndex / 4) * 16;
            float length = COVERT_LENGTHS[i];
            float y = -3.2F + i * 0.92F;

            wing.addOrReplaceChild(
                    "covert_" + i,
                    CubeListBuilder.create().texOffs(u, v)
                            .addBox(0.0F, -1.7F, -0.46F,
                                    length, 3.4F, 0.92F),
                    PartPose.offsetAndRotation(1.1F, y, 0.62F,
                            0.0F, 0.0F, COVERT_ANGLES[i])
            );
        }
    }

    @Override
    public void setupAnim(AvatarRenderState state) {
        root.resetPose();

        float time = state.ageInTicks;
        float movement = Mth.clamp(state.walkAnimationSpeed, 0.0F, 1.0F);
        float stride = state.walkAnimationPos;
        float idleWave = Mth.sin(time * 0.075F) * 0.018F;
        float flap = Mth.sin(time * 0.17F + stride * 0.45F)
                * (0.012F + movement * 0.045F);

        if (state.isCrouching) {
            flap += 0.025F;
        }
        if (state.isFallFlying || state.isVisuallySwimming) {
            flap *= 0.35F;
        }

        leftWing.zRot = 0.035F + idleWave + flap;
        rightWing.zRot = 0.035F - idleWave - flap;
        leftWing.xRot = -0.08F + Mth.sin(time * 0.06F) * 0.018F;
        rightWing.xRot = -0.08F - Mth.sin(time * 0.06F) * 0.018F;

        animateFeathers(leftPrimaries, PRIMARY_ANGLES, time, movement, 0.0F);
        animateFeathers(rightPrimaries, PRIMARY_ANGLES, time, movement, 0.7F);
        animateFeathers(leftCoverts, COVERT_ANGLES, time, movement, 1.4F);
        animateFeathers(rightCoverts, COVERT_ANGLES, time, movement, 2.1F);
    }

    private static void animateFeathers(
            ModelPart[] feathers,
            float[] baseAngles,
            float time,
            float movement,
            float phaseOffset
    ) {
        for (int i = 0; i < feathers.length; i++) {
            float phase = time * 0.19F + i * 0.48F + phaseOffset;
            float flutter = Mth.sin(phase) * (0.008F + movement * 0.022F);
            feathers[i].zRot = baseAngles[i] + flutter;
            feathers[i].xRot = Mth.sin(phase + 0.8F) * (0.012F + movement * 0.018F);
        }
    }
}
