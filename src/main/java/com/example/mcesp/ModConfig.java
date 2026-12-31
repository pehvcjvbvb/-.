package com.example.mcesp;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.player.PlayerEntity;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;

public class ModConfig {
    // Бой
    public static boolean killAuraEnabled = false;
    public static boolean aimBotEnabled = false;
    public static boolean triggerBotEnabled = false;
    public static boolean autoSprintEnabled = false;
    public static boolean autoTotemEnabled = false;

    // Визуал
    public static boolean espEnabled = false;
    public static boolean tracersEnabled = false;
    public static boolean xrayEnabled = false;
    public static boolean chestEspEnabled = false;
    public static boolean fullBrightEnabled = false;
    public static boolean hudEnabled = true;

    // Настройки и движение
    public static boolean noFallEnabled = false;
    public static boolean flightEnabled = false;
    public static boolean speedEnabled = false;
    public static boolean safeWalkEnabled = false;
    public static int targetMode = 0; // 0 = Игроки, 1 = Враждебные, 2 = Мирные, 3 = Все
    public static double aimRange = 5.5;
    public static double espRange = 60.0;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final File CONFIG_FILE = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("geminicheat.json")
            .toFile();

    public static boolean matchesTargetFilter(Entity entity) {
        return switch (targetMode) {
            case 0 -> entity instanceof PlayerEntity;
            case 1 -> entity instanceof HostileEntity;
            case 2 -> entity instanceof PassiveEntity;
            default -> true;
        };
    }

    public static void save() {
        try {
            ConfigData data = new ConfigData();
            data.killAuraEnabled = killAuraEnabled;
            data.aimBotEnabled = aimBotEnabled;
            data.triggerBotEnabled = triggerBotEnabled;
            data.autoSprintEnabled = autoSprintEnabled;
            data.autoTotemEnabled = autoTotemEnabled;

            data.espEnabled = espEnabled;
            data.tracersEnabled = tracersEnabled;
            data.xrayEnabled = xrayEnabled;
            data.chestEspEnabled = chestEspEnabled;
            data.fullBrightEnabled = fullBrightEnabled;
            data.hudEnabled = hudEnabled;

            data.noFallEnabled = noFallEnabled;
            data.flightEnabled = flightEnabled;
            data.speedEnabled = speedEnabled;
            data.safeWalkEnabled = safeWalkEnabled;
            data.targetMode = targetMode;
            data.aimRange = aimRange;
            data.espRange = espRange;

            if (!CONFIG_FILE.getParentFile().exists()) {
                CONFIG_FILE.getParentFile().mkdirs();
            }
            try (FileWriter writer = new FileWriter(CONFIG_FILE)) {
                GSON.toJson(data, writer);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void load() {
        if (!CONFIG_FILE.exists()) {
            save();
            return;
        }
        try (FileReader reader = new FileReader(CONFIG_FILE)) {
            ConfigData data = GSON.fromJson(reader, ConfigData.class);
            if (data != null) {
                killAuraEnabled = data.killAuraEnabled;
                aimBotEnabled = data.aimBotEnabled;
                triggerBotEnabled = data.triggerBotEnabled;
                autoSprintEnabled = data.autoSprintEnabled;
                autoTotemEnabled = data.autoTotemEnabled;

                espEnabled = data.espEnabled;
                tracersEnabled = data.tracersEnabled;
                xrayEnabled = data.xrayEnabled;
                chestEspEnabled = data.chestEspEnabled;
                fullBrightEnabled = data.fullBrightEnabled;
                hudEnabled = data.hudEnabled;

                noFallEnabled = data.noFallEnabled;
                flightEnabled = data.flightEnabled;
                speedEnabled = data.speedEnabled;
                safeWalkEnabled = data.safeWalkEnabled;
                targetMode = data.targetMode;
                aimRange = data.aimRange;
                espRange = data.espRange;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static class ConfigData {
        boolean killAuraEnabled;
        boolean aimBotEnabled;
        boolean triggerBotEnabled;
        boolean autoSprintEnabled;
        boolean autoTotemEnabled;

        boolean espEnabled;
        boolean tracersEnabled;
        boolean xrayEnabled;
        boolean chestEspEnabled;
        boolean fullBrightEnabled;
        boolean hudEnabled = true;

        boolean noFallEnabled;
        boolean flightEnabled;
        boolean speedEnabled;
        boolean safeWalkEnabled;
        int targetMode;
        double aimRange = 5.5;
        double espRange = 60.0;
    }
}
