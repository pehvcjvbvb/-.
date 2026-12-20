package com.example.mcesp;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.lwjgl.glfw.GLFW;

public class AimBot {
    public static final KeyMapping AIM_KEY = new KeyMapping(
            "key.mcesp.aimbot",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_R,
            "key.categories.mcesp"
    );

    // Если true — аимбот работает сразу без нажатия клавиши (удобно на телефоне в FCL)
    public static boolean alwaysOn = true;
    public static boolean enabled = false;

    public static double range = 32.0;   // дальность
    public static float smooth = 0.35F;  // плавность (0.15 медленно, 1.0 мгновенно)

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        while (AIM_KEY.consumeClick()) {
            enabled = !enabled;
        }

        if (!alwaysOn && !enabled) return;

        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || mc.level == null) return;

        LivingEntity target = null;
        double bestDist = Double.MAX_VALUE;

        for (LivingEntity e : mc.level.getEntitiesOfClass(
                LivingEntity.class,
                player.getBoundingBox().inflate(range),
                e -> e != player && e.isAlive() && !e.isSpectator()
        )) {
            double dist = player.distanceToSqr(e);
            if (dist < bestDist) {
                bestDist = dist;
                target = e;
            }
        }

        if (target == null) return;

        Vec3 tPos = target.getEyePosition();
        Vec3 pEye = player.getEyePosition();

        double dx = tPos.x - pEye.x;
        double dy = tPos.y - pEye.y;
        double dz = tPos.z - pEye.z;
        double horiz = Math.sqrt(dx * dx + dz * dz);

        float targetYaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0F);
        float targetPitch = (float) (-Math.toDegrees(Math.atan2(dy, horiz)));

        float yaw = player.getYRot() + Mth.wrapDegrees(targetYaw - player.getYRot()) * smooth;
        float pitch = player.getXRot() + (targetPitch - player.getXRot()) * smooth;

        player.setYRot(yaw);
        player.setXRot(pitch);
        player.setYHeadRot(yaw);
        player.yRotO = yaw;
        player.xRotO = pitch;
    }
}
