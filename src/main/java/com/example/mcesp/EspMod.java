package com.example.mcesp;

import com.mojang.logging.LogUtils;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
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
        LOGGER.info("Example ESP loaded");
    }
}
