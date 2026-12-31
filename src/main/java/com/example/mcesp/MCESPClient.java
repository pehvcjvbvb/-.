package com.example.mcesp;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public class MCESPClient implements ClientModInitializer {
    public static KeyBinding MENU_KEY;
    public static KeyBinding AIM_KEY;

    private static final List<OreTarget> cachedOres = new ArrayList<>();
    private static final List<OreTarget> cachedChests = new ArrayList<>();
    private static int xrayScanTimer = 0;
    private static int chestScanTimer = 0;

    private record OreTarget(BlockPos pos, int color) {}

    @Override
    public void onInitializeClient() {
        ModConfig.load();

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
            if (MENU_KEY != null) {
                while (MENU_KEY.wasPressed()) {
                    if (client.currentScreen == null) {
                        client.setScreen(new FclMenuScreen());
                    }
                }
            }

            if (AIM_KEY != null) {
                while (AIM_KEY.wasPressed()) {
                    ModConfig.aimBotEnabled = !ModConfig.aimBotEnabled;
                }
            }

            CombatModules.onTick(client);

            if (ModConfig.xrayEnabled && client.player != null && client.world != null) {
                if (++xrayScanTimer >= 10) {
                    xrayScanTimer = 0;
                    scanNearbyOres(client);
                }
            } else if (!cachedOres.isEmpty()) {
                cachedOres.clear();
            }

            if (ModConfig.chestEspEnabled && client.player != null && client.world != null) {
                if (++chestScanTimer >= 15) {
                    chestScanTimer = 0;
                    scanNearbyChests(client);
                }
            } else if (!cachedChests.isEmpty()) {
                cachedChests.clear();
            }
        });

        HudRenderCallback.EVENT.register((drawContext, tickCounter) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player == null || client.world == null || client.options.hudHidden) return;

            if (ModConfig.xrayEnabled && !cachedOres.isEmpty()) {
                renderBlockTargets(drawContext, client, cachedOres, 0.45);
            }

            if (ModConfig.chestEspEnabled && !cachedChests.isEmpty()) {
                renderBlockTargets(drawContext, client, cachedChests, 0.55);
            }

            if (ModConfig.espEnabled || ModConfig.tracersEnabled) {
                render2DEspAndTracers(drawContext, client);
            }

            if (ModConfig.hudEnabled) {
                renderDarkHud(drawContext, client);
            }
        });
    }

    private static void scanNearbyOres(MinecraftClient client) {
        cachedOres.clear();
        BlockPos playerPos = client.player.getBlockPos();
        int radius = 16;

        for (int dx = -radius; dx <= radius; dx++) {
            for (int dy = -radius; dy <= radius; dy++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    BlockPos pos = playerPos.add(dx, dy, dz);
                    Block block = client.world.getBlockState(pos).getBlock();
                    int color = getOreColor(block);
                    if (color != 0) {
                        cachedOres.add(new OreTarget(pos, color));
                        if (cachedOres.size() >= 80) return;
                    }
                }
            }
        }
    }

    private static int getOreColor(Block block) {
        if (block == Blocks.DIAMOND_ORE || block == Blocks.DEEPSLATE_DIAMOND_ORE) return 0xFF00FFFF;
        if (block == Blocks.ANCIENT_DEBRIS) return 0xFFFF4422;
        if (block == Blocks.EMERALD_ORE || block == Blocks.DEEPSLATE_EMERALD_ORE) return 0xFF22FF44;
        if (block == Blocks.GOLD_ORE || block == Blocks.DEEPSLATE_GOLD_ORE || block == Blocks.NETHER_GOLD_ORE) return 0xFFFFDD00;
        if (block == Blocks.IRON_ORE || block == Blocks.DEEPSLATE_IRON_ORE) return 0xFFFFAA77;
        return 0;
    }

    private static void scanNearbyChests(MinecraftClient client) {
        cachedChests.clear();
        BlockPos playerPos = client.player.getBlockPos();
        int radius = 28;
        int radiusY = 16;

        for (int dx = -radius; dx <= radius; dx++) {
            for (int dy = -radiusY; dy <= radiusY; dy++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    BlockPos pos = playerPos.add(dx, dy, dz);
                    Block block = client.world.getBlockState(pos).getBlock();
                    int color = getChestColor(block);
                    if (color != 0) {
                        cachedChests.add(new OreTarget(pos, color));
                        if (cachedChests.size() >= 80) return;
                    }
                }
            }
        }
    }

    private static int getChestColor(Block block) {
        if (block == Blocks.CHEST || block == Blocks.BARREL) return 0xFFFFAA00;
        if (block == Blocks.TRAPPED_CHEST) return 0xFFFF3333;
        if (block == Blocks.ENDER_CHEST) return 0xFFB432FF;
        if (block instanceof ShulkerBoxBlock) return 0xFFFF55CC;
        return 0;
    }

    private static void renderDarkHud(DrawContext context, MinecraftClient client) {
        List<String> active = new ArrayList<>();
        if (ModConfig.espEnabled) active.add("ESP");
        if (ModConfig.tracersEnabled) active.add("Tracers");
        if (ModConfig.xrayEnabled) active.add("X-Ray");
        if (ModConfig.chestEspEnabled) active.add("ChestESP");
        if (ModConfig.killAuraEnabled) active.add("KillAura");
        if (ModConfig.aimBotEnabled) active.add("AimBot");
        if (ModConfig.triggerBotEnabled) active.add("TriggerBot");
        if (ModConfig.autoSprintEnabled) active.add("AutoSprint");
        if (ModConfig.autoTotemEnabled) active.add("AutoTotem");
        if (ModConfig.fullBrightEnabled) active.add("FullBright");
        if (ModConfig.noFallEnabled) active.add("NoFall");
        if (ModConfig.flightEnabled) active.add("Flight");
        if (ModConfig.speedEnabled) active.add("Speed");
        if (ModConfig.safeWalkEnabled) active.add("SafeWalk");

        int fps = client.getCurrentFps();
        int boxWidth = 132;
        int boxHeight = 18 + active.size() * 11;

        context.fill(6, 6, 6 + boxWidth, 6 + boxHeight, 0xD50B0E17);
        context.fill(6, 6, 8, 6 + boxHeight, 0xFF9D4EDD);

        Text title = Text.literal("Gemini").formatted(Formatting.LIGHT_PURPLE, Formatting.BOLD)
                .append(Text.literal("Cheat").formatted(Formatting.AQUA, Formatting.BOLD))
                .append(Text.literal(" | ").formatted(Formatting.GRAY))
                .append(Text.literal(fps + " FPS").formatted(Formatting.WHITE, Formatting.BOLD));

        context.drawTextWithShadow(client.textRenderer, title, 12, 10, 0xFFFFFFFF);

        int y = 23;
        for (String name : active) {
            Text item = Text.literal("• ").formatted(Formatting.AQUA)
                    .append(Text.literal(name).formatted(Formatting.WHITE));
            context.drawTextWithShadow(client.textRenderer, item, 12, y, 0xFFFFFFFF);
            y += 11;
        }
    }
    private static void renderBlockTargets(DrawContext context, MinecraftClient client, List<OreTarget> targets, double scale) {
        int width = client.getWindow().getScaledWidth();
        int height = client.getWindow().getScaledHeight();

        Vec3d camPos = client.player.getEyePos();
        float yaw = client.player.getYaw();
        float pitch = client.player.getPitch();
        double fov = client.options.getFov().getValue();

        double yawRad = Math.toRadians(yaw);
        double pitchRad = Math.toRadians(pitch);

        Vec3d forward = new Vec3d(
                -Math.sin(yawRad) * Math.cos(pitchRad),
                -Math.sin(pitchRad),
                Math.cos(yawRad) * Math.cos(pitchRad)
        ).normalize();
        Vec3d right = forward.crossProduct(new Vec3d(0, 1, 0)).normalize();
        Vec3d up = right.crossProduct(forward).normalize();

        double tanHalfFov = Math.tan(Math.toRadians(fov / 2.0));
        double aspect = (double) width / (double) height;

        for (OreTarget target : targets) {
            double relX = (target.pos().getX() + 0.5) - camPos.x;
            double relY = (target.pos().getY() + 0.5) - camPos.y;
            double relZ = (target.pos().getZ() + 0.5) - camPos.z;

            double z = relX * forward.x + relY * forward.y + relZ * forward.z;
            if (z <= 0.2) continue;

            double x = relX * right.x + relY * right.y + relZ * right.z;
            double y = relX * up.x + relY * up.y + relZ * up.z;

            double ndcX = x / (z * tanHalfFov * aspect);
            double ndcY = y / (z * tanHalfFov);

            int screenX = (int) ((ndcX + 1.0) * 0.5 * width);
            int screenY = (int) ((1.0 - ndcY) * 0.5 * height);

            if (screenX < 0 || screenX > width || screenY < 0 || screenY > height) continue;

            int halfSize = MathHelper.clamp((int) ((scale / z) * (height / (2.0 * tanHalfFov))), 3, 24);
            int left = screenX - halfSize;
            int top = screenY - halfSize;
            int rightX = screenX + halfSize;
            int bottom = screenY + halfSize;

            context.fill(left, top, rightX, top + 1, target.color());
            context.fill(left, bottom - 1, rightX, bottom, target.color());
            context.fill(left, top, left + 1, bottom, target.color());
            context.fill(rightX - 1, top, rightX, bottom, target.color());
        }
    }

    private static void render2DEspAndTracers(DrawContext context, MinecraftClient client) {
        int width = client.getWindow().getScaledWidth();
        int height = client.getWindow().getScaledHeight();
        int centerX = width / 2;
        int centerY = height / 2;

        Vec3d camPos = client.player.getEyePos();
        float yaw = client.player.getYaw();
        float pitch = client.player.getPitch();
        double fov = client.options.getFov().getValue();

        double yawRad = Math.toRadians(yaw);
        double pitchRad = Math.toRadians(pitch);

        Vec3d forward = new Vec3d(
                -Math.sin(yawRad) * Math.cos(pitchRad),
                -Math.sin(pitchRad),
                Math.cos(yawRad) * Math.cos(pitchRad)
        ).normalize();
        Vec3d right = forward.crossProduct(new Vec3d(0, 1, 0)).normalize();
        Vec3d up = right.crossProduct(forward).normalize();

        double tanHalfFov = Math.tan(Math.toRadians(fov / 2.0));
        double aspect = (double) width / (double) height;
        double maxDistSq = ModConfig.espRange * ModConfig.espRange;

        int tracersDrawn = 0;

        for (Entity entity : client.world.getEntities()) {
            if (entity == client.player || !(entity instanceof LivingEntity living) || !living.isAlive()) {
                continue;
            }
            if (!ModConfig.matchesTargetFilter(entity)) {
                continue;
            }

            double distSq = client.player.squaredDistanceTo(entity);
            if (distSq > maxDistSq) continue;

            double relX = entity.getX() - camPos.x;
            double relY = (entity.getY() + entity.getHeight() * 0.5) - camPos.y;
            double relZ = entity.getZ() - camPos.z;

            double z = relX * forward.x + relY * forward.y + relZ * forward.z;
            double x = relX * right.x + relY * right.y + relZ * right.z;
            double y = relX * up.x + relY * up.y + relZ * up.z;

            int color = (entity instanceof PlayerEntity) ? 0xFFFF2222 :
                        (entity instanceof HostileEntity) ? 0xFFFF8800 : 0xFF22FF44;

            if (ModConfig.tracersEnabled && tracersDrawn < 12) {
                double zSafe = (z <= 0.1) ? 0.1 : z;
                double ndcX = x / (zSafe * tanHalfFov * aspect);
                double ndcY = y / (zSafe * tanHalfFov);
                if (z <= 0.1) {
                    ndcY = -Math.abs(ndcY) - 1.0;
                }

                int tracerX = MathHelper.clamp((int) ((ndcX + 1.0) * 0.5 * width), 4, width - 4);
                int tracerY = MathHelper.clamp((int) ((1.0 - ndcY) * 0.5 * height), 4, height - 4);
                drawLineFast(context, centerX, centerY, tracerX, tracerY, color);
                tracersDrawn++;
            }

            if (!ModConfig.espEnabled || z <= 0.1) continue;

            double ndcX = x / (z * tanHalfFov * aspect);
            double ndcY = y / (z * tanHalfFov);

            int screenX = (int) ((ndcX + 1.0) * 0.5 * width);
            int screenY = (int) ((1.0 - ndcY) * 0.5 * height);

            if (screenX < -50 || screenX > width + 50 || screenY < -50 || screenY > height + 50) {
                continue;
            }

            int boxH = MathHelper.clamp((int) ((entity.getHeight() / z) * (height / (2.0 * tanHalfFov))), 12, height);
            int boxW = Math.max(8, boxH / 2);

            int left = screenX - boxW / 2;
            int top = screenY - boxH / 2;
            int rightX = screenX + boxW / 2;
            int bottom = screenY + boxH / 2;

            context.fill(left, top, rightX, top + 1, color);
            context.fill(left, bottom - 1, rightX, bottom, color);
            context.fill(left, top, left + 1, bottom, color);
            context.fill(rightX - 1, top, rightX, bottom, color);

            float maxHp = Math.max(1.0f, living.getMaxHealth());
            float currentHp = MathHelper.clamp(living.getHealth(), 0.0f, maxHp);
            float hpPercent = currentHp / maxHp;

            int barLeft = left - 4;
            int barRight = left - 2;
            int filledHeight = (int) (bottom - top) * (int) (hpPercent * 100) / 100;
            int barTop = bottom - filledHeight;

            int hpColor = (hpPercent > 0.6f) ? 0xFF22FF44 : (hpPercent > 0.3f ? 0xFFFFDD22 : 0xFFFF2222);

            context.fill(barLeft - 1, top - 1, barRight + 1, bottom + 1, 0xAA000000);
            context.fill(barLeft, barTop, barRight, bottom, hpColor);

            int dist = (int) Math.sqrt(distSq);
            String label = entity.getName().getString() + " [" + dist + "m] " + (int) Math.ceil(currentHp + living.getAbsorptionAmount()) + "❤";
            context.drawTextWithShadow(client.textRenderer, Text.literal(label), left, top - 10, 0xFFFFFFFF);
        }
    }

    private static void drawLineFast(DrawContext context, int x0, int y0, int x1, int y1, int color) {
        int dx = x1 - x0;
        int dy = y1 - y0;
        int segments = 24;
        for (int i = 0; i <= segments; i++) {
            int px = x0 + (dx * i) / segments;
            int py = y0 + (dy * i) / segments;
            context.fill(px, py, px + 2, py + 2, color);
        }
    }
}
