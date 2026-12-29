package com.example.mcesp;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class MCESPClient implements ClientModInitializer {
    public static KeyBinding MENU_KEY;
    public static KeyBinding AIM_KEY;

    @Override
    public void onInitializeClient() {
        MENU_KEY = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.mcesp.menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                KeyBinding.Category.MISC
        ));

        AIM_KEY = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.mcesp.aimbot",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_R,
                KeyBinding.Category.MISC
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (MENU_KEY.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new FclMenuScreen());
                }
            }
            while (AIM_KEY.wasPressed()) {
                ModConfig.aimBotEnabled = !ModConfig.aimBotEnabled;
            }
            CombatModules.onTick(client);
        });

        // Отрисовка 3D-рамок ESP сквозь стены
        WorldRenderEvents.AFTER_ENTITIES.register(EspRenderer::render);

        HudRenderCallback.EVENT.register((drawContext, tickCounter) -> {
            if (!ModConfig.hudEnabled) return;
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player == null || client.options.hudHidden) return;

            int y = 6;
            drawContext.drawTextWithShadow(client.textRenderer, "§6MCESP 1.21.11", 6, y, 0xFFFFFF);
            y += 11;
            if (ModConfig.espEnabled) {
                drawContext.drawTextWithShadow(client.textRenderer, "§a• ESP", 6, y, 0xFFFFFF);
                y += 10;
            }
            if (ModConfig.aimBotEnabled) {
                drawContext.drawTextWithShadow(client.textRenderer, "§a• AimBot", 6, y, 0xFFFFFF);
                y += 10;
            }
            if (ModConfig.triggerBotEnabled) {
                drawContext.drawTextWithShadow(client.textRenderer, "§a• TriggerBot", 6, y, 0xFFFFFF);
            }
        });
    }
}
