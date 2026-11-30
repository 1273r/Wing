package dev.aetherwings.render;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.aetherwings.AetherWingsClient;
import dev.aetherwings.config.WingConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.resources.Identifier;

public final class WingsLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(
            AetherWingsClient.MOD_ID,
            "textures/entity/wings.png"
    );

    private final WingsModel wings;

    public WingsLayer(
            RenderLayerParent<AvatarRenderState, PlayerModel> parent,
            EntityModelSet modelSet
    ) {
        super(parent);
        this.wings = new WingsModel(modelSet.bakeLayer(AetherWingsClient.WINGS_LAYER));
    }

    @Override
    public void submit(
            PoseStack poseStack,
            SubmitNodeCollector submitNodeCollector,
            int lightCoords,
            AvatarRenderState state,
            float yRot,
            float xRot
    ) {
        Minecraft client = Minecraft.getInstance();
        if (!WingConfig.enabled
                || client.player == null
                || state.id != client.player.getId()
                || state.isInvisible
                || client.options.getCameraType().isFirstPerson()) {
            return;
        }

        poseStack.pushPose();
        poseStack.translate(0.0F, 0.0F, 0.14F);
        if (state.isCrouching) {
            poseStack.translate(0.0F, 0.07F, 0.035F);
        }

        renderColoredCutoutModel(
                wings,
                TEXTURE,
                poseStack,
                submitNodeCollector,
                lightCoords,
                state,
                WingConfig.tint(),
                0
        );
        poseStack.popPose();
    }
}
