package com.hitanimation;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.opengl.GL11;

import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class HitIndicatorRenderer {

    private static final Minecraft mc = Minecraft.getMinecraft();

    public static final HitIndicatorRenderer INSTANCE = new HitIndicatorRenderer();

    private final Map<Integer, Long> hitEntities = new ConcurrentHashMap<>();

    private HitIndicatorRenderer() {}

    @SubscribeEvent
    public void onAttack(AttackEntityEvent event) {
        if (event.entityPlayer != mc.thePlayer) return;
        if (!isEnabled()) return;

        Entity target = event.target;
        if (target instanceof EntityLivingBase) {
            hitEntities.put(target.getEntityId(), System.currentTimeMillis());
        }
    }

    @SubscribeEvent
    public void onRenderWorld(RenderWorldLastEvent event) {
        if (!isEnabled()) return;
        if (mc.theWorld == null || mc.thePlayer == null) return;
        if (hitEntities.isEmpty()) return;

        HitAnimationConfig cfg = HitAnimationMod.instance.getConfig();
        long now = System.currentTimeMillis();
        float partialTicks = event.partialTicks;

        double playerX = mc.thePlayer.lastTickPosX + (mc.thePlayer.posX - mc.thePlayer.lastTickPosX) * partialTicks;
        double playerY = mc.thePlayer.lastTickPosY + (mc.thePlayer.posY - mc.thePlayer.lastTickPosY) * partialTicks;
        double playerZ = mc.thePlayer.lastTickPosZ + (mc.thePlayer.posZ - mc.thePlayer.lastTickPosZ) * partialTicks;

        GlStateManager.pushMatrix();
        GlStateManager.disableTexture2D();
        GlStateManager.enableBlend();
        GlStateManager.disableDepth();
        GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GlStateManager.disableLighting();

        long duration = cfg.getDisplayDuration();

        Iterator<Map.Entry<Integer, Long>> iterator = hitEntities.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<Integer, Long> entry = iterator.next();
            int entityId = entry.getKey();
            long hitTime = entry.getValue();

            long elapsed = now - hitTime;
            if (elapsed > duration) {
                iterator.remove();
                continue;
            }

            Entity entity = mc.theWorld.getEntityByID(entityId);
            if (entity == null || !entity.isEntityAlive()) {
                iterator.remove();
                continue;
            }

            float alpha = cfg.getColorA() * (1.0f - (float) elapsed / duration);

            double entityX = entity.lastTickPosX + (entity.posX - entity.lastTickPosX) * partialTicks;
            double entityY = entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * partialTicks;
            double entityZ = entity.lastTickPosZ + (entity.posZ - entity.lastTickPosZ) * partialTicks;

            double x = entityX - playerX;
            double y = entityY - playerY;
            double z = entityZ - playerZ;

            AxisAlignedBB box = entity.getEntityBoundingBox();
            double width = (box.maxX - box.minX) / 2.0;
            double height = box.maxY - box.minY;

            drawFilledBox(x - width, y, z - width, x + width, y + height, z + width,
                         cfg.getColorR(), cfg.getColorG(), cfg.getColorB(), alpha);
        }

        GlStateManager.enableDepth();
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
        GlStateManager.enableLighting();
        GlStateManager.popMatrix();
    }

    private void drawFilledBox(double x1, double y1, double z1, double x2, double y2, double z2,
                               float r, float g, float b, float a) {
        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer wr = tessellator.getWorldRenderer();

        wr.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);

        wr.pos(x1, y1, z1).color(r, g, b, a).endVertex();
        wr.pos(x2, y1, z1).color(r, g, b, a).endVertex();
        wr.pos(x2, y1, z2).color(r, g, b, a).endVertex();
        wr.pos(x1, y1, z2).color(r, g, b, a).endVertex();

        wr.pos(x1, y2, z1).color(r, g, b, a).endVertex();
        wr.pos(x1, y2, z2).color(r, g, b, a).endVertex();
        wr.pos(x2, y2, z2).color(r, g, b, a).endVertex();
        wr.pos(x2, y2, z1).color(r, g, b, a).endVertex();

        wr.pos(x1, y1, z1).color(r, g, b, a).endVertex();
        wr.pos(x1, y2, z1).color(r, g, b, a).endVertex();
        wr.pos(x2, y2, z1).color(r, g, b, a).endVertex();
        wr.pos(x2, y1, z1).color(r, g, b, a).endVertex();

        wr.pos(x1, y1, z2).color(r, g, b, a).endVertex();
        wr.pos(x2, y1, z2).color(r, g, b, a).endVertex();
        wr.pos(x2, y2, z2).color(r, g, b, a).endVertex();
        wr.pos(x1, y2, z2).color(r, g, b, a).endVertex();

        wr.pos(x1, y1, z1).color(r, g, b, a).endVertex();
        wr.pos(x1, y1, z2).color(r, g, b, a).endVertex();
        wr.pos(x1, y2, z2).color(r, g, b, a).endVertex();
        wr.pos(x1, y2, z1).color(r, g, b, a).endVertex();

        wr.pos(x2, y1, z1).color(r, g, b, a).endVertex();
        wr.pos(x2, y2, z1).color(r, g, b, a).endVertex();
        wr.pos(x2, y2, z2).color(r, g, b, a).endVertex();
        wr.pos(x2, y1, z2).color(r, g, b, a).endVertex();

        tessellator.draw();
    }

    private boolean isEnabled() {
        try {
            return HitAnimationMod.instance != null &&
                   HitAnimationMod.instance.getConfig() != null &&
                   HitAnimationMod.instance.getConfig().isEnabled();
        } catch (Exception e) {
            return false;
        }
    }

    public static void reset() {
        INSTANCE.hitEntities.clear();
    }
}
