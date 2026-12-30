package com.example.mcesp;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class CombatModules {

    private static int flyKickTimer = 0;
    private static boolean autoSneaking = false;

    public static void onTick(MinecraftClient client) {
        if (client.player == null || client.world == null || client.interactionManager == null) return;

        // SafeWalk / AntiParkour (Авто-присед на краю блока, чтобы не упасть)
        if (ModConfig.safeWalkEnabled && !ModConfig.flightEnabled) {
            if (client.player.isOnGround() && isAtBlockEdge(client)) {
                client.options.sneakKey.setPressed(true);
                autoSneaking = true;
            } else if (autoSneaking) {
                client.options.sneakKey.setPressed(false);
                autoSneaking = false;
            }
        } else if (autoSneaking) {
            client.options.sneakKey.setPressed(false);
            autoSneaking = false;
        }

        // Flight (Полёт в выживании + анти-кик каждые 40 тиков)
        if (ModConfig.flightEnabled) {
            client.player.getAbilities().allowFlying = true;
            client.player.getAbilities().flying = true;
            client.player.getAbilities().setFlySpeed(0.08f);

            if (++flyKickTimer >= 40) {
                flyKickTimer = 0;
                Vec3d vel = client.player.getVelocity();
                client.player.setVelocity(vel.x, -0.04, vel.z);
            }
        } else if (!client.player.isCreative() && !client.player.isSpectator()) {
            if (client.player.getAbilities().allowFlying || client.player.getAbilities().flying) {
                client.player.getAbilities().allowFlying = false;
                client.player.getAbilities().flying = false;
                client.player.getAbilities().setFlySpeed(0.05f);
            }
        }

        // Speed (Ускорение бега по земле и в воздухе)
        if (ModConfig.speedEnabled && !ModConfig.flightEnabled) {
            if (client.player.forwardSpeed != 0 || client.player.sidewaysSpeed != 0) {
                float yawRad = (float) Math.toRadians(client.player.getYaw());
                double speed = 0.36;
                double forward = client.player.forwardSpeed;
                double strafe = client.player.sidewaysSpeed;

                double motionX = (-Math.sin(yawRad) * forward + Math.cos(yawRad) * strafe) * speed;
                double motionZ = (Math.cos(yawRad) * forward + Math.sin(yawRad) * strafe) * speed;
                Vec3d currentVel = client.player.getVelocity();
                client.player.setVelocity(motionX, currentVel.y, motionZ);
            }
        }

        // NoFall (Отключение урона от падения)
        if (ModConfig.noFallEnabled && client.player.fallDistance > 2.5f && !client.player.isGliding()) {
            if (client.getNetworkHandler() != null) {
                client.getNetworkHandler().sendPacket(
                        new PlayerMoveC2SPacket.OnGroundOnly(true, client.player.horizontalCollision)
                );
                client.player.fallDistance = 0.0f;
            }
        }

        // AutoTotem
        if (ModConfig.autoTotemEnabled) {
            handleAutoTotem(client);
        }

        // AutoSprint
        if (ModConfig.autoSprintEnabled && client.player.forwardSpeed > 0 && !client.player.isSneaking() && !client.player.horizontalCollision) {
            client.player.setSprinting(true);
        }

        // FullBright
        if (ModConfig.fullBrightEnabled) {
            client.player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 400, 0, false, false));
        } else if (client.player.hasStatusEffect(StatusEffects.NIGHT_VISION)) {
            StatusEffectInstance effect = client.player.getStatusEffect(StatusEffects.NIGHT_VISION);
            if (effect != null && effect.getDuration() <= 400 && !effect.shouldShowParticles()) {
                client.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
            }
        }

        // KillAura
        if (ModConfig.killAuraEnabled) {
            Entity target = findTarget(client);
            if (target != null) {
                aimAt(client.player, target);
                if (client.player.getAttackCooldownProgress(0.5f) >= 1.0f) {
                    client.interactionManager.attackEntity(client.player, target);
                    client.player.swingHand(Hand.MAIN_HAND);
                }
            }
        }

        // AimBot
        if (ModConfig.aimBotEnabled && !ModConfig.killAuraEnabled) {
            Entity target = findTarget(client);
            if (target != null) {
                aimAt(client.player, target);
            }
        }

        // TriggerBot
        if (ModConfig.triggerBotEnabled && !ModConfig.killAuraEnabled && client.crosshairTarget instanceof EntityHitResult hit) {
            Entity target = hit.getEntity();
            if (isValidTarget(client.player, target) && client.player.getAttackCooldownProgress(0.5f) >= 1.0f) {
                client.interactionManager.attackEntity(client.player, target);
                client.player.swingHand(Hand.MAIN_HAND);
            }
        }
    }

    private static boolean isAtBlockEdge(MinecraftClient client) {
        Box box = client.player.getBoundingBox();
        Vec3d vel = client.player.getVelocity();
        Box checkBox = box.offset(vel.x * 1.5, -0.5, vel.z * 1.5).contract(0.18, 0.0, 0.18);
        return client.world.isSpaceEmpty(client.player, checkBox);
    }

    private static void handleAutoTotem(MinecraftClient client) {
        if (client.currentScreen != null && !(client.currentScreen instanceof InventoryScreen)) {
            return;
        }

        if (client.player.getOffHandStack().getItem() == Items.TOTEM_OF_UNDYING) {
            return;
        }

        int totemSlot = -1;
        for (int i = 9; i < 45; i++) {
            ItemStack stack = client.player.playerScreenHandler.getSlot(i).getStack();
            if (stack.getItem() == Items.TOTEM_OF_UNDYING) {
                totemSlot = i;
                break;
            }
        }

        if (totemSlot != -1) {
            int syncId = client.player.playerScreenHandler.syncId;
            client.interactionManager.clickSlot(syncId, totemSlot, 0, SlotActionType.PICKUP, client.player);
            client.interactionManager.clickSlot(syncId, 45, 0, SlotActionType.PICKUP, client.player);

            if (!client.player.playerScreenHandler.getCursorStack().isEmpty()) {
                client.interactionManager.clickSlot(syncId, totemSlot, 0, SlotActionType.PICKUP, client.player);
            }
        }
    }

    private static Entity findTarget(MinecraftClient client) {
        Entity closest = null;
        double closestDist = ModConfig.aimRange;

        for (Entity entity : client.world.getEntities()) {
            if (!isValidTarget(client.player, entity)) continue;

            double dist = client.player.distanceTo(entity);
            if (dist < closestDist) {
                closestDist = dist;
                closest = entity;
            }
        }
        return closest;
    }

    private static boolean isValidTarget(PlayerEntity player, Entity entity) {
        if (entity == player || !(entity instanceof LivingEntity living) || !living.isAlive()) {
            return false;
        }
        return ModConfig.matchesTargetFilter(entity);
    }

    private static void aimAt(PlayerEntity player, Entity target) {
        Vec3d targetPos = target.getEyePos();
        Vec3d playerPos = player.getEyePos();

        double diffX = targetPos.x - playerPos.x;
        double diffY = targetPos.y - playerPos.y;
        double diffZ = targetPos.z - playerPos.z;
        double diffXZ = Math.sqrt(diffX * diffX + diffZ * diffZ);

        float yaw = (float) Math.toDegrees(Math.atan2(diffZ, diffX)) - 90.0F;
        float pitch = (float) -Math.toDegrees(Math.atan2(diffY, diffXZ));

        player.setYaw(MathHelper.wrapDegrees(yaw));
        player.setPitch(MathHelper.clamp(pitch, -90.0F, 90.0F));
    }
}
