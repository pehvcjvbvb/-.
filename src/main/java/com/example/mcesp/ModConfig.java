package com.example.mcesp;

import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.player.PlayerEntity;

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

    public static boolean matchesTargetFilter(Entity entity) {
        return switch (targetMode) {
            case 0 -> entity instanceof PlayerEntity;
            case 1 -> entity instanceof HostileEntity;
            case 2 -> entity instanceof PassiveEntity;
            default -> true;
        };
    }
}
