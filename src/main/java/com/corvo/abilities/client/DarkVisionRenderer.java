package com.corvo.abilities.client;

import com.corvo.abilities.CorvoAbilitiesMod;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

@Mod.EventBusSubscriber(modid = CorvoAbilitiesMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class DarkVisionRenderer {
    private static final double VISION_RADIUS_SQ = 48.0 * 48.0;

    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (!ClientAbilityState.hasOutsiderMark || !ClientAbilityState.darkVisionActive) return;
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;

        Vec3 camPos = event.getCamera().getPosition();
        PoseStack poseStack = event.getPoseStack();
        float partialTick = event.getPartialTick();

        poseStack.pushPose();
        poseStack.translate(-camPos.x, -camPos.y, -camPos.z);

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);

        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder buffer = tesselator.getBuilder();
        Matrix4f matrix = poseStack.last().pose();

        // 1. Полупрозрачный золотой силуэт игроков сквозь стены
        buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        for (Player target : mc.level.players()) {
            if (target == mc.player || target.isSpectator()) continue;
            if (target.distanceToSqr(mc.player) > VISION_RADIUS_SQ) continue;

            AABB box = getInterpolatedBox(target, partialTick);
            drawFilledBox(buffer, matrix, box, 1.0F, 0.78F, 0.15F, 0.28F);
        }
        tesselator.end();

        // 2. Яркий золотой контур поверх силуэта
        RenderSystem.lineWidth(2.5F);
        buffer.begin(VertexFormat.Mode.DEBUG_LINES, DefaultVertexFormat.POSITION_COLOR);
        for (Player target : mc.level.players()) {
            if (target == mc.player || target.isSpectator()) continue;
            if (target.distanceToSqr(mc.player) > VISION_RADIUS_SQ) continue;

            AABB box = getInterpolatedBox(target, partialTick);
            drawWireframeBox(buffer, matrix, box, 1.0F, 0.9F, 0.25F, 0.95F);
        }
        tesselator.end();

        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
        poseStack.popPose();
    }

    private static AABB getInterpolatedBox(Player target, float pt) {
        double x = Mth.lerp(pt, target.xo, target.getX());
        double y = Mth.lerp(pt, target.yo, target.getY());
        double z = Mth.lerp(pt, target.zo, target.getZ());
        return target.getBoundingBox()
                .move(-target.getX(), -target.getY(), -target.getZ())
                .move(x, y, z)
                .inflate(0.05);
    }

    private static void drawFilledBox(BufferBuilder buf, Matrix4f m, AABB b, float r, float g, float bl, float a) {
        float x1 = (float) b.minX, y1 = (float) b.minY, z1 = (float) b.minZ;
        float x2 = (float) b.maxX, y2 = (float) b.maxY, z2 = (float) b.maxZ;

        buf.vertex(m, x1, y1, z1).color(r, g, bl, a).endVertex();
        buf.vertex(m, x2, y1, z1).color(r, g, bl, a).endVertex();
        buf.vertex(m, x2, y1, z2).color(r, g, bl, a).endVertex();
        buf.vertex(m, x1, y1, z2).color(r, g, bl, a).endVertex();

        buf.vertex(m, x1, y2, z1).color(r, g, bl, a).endVertex();
        buf.vertex(m, x1, y2, z2).color(r, g, bl, a).endVertex();
        buf.vertex(m, x2, y2, z2).color(r, g, bl, a).endVertex();
        buf.vertex(m, x2, y2, z1).color(r, g, bl, a).endVertex();

        buf.vertex(m, x1, y1, z1).color(r, g, bl, a).endVertex();
        buf.vertex(m, x1, y2, z1).color(r, g, bl, a).endVertex();
        buf.vertex(m, x2, y2, z1).color(r, g, bl, a).endVertex();
        buf.vertex(m, x2, y1, z1).color(r, g, bl, a).endVertex();

        buf.vertex(m, x1, y1, z2).color(r, g, bl, a).endVertex();
        buf.vertex(m, x2, y1, z2).color(r, g, bl, a).endVertex();
        buf.vertex(m, x2, y2, z2).color(r, g, bl, a).endVertex();
        buf.vertex(m, x1, y2, z2).color(r, g, bl, a).endVertex();

        buf.vertex(m, x1, y1, z1).color(r, g, bl, a).endVertex();
        buf.vertex(m, x1, y1, z2).color(r, g, bl, a).endVertex();
        buf.vertex(m, x1, y2, z2).color(r, g, bl, a).endVertex();
        buf.vertex(m, x1, y2, z1).color(r, g, bl, a).endVertex();

        buf.vertex(m, x2, y1, z1).color(r, g, bl, a).endVertex();
        buf.vertex(m, x2, y2, z1).color(r, g, bl, a).endVertex();
        buf.vertex(m, x2, y2, z2).color(r, g, bl, a).endVertex();
        buf.vertex(m, x2, y1, z2).color(r, g, bl, a).endVertex();
    }

    private static void drawWireframeBox(BufferBuilder buf, Matrix4f m, AABB b, float r, float g, float bl, float a) {
        float x1 = (float) b.minX, y1 = (float) b.minY, z1 = (float) b.minZ;
        float x2 = (float) b.maxX, y2 = (float) b.maxY, z2 = (float) b.maxZ;

        line(buf, m, x1, y1, z1, x2, y1, z1, r, g, bl, a);
        line(buf, m, x2, y1, z1, x2, y1, z2, r, g, bl, a);
        line(buf, m, x2, y1, z2, x1, y1, z2, r, g, bl, a);
        line(buf, m, x1, y1, z2, x1, y1, z1, r, g, bl, a);

        line(buf, m, x1, y2, z1, x2, y2, z1, r, g, bl, a);
        line(buf, m, x2, y2, z1, x2, y2, z2, r, g, bl, a);
        line(buf, m, x2, y2, z2, x1, y2, z2, r, g, bl, a);
        line(buf, m, x1, y2, z2, x1, y2, z1, r, g, bl, a);

        line(buf, m, x1, y1, z1, x1, y2, z1, r, g, bl, a);
        line(buf, m, x2, y1, z1, x2, y2, z1, r, g, bl, a);
        line(buf, m, x2, y1, z2, x2, y2, z2, r, g, bl, a);
        line(buf, m, x1, y1, z2, x1, y2, z2, r, g, bl, a);
    }

    private static void line(BufferBuilder buf, Matrix4f m,
                             float x1, float y1, float z1,
                             float x2, float y2, float z2,
                             float r, float g, float bl, float a) {
        buf.vertex(m, x1, y1, z1).color(r, g, bl, a).endVertex();
        buf.vertex(m, x2, y2, z2).color(r, g, bl, a).endVertex();
    }
}
