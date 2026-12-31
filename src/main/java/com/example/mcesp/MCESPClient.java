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

        HudRenderCallback.EVENT.register((context, tickCounter) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player == null || client.world == null || client.options.hudHidden) {
                return;
            }

            float delta = tickCounter.getTickProgress(true);
            int screenW = context.getScaledWindowWidth();
            int screenH = context.getScaledWindowHeight();

            Vec3d camPos = client.gameRenderer.getCamera().getCameraPos();
            float yaw = client.gameRenderer.getCamera().getYaw();
            float pitch = client.gameRenderer.getCamera().getPitch();
            double fov = client.options.getFov().getValue();

            // 1. РЕНТГЕН (X-Ray)
            if (ModConfig.xrayEnabled && !cachedOres.isEmpty()) {
                for (OreTarget ore : cachedOres) {
                    Vec3d center = Vec3d.ofCenter(ore.pos());
                    double dist = camPos.distanceTo(center);
                    if (dist > 28.0) continue;

                    Vec3d screen = worldToScreen(client, center, camPos, yaw, pitch, fov, screenW, screenH);
                    if (screen != null) {
                        int sx = (int) screen.x;
                        int sy = (int) screen.y;
                        int size = MathHelper.clamp((int) (130.0 / Math.max(1.5, dist)), 4, 20);
                        drawOutlineBox(context, sx - size, sy - size, sx + size, sy + size, ore.color());
                    }
                }
            }

            // 2. CHEST ESP
            if (ModConfig.chestEspEnabled && !cachedChests.isEmpty()) {
                for (OreTarget chest : cachedChests) {
                    Vec3d center = Vec3d.ofCenter(chest.pos());
                    double dist = camPos.distanceTo(center);
                    if (dist > 36.0) continue;

                    Vec3d screen = worldToScreen(client, center, camPos, yaw, pitch, fov, screenW, screenH);
                    if (screen != null) {
                        int sx = (int) screen.x;
                        int sy = (int) screen.y;
                        int size = MathHelper.clamp((int) (140.0 / Math.max(1.5, dist)), 5, 22);
                        drawOutlineBox(context, sx - size, sy - size, sx + size, sy + size, chest.color());
                    }
                }
            }

            // 3. 2D ESP И ТРАССЕРЫ
            if (ModConfig.espEnabled || ModConfig.tracersEnabled) {
                for (Entity entity : client.world.getEntities()) {
                    if (entity == client.player || !entity.isAlive() || !(entity instanceof LivingEntity living)) continue;
                    if (!ModConfig.matchesTargetFilter(entity)) continue;

                    double dist = client.player.distanceTo(entity);
                    if (dist > ModConfig.espRange) continue;

                    Vec3d lerpedPos = entity.getLerpedPos(delta);
                    Vec3d footPos = lerpedPos;
                    Vec3d headPos = lerpedPos.add(0, entity.getHeight() + 0.15, 0);
                    Vec3d midPos = lerpedPos.add(0, entity.getHeight() * 0.5, 0);

                    int color = (entity instanceof PlayerEntity) ? 0xFFFF3355 :
                                (entity instanceof HostileEntity) ? 0xFFFF8800 : 0xFF33FF77;

                    if (ModConfig.tracersEnabled) {
                        Vec3d targetScreen = worldToScreen(client, midPos, camPos, yaw, pitch, fov, screenW, screenH);
                        if (targetScreen != null) {
                            drawLine(context, screenW / 2, screenH - 12, (int) targetScreen.x, (int) targetScreen.y, color);
                        }
                    }

                    if (ModConfig.espEnabled) {
                        Vec3d topS = worldToScreen(client, headPos, camPos, yaw, pitch, fov, screenW, screenH);
                        Vec3d botS = worldToScreen(client, footPos, camPos, yaw, pitch, fov, screenW, screenH);

                        if (topS != null && botS != null && botS.y > topS.y) {
                            int h = (int) (botS.y - topS.y);
                            int w = Math.max(8, (int) (h * 0.55));
                            int cx = (int) ((topS.x + botS.x) * 0.5);
                            int x1 = cx - w / 2;
                            int y1 = (int) topS.y;
                            int x2 = cx + w / 2;
                            int y2 = (int) botS.y;

                            drawOutlineBox(context, x1, y1, x2, y2, color);

                            float hpRatio = MathHelper.clamp(living.getHealth() / Math.max(1f, living.getMaxHealth()), 0f, 1f);
                            int barH = (int) (h * hpRatio);
                            int hpColor = hpRatio > 0.5f ? 0xFF33FF55 : (hpRatio > 0.25f ? 0xFFFFCC00 : 0xFFFF3333);
                            context.fill(x1 - 4, y1, x1 - 2, y2, 0x90000000);
                            context.fill(x1 - 4, y2 - barH, x1 - 2, y2, hpColor);

                            if (dist < 40.0) {
                                String label = entity.getName().getString() + " §7[" + (int) dist + "m]";
                                int textW = client.textRenderer.getWidth(label);
                                context.drawTextWithShadow(client.textRenderer, Text.literal(label), cx - textW / 2, y1 - 10, 0xFFFFFFFF);
                            }
                        }
                    }
                }
            }

            // 4. DARK HUD СО СЧЕТЧИКОМ FPS
            if (ModConfig.hudEnabled) {
                int fps = client.getCurrentFps();
                Text title = Text.literal("Gemini")
                        .formatted(Formatting.LIGHT_PURPLE, Formatting.BOLD)
                        .append(Text.literal("Cheat").formatted(Formatting.AQUA, Formatting.BOLD))
                        .append(Text.literal(" | FPS: " + fps).formatted(Formatting.GRAY));

                int w = client.textRenderer.getWidth(title);
                context.fill(4, 4, w + 12, 18, 0xC80D1018);
                context.fill(4, 17, w + 12, 18, 0xFF6E56CF);
                context.drawTextWithShadow(client.textRenderer, title, 8, 7, 0xFFFFFF);
            }
        });
    }
    private static void scanNearbyOres(MinecraftClient client) {
        cachedOres.clear();
        if (client.player == null || client.world == null) return;

        BlockPos pPos = client.player.getBlockPos();
        int r = 18;
        int rY = 14;

        for (int x = -r; x <= r; x++) {
            for (int y = -rY; y <= rY; y++) {
                for (int z = -r; z <= r; z++) {
                    BlockPos pos = pPos.add(x, y, z);
                    Block block = client.world.getBlockState(pos).getBlock();

                    int color = 0;
                    if (block == Blocks.DIAMOND_ORE || block == Blocks.DEEPSLATE_DIAMOND_ORE) {
                        color = 0xFF00FFFF;
                    } else if (block == Blocks.ANCIENT_DEBRIS) {
                        color = 0xFFFF4422;
                    } else if (block == Blocks.EMERALD_ORE || block == Blocks.DEEPSLATE_EMERALD_ORE) {
                        color = 0xFF22FF44;
                    } else if (block == Blocks.GOLD_ORE || block == Blocks.DEEPSLATE_GOLD_ORE) {
                        color = 0xFFFFDD00;
                    } else if (block == Blocks.IRON_ORE || block == Blocks.DEEPSLATE_IRON_ORE) {
                        color = 0xFFD8AF93;
                    }

                    if (color != 0) {
                        cachedOres.add(new OreTarget(pos, color));
                    }
                }
            }
        }
    }

    private static void scanNearbyChests(MinecraftClient client) {
        cachedChests.clear();
        if (client.player == null || client.world == null) return;

        BlockPos pPos = client.player.getBlockPos();
        int r = 28;
        int rY = 16;

        for (int x = -r; x <= r; x++) {
            for (int y = -rY; y <= rY; y++) {
                for (int z = -r; z <= r; z++) {
                    BlockPos pos = pPos.add(x, y, z);
                    Block block = client.world.getBlockState(pos).getBlock();

                    int color = 0;
                    if (block == Blocks.CHEST || block == Blocks.BARREL) {
                        color = 0xFFFFAA00;
                    } else if (block == Blocks.TRAPPED_CHEST) {
                        color = 0xFFFF3333;
                    } else if (block == Blocks.ENDER_CHEST) {
                        color = 0xFFB432FF;
                    } else if (block instanceof ShulkerBoxBlock) {
                        color = 0xFFFF55CC;
                    }

                    if (color != 0) {
                        cachedChests.add(new OreTarget(pos, color));
                    }
                }
            }
        }
    }

    private static Vec3d worldToScreen(MinecraftClient client, Vec3d target, Vec3d camPos, float yaw, float pitch, double fov, int screenW, int screenH) {
        Vec3d rel = target.subtract(camPos);

        double yawRad = Math.toRadians(yaw);
        double pitchRad = Math.toRadians(pitch);

        double sinY = Math.sin(yawRad);
        double cosY = Math.cos(yawRad);
        double x1 = -rel.x * cosY - rel.z * sinY;
        double z1 = -rel.x * sinY + rel.z * cosY;

        double sinP = Math.sin(pitchRad);
        double cosP = Math.cos(pitchRad);
        double y2 = rel.y * cosP - z1 * sinP;
        double z2 = rel.y * sinP + z1 * cosP;

        if (z2 <= 0.1) return null;

        double aspect = (double) screenW / (double) screenH;
        double tanHalfFov = Math.tan(Math.toRadians(fov * 0.5));

        double ndcX = x1 / (z2 * tanHalfFov * aspect);
        double ndcY = y2 / (z2 * tanHalfFov);

        double sx = (ndcX + 1.0) * 0.5 * screenW;
        double sy = (1.0 - ndcY) * 0.5 * screenH;

        if (sx < -200 || sx > screenW + 200 || sy < -200 || sy > screenH + 200) return null;
        return new Vec3d(sx, sy, z2);
    }

    private static void drawOutlineBox(DrawContext context, int x1, int y1, int x2, int y2, int color) {
        context.fill(x1, y1, x2, y1 + 1, color);
        context.fill(x1, y2 - 1, x2, y2, color);
        context.fill(x1, y1, x1 + 1, y2, color);
        context.fill(x2 - 1, y1, x2, y2, color);
    }

    private static void drawLine(DrawContext context, int x1, int y1, int x2, int y2, int color) {
        int steps = 24;
        for (int i = 0; i < steps; i++) {
            float t1 = (float) i / steps;
            float t2 = (float) (i + 1) / steps;
            int px1 = (int) (x1 + (x2 - x1) * t1);
            int py1 = (int) (y1 + (y2 - y1) * t1);
            int px2 = (int) (x1 + (x2 - x1) * t2);
            int py2 = (int) (y1 + (y2 - y1) * t2);
            context.fill(Math.min(px1, px2), Math.min(py1, py2), Math.max(px1, px2) + 1, Math.max(py1, py2) + 1, color);
        }
    }
}
