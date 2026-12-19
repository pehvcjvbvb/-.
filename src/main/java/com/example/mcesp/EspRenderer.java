package com.example.mcesp;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.joml.Matrix4f;

import java.util.List;

public class EspRenderer
{
    private static final Minecraft MC = Minecraft.getInstance();

    // ------------------------------------------------------------
    // Клавиши
    // ------------------------------------------------------------
    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event)
    {
        if (event.phase != TickEvent.Phase.END) return;

        while (KeyBindings.toggleEsp.consumeClick())
        {
            EspConfig.espEnabled = !EspConfig.espEnabled;
            EspConfig.save();
        }
        while (KeyBindings.toggleTracers.consumeClick())
        {
            EspConfig.tracersEnabled = !EspConfig.tracersEnabled;
            EspConfig.save();
        }
        while (KeyBindings.toggleXray.consumeClick())
        {
            EspConfig.xrayEnabled = !EspConfig.xrayEnabled;
            EspConfig.save();
        }
    }

    // ------------------------------------------------------------
    // Основной рендер ESP
    // ------------------------------------------------------------
    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent event)
    {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES)
            return;

        if (!EspConfig.espEnabled && !EspConfig.tracersEnabled)
            return;

        Level level = MC.level;
        LocalPlayer player = MC.player;
        if (level == null || player == null)
            return;

        PoseStack poseStack = new PoseStack();
        poseStack.mulPoseMatrix(event.getPoseStack().last().pose());
        
        Vec3 cameraPos = event.getCamera().getPosition();

        // ---- ESP ----
        if (EspConfig.espEnabled)
        {
            AABB search = player.getBoundingBox()
                    .inflate(EspConfig.espRange);

            List<Entity> entities = level.getEntities(player, search, e -> e instanceof LivingEntity);

            for (Entity entity : entities)
            {
                if (entity == player) continue;

                AABB box = entity.getBoundingBox();
                drawBox(poseStack, cameraPos, box, colorFor(entity));
            }
        }

        // ---- Tracers ----
        if (EspConfig.tracersEnabled)
        {
            AABB search = player.getBoundingBox()
                    .inflate(EspConfig.tracerRange);

            List<Entity> entities = level.getEntities(player, search, e -> e instanceof LivingEntity);

            Vec3 eye = player.getEyePosition();
            for (Entity entity : entities)
            {
                if (entity == player) continue;

                Vec3 target = entity.getBoundingBox().getCenter();
                drawLine(poseStack, cameraPos, eye, target, colorFor(entity));
            }
        }
    }

    // ------------------------------------------------------------
    // Утилиты рендера
    // ------------------------------------------------------------
    private static int colorFor(Entity entity)
    {
        if (entity instanceof Player) return 0xFFFF0000;      // красный — игроки
        if (entity instanceof net.minecraft.world.entity.monster.Enemy) return 0xFFFF5500; // оранжевый — враждебные
        return 0xFF00FF00;                                    // зелёный — остальные
    }

    private static void drawBox(PoseStack poseStack, Vec3 cameraPos, AABB box, int argb)
    {
        LevelRenderer levelRenderer = MC.levelRenderer;
        VertexConsumer consumer = MC.renderBuffers().bufferSource()
                .getBuffer(RenderType.lines());

        double x = box.minX - cameraPos.x;
        double y = box.minY - cameraPos.y;
        double z = box.minZ - cameraPos.z;
        double x2 = box.maxX - cameraPos.x;
        double y2 = box.maxY - cameraPos.y;
        double z2 = box.maxZ - cameraPos.z;

        Matrix4f pose = poseStack.last().pose();

        // Нижняя грань
        line(consumer, pose, x, y, z, x2, y, z, argb);
        line(consumer, pose, x2, y, z, x2, y, z2, argb);
        line(consumer, pose, x2, y, z2, x, y, z2, argb);
        line(consumer, pose, x, y, z2, x, y, z, argb);
        // Верхняя грань
        line(consumer, pose, x, y2, z, x2, y2, z, argb);
        line(consumer, pose, x2, y2, z, x2, y2, z2, argb);
        line(consumer, pose, x2, y2, z2, x, y2, z2, argb);
        line(consumer, pose, x, y2, z2, x, y2, z, argb);
        // Вертикали
        line(consumer, pose, x, y, z, x, y2, z, argb);
        line(consumer, pose, x2, y, z, x2, y2, z, argb);
        line(consumer, pose, x2, y, z2, x2, y2, z2, argb);
        line(consumer, pose, x, y, z2, x, y2, z2, argb);
    }

    private static void drawLine(PoseStack poseStack, Vec3 cameraPos, Vec3 from, Vec3 to, int argb)
    {
        VertexConsumer consumer = MC.renderBuffers().bufferSource()
                .getBuffer(RenderType.lines());
        Matrix4f pose = poseStack.last().pose();

        line(consumer,
                pose,
                from.x - cameraPos.x, from.y - cameraPos.y, from.z - cameraPos.z,
                to.x - cameraPos.x, to.y - cameraPos.y, to.z - cameraPos.z,
                argb);
    }

    private static void line(VertexConsumer consumer, Matrix4f pose,
                             double x1, double y1, double z1,
                             double x2, double y2, double z2,
                             int argb)
    {
        int a = (argb >> 24) & 0xFF;
        int r = (argb >> 16) & 0xFF;
        int g = (argb >> 8) & 0xFF;
        int b = argb & 0xFF;

        consumer.vertex(pose, (float)x1, (float)y1, (float)z1)
                .color(r, g, b, a)
                .normal(0, 1, 0)
                .endVertex();
        consumer.vertex(pose, (float)x2, (float)y2, (float)z2)
                .color(r, g, b, a)
                .normal(0, 1, 0)
                .endVertex();
    }
}
