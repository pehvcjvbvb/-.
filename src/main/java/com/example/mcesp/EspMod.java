package com.example.mcesp;

import com.mojang.logging.LogUtils;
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
        // Конфиг и клавиши
        EspConfig.load();
        KeyBindings.register();

        // Рендер ESP — на главном Forge event bus, только клиент
        MinecraftForge.EVENT_BUS.register(EspRenderer.class);

        // Мод-шина, если понадобятся регистрации
        FMLJavaModLoadingContext.get().getModEventBus().addListener(
                this::onClientSetup
        );

        LOGGER.info("Example ESP loaded");
    }

    private void onClientSetup(net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent event)
    {
        // Здесь можно что-то инициализировать на клиенте
    }
}
