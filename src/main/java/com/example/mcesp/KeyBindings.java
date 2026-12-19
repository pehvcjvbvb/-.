package com.example.mcesp;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.client.settings.KeyConflictContext;
import org.lwjgl.glfw.GLFW;

public final class KeyBindings
{
    public static KeyMapping toggleEsp;
    public static KeyMapping toggleTracers;
    public static KeyMapping toggleXray;

    private KeyBindings() {}

    public static void register()
    {
        toggleEsp = new KeyMapping(
                "key.example_esp.toggle_esp",
                KeyConflictContext.IN_GAME,
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_R,
                "key.categories.example_esp"
        );
        toggleTracers = new KeyMapping(
                "key.example_esp.toggle_tracers",
                KeyConflictContext.IN_GAME,
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_T,
                "key.categories.example_esp"
        );
        toggleXray = new KeyMapping(
                "key.example_esp.toggle_xray",
                KeyConflictContext.IN_GAME,
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_X,
                "key.categories.example_esp"
        );

        net.minecraftforge.client.ClientRegistry.registerKeyBinding(toggleEsp);
        net.minecraftforge.client.ClientRegistry.registerKeyBinding(toggleTracers);
        net.minecraftforge.client.ClientRegistry.registerKeyBinding(toggleXray);
    }
}
