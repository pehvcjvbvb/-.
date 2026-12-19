package com.example.mcesp;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = "example_esp", bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class KeyBindings {
    public static KeyMapping toggleEsp;
    public static KeyMapping toggleTracers;
    public static KeyMapping toggleXray;
    public static KeyMapping openMenu;

    private KeyBindings() {}

    @SubscribeEvent
    public static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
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
        openMenu = new KeyMapping(
                "key.example_esp.open_menu",
                KeyConflictContext.IN_GAME,
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "key.categories.example_esp"
        );

        event.register(toggleEsp);
        event.register(toggleTracers);
        event.register(toggleXray);
        event.register(openMenu);
    }
}
