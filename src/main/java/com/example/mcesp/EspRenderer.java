package com.example.mcesp;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.joml.Matrix4f;

import java.util.List;

public class EspRenderer {
    private static final Minecraft MC = Minecraft.getInstance();

    private boolean espPressed = false;
    private boolean tracersPressed = false;
    private boolean xrayPressed = false;
    private boolean menuPressed = false;

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (MC.player == null) return;

        if (KeyBindings.toggleEsp != null) {
            boolean down = KeyBindings.toggleEsp.isDown() || KeyBindings.toggleEsp.consumeClick();
            if (down && !espPressed) {
                EspConfig.espEnabled = !EspConfig.espEnabled;
                EspConfig.save();
                MC.player.displayClientMessage(
                        Component.literal("§b[ESP] §fПодсветка и таблички: " + (EspConfig.espEnabled ? "§aВКЛ" : "§cВЫКЛ")),
                        true
                );
            }
            espPressed = down;
        }

        if (KeyBindings.toggleTracers != null) {
            boolean down = KeyBindings.toggleTracers.isDown() || KeyBindings.toggleTracers.consumeClick();
            if (down && !tracersPressed) {
                EspConfig.tracersEnabled = !EspConfig.tracersEnabled;
                EspConfig.save();
                MC.player.displayClientMessage(
                        Component.literal("§b[ESP] §fТрейсеры (линии): " + (EspConfig.tracersEnabled ? "§aВКЛ" : "§cВЫКЛ")),
                        true
                );
            }
            tracersPressed = down;
        }

        if (KeyBindings.toggleXray != null) {
            boolean down = KeyBindings.toggleXray.isDown() || KeyBindings.toggleXray.consumeClick();
            if (down && !xrayPressed) {
                EspConfig.xrayEnabled = !EspConfig.xrayEnabled;
                EspConfig.save();
                rebuildChunks();
                MC.player.displayClientMessage(
                        Component.literal("§b[ESP] §fX-Ray: " + (EspConfig.xrayEnabled ? "§aВКЛ" : "§cВЫКЛ")),
                        true
                );
            }
            xrayPressed = down;
        }

