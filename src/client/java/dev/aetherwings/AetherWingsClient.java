package dev.aetherwings;

import com.mojang.blaze3d.platform.InputConstants;
import dev.aetherwings.config.WingConfig;
import dev.aetherwings.render.WingsLayer;
import dev.aetherwings.render.WingsModel;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public final class AetherWingsClient implements ClientModInitializer {
    public static final String MOD_ID = "aether_wings";
    public static final ModelLayerLocation WINGS_LAYER = new ModelLayerLocation(
            Identifier.fromNamespaceAndPath(MOD_ID, "wings"),
            "main"
    );

    @Override
    public void onInitializeClient() {
        WingConfig.load();
        ModelLayerRegistry.registerModelLayer(WINGS_LAYER, WingsModel::createLayerDefinition);

        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath(MOD_ID, "controls")
        );
        KeyMapping toggleWings = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.aether_wings.toggle",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_V,
                category
        ));
        KeyMapping cyclePalette = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.aether_wings.palette",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_B,
                category
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleWings.consumeClick()) {
                WingConfig.toggle();
            }
            while (cyclePalette.consumeClick()) {
                WingConfig.cyclePalette();
            }
        });

        LivingEntityRenderLayerRegistrationCallback.EVENT.register(
                (entityType, entityRenderer, registrationHelper, context) -> {
                    if (entityRenderer instanceof AvatarRenderer<?> avatarRenderer) {
                        registrationHelper.register(
                                new WingsLayer(avatarRenderer, context.getModelSet())
                        );
                    }
                }
        );
    }
}
