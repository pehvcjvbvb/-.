package com.example.mcesp;

import com.mojang.logging.LogUtils;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(EspMod.MOD_ID)
public class EspMod
{
    public static final String MOD_ID = "example_esp";
    public static final Logger LOGGER = LogUtils.getLogger();

    public EspMod()
    {
        EspConfig.load();
        MinecraftForge.EVENT_BUS.register(new EspRenderer());
        MinecraftForge.EVENT_BUS.register(new AimBot());

        FMLJavaModLoadingContext.get().getModEventBus().addListener((RegisterKeyMappingsEvent event) -> {
            event.register(AimBot.AIM_KEY);
        });

        LOGGER.info("Example ESP loaded");
    }
}
