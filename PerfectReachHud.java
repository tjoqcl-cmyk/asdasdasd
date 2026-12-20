package com.example.perfectreach;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.List;

public class PerfectReachHud {

    private double lastHitDistance = 0.0;
    private long lastHitTime = 0L;

    @SubscribeEvent
    public void onAttackEntity(AttackEntityEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || event.entityPlayer != mc.thePlayer || event.target == null) {
            return;
        }
        lastHitDistance = getDistanceToHitbox(mc, event.target);
        lastHitTime = System.currentTimeMillis();
    }

    @SubscribeEvent
    public void onRenderOverlay(RenderGameOverlayEvent.Text event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null || mc.gameSettings.showDebugInfo) {
            return;
        }

        ScaledResolution sr = new ScaledResolution(mc);
        FontRenderer fr = mc.fontRendererObj;
        int centerX = sr.getScaledWidth() / 2;
        int centerY = sr.getScaledHeight() / 2;

        EntityLivingBase aimedTarget = getLookedAtEntity(mc, 4.5);
        if (aimedTarget != null) {
            double currentDist = getDistanceToHitbox(mc, aimedTarget);
            boolean inOptimalZone = currentDist >= 2.70 && currentDist <= 3.00;
            boolean inReach = currentDist <= 3.00;

            String statusLabel = inOptimalZone ? String.format("PERFECT [%.2fb]", currentDist)
                    : (inReach ? String.format("IN RANGE [%.2fb]", currentDist)
                    : String.format("TOO FAR [%.2fb]", currentDist));

            int color = inOptimalZone ? 0x55FF55 : (inReach ? 0xFFFF55 : 0xFF5555);
            int textWidth = fr.getStringWidth(statusLabel);
            fr.drawStringWithShadow(statusLabel, centerX - (textWidth / 2), centerY + 12, color);
        }

        if (System.currentTimeMillis() - lastHitTime < 3000L && lastHitDistance > 0) {
            String hitText = String.format("Last Hit: %.2f blocks", lastHitDistance);
            fr.drawStringWithShadow(hitText, 10, 36, 0xFFFFFF);
        }
    }

    private EntityLivingBase getLookedAtEntity(Minecraft mc, double scanRange) {
        Entity renderView = mc.getRenderViewEntity();
        if (renderView == null) {
            return null;
        }

        Vec3 eyePos = renderView.getPositionEyes(1.0F);
        Vec3 lookVec = renderView.getLook(1.0F);
        Vec3 endVec = eyePos.addVector(lookVec.xCoord * scanRange, lookVec.yCoord * scanRange, lookVec.zCoord * scanRange);

        List<Entity> entities = mc.theWorld.getEntitiesWithinAABBExcludingEntity(
                renderView,
                renderView.getEntityBoundingBox().addCoord(lookVec.xCoord * scanRange, lookVec.yCoord * scanRange, lookVec.zCoord * scanRange).expand(1.0, 1.0, 1.0)
        );

        EntityLivingBase closestEntity = null;
        double closestDist = scanRange;

        for (Entity entity : entities) {
            if (!(entity instanceof EntityLivingBase) || !entity.canBeCollidedWith()) {
                continue;
            }
            float borderSize = entity.getCollisionBorderSize();
            AxisAlignedBB hitbox = entity.getEntityBoundingBox().expand(borderSize, borderSize, borderSize);
            MovingObjectPosition intercept = hitbox.calculateIntercept(eyePos, endVec);

            if (intercept != null) {
                double dist = eyePos.distanceTo(intercept.hitVec);
                if (dist < closestDist) {
                    closestDist = dist;
                    closestEntity = (EntityLivingBase) entity;
                }
            }
        }
        return closestEntity;
    }

    private double getDistanceToHitbox(Minecraft mc, Entity target) {
        Vec3 eyePos = mc.thePlayer.getPositionEyes(1.0F);
        float border = target.getCollisionBorderSize();
        AxisAlignedBB box = target.getEntityBoundingBox().expand(border, border, border);

        double clampedX = Math.max(box.minX, Math.min(eyePos.xCoord, box.maxX));
        double clampedY = Math.max(box.minY, Math.min(eyePos.yCoord, box.maxY));
        double clampedZ = Math.max(box.minZ, Math.min(eyePos.zCoord, box.maxZ));

        return eyePos.distanceTo(new Vec3(clampedX, clampedY, clampedZ));
    }
}
