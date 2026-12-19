package com.example.mcesp;

import com.mojang.logging.LogUtils;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import org.slf4j.Logger;

@Mod(EspMod.MODID)
public class EspMod {
    public static final String MODID = "example_esp";
    public static final Logger LOGGER = LogUtils.getLogger();

    public EspMod() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        EspConfig.load();

        if (FMLEnvironment.dist == Dist.CLIENT) {
            modEventBus.addListener(this::onClientSetup);
            MinecraftForge.EVENT_BUS.register(new EspRenderer());
        }
    }

    private void onClientSetup(final FMLClientSetupEvent event) {
    }
}
