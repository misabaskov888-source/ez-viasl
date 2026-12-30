package com.ezvisual.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.util.KeyBindingCategory;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class EZVisualClient implements ClientModInitializer {

    private static KeyBinding hudKey;
    private static KeyBinding safeKey;

    private static boolean hudEnabled = true;
    private static boolean safeMode = false;

    @Override
    public void onInitializeClient() {

        KeyBindingCategory category =
                KeyBindingCategory.create(
                        net.minecraft.util.Identifier.of("ezvisual", "main")
                );

        hudKey = KeyBindingHelper.registerKeyBinding(
                new KeyBinding(
                        "key.ezvisual.hud",
                        InputUtil.Type.KEYSYM,
                        GLFW.GLFW_KEY_H,
                        category
                )
        );

        safeKey = KeyBindingHelper.registerKeyBinding(
                new KeyBinding(
                        "key.ezvisual.safe",
                        InputUtil.Type.KEYSYM,
                        GLFW.GLFW_KEY_UNKNOWN,
                        category
                )
        );

        ClientTickEvents.END_CLIENT_TICK.register(client -> {

            while (hudKey.wasPressed()) {
                hudEnabled = !hudEnabled;
            }

            while (safeKey.wasPressed()) {
                safeMode = !safeMode;

                if (client.player != null) {
                    client.player.sendMessage(
                            Text.literal("Safe Mode: " +
                                    (safeMode ? "ON" : "OFF")),
                            true
                    );
                }
            }
        });

        HudRenderCallback.EVENT.register((context, tickCounter) -> {

            if (!hudEnabled) return;

            MinecraftClient client = MinecraftClient.getInstance();

            if (client.player == null) return;

            String info = "EZ Visual | FPS: "
                    + client.getCurrentFps()
                    + " | Safe Mode: "
                    + (safeMode ? "ON" : "OFF");

            context.drawTextWithShadow(
                    client.textRenderer,
                    info,
                    6,
                    6,
                    0xFFFFFF
            );
        });
    }
}
