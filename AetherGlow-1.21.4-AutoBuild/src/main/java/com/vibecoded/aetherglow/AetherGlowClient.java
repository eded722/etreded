package com.vibecoded.aetherglow;

import com.vibecoded.aetherglow.config.VisualConfig;
import com.vibecoded.aetherglow.render.HudOverlayRenderer;
import com.vibecoded.aetherglow.render.WorldVisualRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class AetherGlowClient implements ClientModInitializer {
    public static final String MOD_NAME = "AetherGlow";
    private static KeyBinding toggleHudKey;
    private static KeyBinding toggleWorldKey;
    private static KeyBinding cycleThemeKey;

    @Override
    public void onInitializeClient() {
        toggleHudKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.aetherglow.toggle_hud",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.aetherglow.visuals"
        ));

        toggleWorldKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.aetherglow.toggle_world",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_H,
                "category.aetherglow.visuals"
        ));

        cycleThemeKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.aetherglow.cycle_theme",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_J,
                "category.aetherglow.visuals"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;

            while (toggleHudKey.wasPressed()) {
                VisualConfig.hudEnabled = !VisualConfig.hudEnabled;
                client.player.sendMessage(Text.literal("§d[AetherGlow] §f2D HUD: " + (VisualConfig.hudEnabled ? "§aON" : "§cOFF")), true);
            }
            while (toggleWorldKey.wasPressed()) {
                VisualConfig.worldVisualsEnabled = !VisualConfig.worldVisualsEnabled;
                client.player.sendMessage(Text.literal("§d[AetherGlow] §f3D Visuals: " + (VisualConfig.worldVisualsEnabled ? "§aON" : "§cOFF")), true);
            }
            while (cycleThemeKey.wasPressed()) {
                VisualConfig.nextTheme();
                client.player.sendMessage(Text.literal("§d[AetherGlow] §fTheme: §b" + VisualConfig.getThemeName()), true);
            }

            WorldVisualRenderer.onClientTick(client);
            HudOverlayRenderer.onClientTick(client);
        });

        HudRenderCallback.EVENT.register(HudOverlayRenderer::render);
        WorldRenderEvents.AFTER_TRANSLUCENT.register(WorldVisualRenderer::render);
    }
}
