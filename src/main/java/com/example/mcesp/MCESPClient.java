package com.example.mcesp;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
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
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public class MCESPClient implements ClientModInitializer {
    public static KeyBinding MENU_KEY;
    public static KeyBinding AIM_KEY;

    @Override
    public void onInitializeClient() {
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
            while (MENU_KEY.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new FclMenuScreen());
                }
            }

            while (AIM_KEY.wasPressed()) {
                ModConfig.aimBotEnabled = !ModConfig.aimBotEnabled;
            }

            CombatModules.onTick(client);
        });

        HudRenderCallback.EVENT.register((drawContext, tickCounter) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player == null || client.world == null || client.options.hudHidden) return;

            if (ModConfig.espEnabled || ModConfig.tracersEnabled) {
                render2DEspAndTracers(drawContext, client);
            }

            if (ModConfig.hudEnabled) {
                renderDarkHud(drawContext, client);
            }
        });
    }

    private static void renderDarkHud(DrawContext context, MinecraftClient client) {
        List<String> active = new ArrayList<>();
        if (ModConfig.espEnabled) active.add("ESP");
        if (ModConfig.tracersEnabled) active.add("Tracers");
        if (ModConfig.killAuraEnabled) active.add("KillAura");
        if (ModConfig.aimBotEnabled) active.add("AimBot");
        if (ModConfig.triggerBotEnabled) active.add("TriggerBot");
        if (ModConfig.autoSprintEnabled) active.add("AutoSprint");
        if (ModConfig.autoTotemEnabled) active.add("AutoTotem");
        if (ModConfig.fullBrightEnabled) active.add("FullBright");

        int fps = client.getCurrentFps();
        int boxWidth = 132;
        int boxHeight = 18 + active.size() * 11;

        context.fill(6, 6, 6 + boxWidth, 6 + boxHeight, 0x450B0E17);
        context.fill(6, 6, 8, 6 + boxHeight, 0xFF9D4EDD);

        Text title = Text.literal("Gemini").formatted(Formatting.LIGHT_PURPLE, Formatting.BOLD)
                .append(Text.literal("Cheat").formatted(Formatting.AQUA, Formatting.BOLD))
                .append(Text.literal(" | ").formatted(Formatting.GRAY))
                .append(Text.literal(fps + " FPS").formatted(Formatting.WHITE, Formatting.BOLD));

        context.drawTextWithShadow(client.textRenderer, title, 12, 10, 0xFFFFFFFF);

        int y = 23;
        for (String name : active) {
            Text item = Text.literal("› ").formatted(Formatting.AQUA)
                    .append(Text.literal(name).formatted(Formatting.WHITE));
            context.drawTextWithShadow(client.textRenderer, item, 12, y, 0xFFFFFFFF);
            y += 11;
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

        for (Entity entity : client.world.getEntities()) {
            if (entity == client.player || !(entity instanceof LivingEntity living) || !living.isAlive()) {
                continue;
            }
            if (!ModConfig.matchesTargetFilter(entity)) {
                continue;
            }

            double dist = client.player.distanceTo(entity);
            if (dist > ModConfig.espRange) continue;

            Vec3d targetPos = new Vec3d(entity.getX(), entity.getY() + entity.getHeight() / 2.0, entity.getZ());
            Vec3d rel = targetPos.subtract(camPos);

            double z = rel.dotProduct(forward);
            double x = rel.dotProduct(right);
            double y = rel.dotProduct(up);

            int color = (entity instanceof PlayerEntity) ? 0xFFFF2222 : (entity instanceof HostileEntity ? 0xFFFF8800 : 0xFF88FF44);

            // Трейсеры (линии от центра экрана к цели, работают даже если цель сзади/сбоку)
            if (ModConfig.tracersEnabled) {
                double zSafe = (z <= 0.1) ? 0.1 : z;
                double ndcX = x / (zSafe * tanHalfFov * aspect);
                double ndcY = y / (zSafe * tanHalfFov);
                if (z <= 0.1) {
                    ndcY = -Math.abs(ndcY) - 1.0;
                }
                int tracerX = MathHelper.clamp((int) ((ndcX + 1.0) * 0.5 * width), 4, width - 4);
                int tracerY = MathHelper.clamp((int) ((1.0 - ndcY) * 0.5 * height), 4, height - 4);
                drawLine(context, centerX, centerY, tracerX, tracerY, color);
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

            // Полоска здоровья (HP Bar)
            float maxHp = Math.max(1.0f, living.getMaxHealth());
            float currentHp = MathHelper.clamp(living.getHealth(), 0.0f, maxHp);
            float hpPercent = currentHp / maxHp;

            int barLeft = left - 4;
            int barRight = left - 2;
            int filledHeight = (int) ((bottom - top) * hpPercent);
            int barTop = bottom - filledHeight;

            int hpColor = (hpPercent > 0.6f) ? 0xFF22FF44 : (hpPercent > 0.3f ? 0xFFFFDD22 : 0xFFFF2222);

            context.fill(barLeft - 1, top - 1, barRight + 1, bottom + 1, 0xAA000000);
            context.fill(barLeft, barTop, barRight, bottom, hpColor);

            String label = entity.getName().getString() + " [" + (int) dist + "m] §a" + (int) Math.ceil(currentHp + living.getAbsorptionAmount()) + "❤";
            context.drawTextWithShadow(client.textRenderer, Text.literal(label), left, top - 10, 0xFFFFFFFF);
        }
    }

    private static void drawLine(DrawContext context, int x0, int y0, int x1, int y1, int color) {
        int dx = x1 - x0;
        int dy = y1 - y0;
        int steps = Math.max(Math.abs(dx), Math.abs(dy));
        if (steps == 0) {
            context.fill(x0, y0, x0 + 1, y0 + 1, color);
            return;
        }
        // Шаг в 2 пикселя для высокой производительности (FPS) на телефоне в FCL
        int stepInc = Math.max(1, steps / 120);
        for (int i = 0; i <= steps; i += stepInc) {
            int px = x0 + (dx * i) / steps;
            int py = y0 + (dy * i) / steps;
            context.fill(px, py, px + 1, py + 1, color);
        }
    }
}