        if (KeyBindings.openMenu != null) {
            boolean down = KeyBindings.openMenu.isDown() || KeyBindings.openMenu.consumeClick();
            if (down && !menuPressed && MC.screen == null) {
                MC.setScreen(new EspScreen());
            }
            menuPressed = down;
        }
    }

    public static void rebuildChunks() {
        if (MC.levelRenderer != null) {
            MC.levelRenderer.allChanged();
        }
    }

    @SubscribeEvent
    public void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) return;
        if (!EspConfig.espEnabled && !EspConfig.tracersEnabled) return;

        Level level = MC.level;
        LocalPlayer player = MC.player;
        if (level == null || player == null) return;

        PoseStack poseStack = event.getPoseStack();
        Vec3 cameraPos = event.getCamera().getPosition();
        float partialTick = event.getPartialTick();

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.lineWidth(2.0f);

        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder buffer = tesselator.getBuilder();
        buffer.begin(VertexFormat.Mode.DEBUG_LINES, DefaultVertexFormat.POSITION_COLOR);

        Matrix4f pose = poseStack.last().pose();

        if (EspConfig.espEnabled) {
            AABB search = player.getBoundingBox().inflate(EspConfig.espRange);
            List<Entity> entities = level.getEntities(player, search, e -> e instanceof LivingEntity);

            for (Entity entity : entities) {
                if (entity == player) continue;

                double ix = Mth.lerp(partialTick, entity.xOld, entity.getX()) - entity.getX();
                double iy = Mth.lerp(partialTick, entity.yOld, entity.getY()) - entity.getY();
                double iz = Mth.lerp(partialTick, entity.zOld, entity.getZ()) - entity.getZ();

                AABB box = entity.getBoundingBox().move(ix, iy, iz);
                drawBox(buffer, pose, cameraPos, box, colorFor(entity));
            }
        }

        if (EspConfig.tracersEnabled) {
            AABB search = player.getBoundingBox().inflate(EspConfig.tracerRange);
            List<Entity> entities = level.getEntities(player, search, e -> e instanceof LivingEntity);

            Vec3 lookVec = player.getViewVector(partialTick);
            Vec3 start = cameraPos.add(lookVec.x * 0.5, lookVec.y * 0.5, lookVec.z * 0.5);

            for (Entity entity : entities) {
                if (entity == player) continue;

                double ix = Mth.lerp(partialTick, entity.xOld, entity.getX());
                double iy = Mth.lerp(partialTick, entity.yOld, entity.getY()) + entity.getBbHeight() * 0.5;
                double iz = Mth.lerp(partialTick, entity.zOld, entity.getZ());

                drawLine(buffer, pose, cameraPos, start, new Vec3(ix, iy, iz), colorFor(entity));
            }
        }

        tesselator.end();

        if (EspConfig.espEnabled) {
            AABB search = player.getBoundingBox().inflate(EspConfig.espRange);
            List<Entity> entities = level.getEntities(player, search, e -> e instanceof LivingEntity);
            MultiBufferSource.BufferSource bufferSource = MC.renderBuffers().bufferSource();

            for (Entity entity : entities) {
                if (entity == player || !(entity instanceof LivingEntity living)) continue;
                renderNametag(poseStack, bufferSource, living, player, cameraPos, partialTick);
            }

            bufferSource.endBatch();
        }

        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
    }

    private static void renderNametag(PoseStack poseStack, MultiBufferSource.BufferSource bufferSource, LivingEntity entity, LocalPlayer player, Vec3 cameraPos, float partialTick) {
        double ix = Mth.lerp(partialTick, entity.xOld, entity.getX());
        double iy = Mth.lerp(partialTick, entity.yOld, entity.getY()) + entity.getBbHeight() + 0.55;
        double iz = Mth.lerp(partialTick, entity.zOld, entity.getZ());

        double dist = player.distanceTo(entity);
        float hp = entity.getHealth();
        float maxHp = entity.getMaxHealth();

        String hpColor = (hp / maxHp > 0.6f) ? "§a" : (hp / maxHp > 0.3f) ? "§e" : "§c";
        String name = entity.getDisplayName().getString();
        String text = String.format("§f%s %s%.1f HP §7[%.0fм]", name, hpColor, hp, dist);

        poseStack.pushPose();
        poseStack.translate(ix - cameraPos.x, iy - cameraPos.y, iz - cameraPos.z);
        poseStack.mulPose(MC.getEntityRenderDispatcher().cameraOrientation());

        float scale = (float) Math.max(0.025, dist * 0.0032);
        poseStack.scale(-scale, -scale, scale);

        Matrix4f matrix = poseStack.last().pose();
        Font font = MC.font;
        float textWidth = font.width(text) / 2.0f;

        font.drawInBatch(
                text,
                -textWidth,
                0,
                0xFFFFFFFF,
                false,
                matrix,
                bufferSource,
                Font.DisplayMode.SEE_THROUGH,
                0x90000000,
                15728880
        );

        poseStack.popPose();
    }

    private static int colorFor(Entity entity) {
        if (entity instanceof Player) return 0xFFFF0000;
        if (entity instanceof Enemy) return 0xFFFF5500;
        return 0xFF00FF00;
    }

    private static void drawBox(BufferBuilder buffer, Matrix4f pose, Vec3 cameraPos, AABB box, int argb) {
        float x = (float) (box.minX - cameraPos.x);
        float y = (float) (box.minY - cameraPos.y);
        float z = (float) (box.minZ - cameraPos.z);
        float x2 = (float) (box.maxX - cameraPos.x);
        float y2 = (float) (box.maxY - cameraPos.y);
        float z2 = (float) (box.maxZ - cameraPos.z);

        line(buffer, pose, x, y, z, x2, y, z, argb);
        line(buffer, pose, x2, y, z, x2, y, z2, argb);
        line(buffer, pose, x2, y, z2, x, y, z2, argb);
        line(buffer, pose, x, y, z2, x, y, z, argb);

        line(buffer, pose, x, y2, z, x2, y2, z, argb);
        line(buffer, pose, x2, y2, z, x2, y2, z2, argb);
        line(buffer, pose, x2, y2, z2, x, y2, z2, argb);
        line(buffer, pose, x, y2, z2, x, y2, z, argb);

        line(buffer, pose, x, y, z, x, y2, z, argb);
        line(buffer, pose, x2, y, z, x2, y2, z, argb);
        line(buffer, pose, x2, y, z2, x2, y2, z2, argb);
        line(buffer, pose, x, y, z2, x, y2, z2, argb);
    }

    private static void drawLine(BufferBuilder buffer, Matrix4f pose, Vec3 cameraPos, Vec3 from, Vec3 to, int argb) {
        line(
                buffer,
                pose,
                (float) (from.x - cameraPos.x), (float) (from.y - cameraPos.y), (float) (from.z - cameraPos.z),
                (float) (to.x - cameraPos.x), (float) (to.y - cameraPos.y), (float) (to.z - cameraPos.z),
                argb
        );
    }

    private static void line(BufferBuilder buffer, Matrix4f pose, float x1, float y1, float z1, float x2, float y2, float z2, int argb) {
        int a = (argb >> 24) & 0xFF;
        int r = (argb >> 16) & 0xFF;
        int g = (argb >> 8) & 0xFF;
        int b = argb & 0xFF;

        buffer.vertex(pose, x1, y1, z1).color(r, g, b, a).endVertex();
        buffer.vertex(pose, x2, y2, z2).color(r, g, b, a).endVertex();
    }
}
