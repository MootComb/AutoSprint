package com.someoneday.autosprint;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.lwjgl.glfw.GLFW;

@Mod(value = AutoSprintClient.MOD_ID, dist = Dist.CLIENT)
public class AutoSprintClient {
    public static final String MOD_ID = "autosprint";

    private static KeyMapping toggleKey;

    public AutoSprintClient(IEventBus modBus) {
        AutoSprintManager.load();

        modBus.addListener(this::registerKeys);
        NeoForge.EVENT_BUS.addListener(this::onClientTick);
    }

    private void registerKeys(RegisterKeyMappingsEvent event) {
        toggleKey = new KeyMapping(
                "key.autosprint.toggle",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_N,
                "category.autosprint"
        );
        event.register(toggleKey);
    }

    private void onClientTick(ClientTickEvent.Post event) {
        if (toggleKey == null) return;

        var client = net.minecraft.client.Minecraft.getInstance();
        while (toggleKey.consumeClick()) {
            boolean enabled = AutoSprintManager.toggle();
            if (client.player != null) {
                client.player.displayClientMessage(
                        Component.translatable(enabled
                                ? "message.autosprint.enabled"
                                : "message.autosprint.disabled"),
                        true
                );
            }
        }
        // Sprint logic runs from MixinLocalPlayerTickMovement.
    }
}
