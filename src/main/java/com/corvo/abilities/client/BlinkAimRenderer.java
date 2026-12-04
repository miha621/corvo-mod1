package com.corvo.abilities.client;

import com.corvo.abilities.CorvoAbilitiesMod;
import com.corvo.abilities.util.BlinkHelper;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

@Mod.EventBusSubscriber(modid = CorvoAbilitiesMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class BlinkAimRenderer {

    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (!ClientAbilityState.hasOutsiderMark || !ClientAbilityState.isAimingBlink) return;
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;

        BlinkHelper.BlinkTarget target = BlinkHelper.findTarget(mc.level, mc.player);
        Vec3 pos = target.position();
        Vec3 camPos = event.getCamera().getPosition();

        PoseStack poseStack = event.getPoseStack();
        poseStack.pushPose();
        poseStack.translate(pos.x - camPos.x, pos.y - camPos.y, pos.z - camPos.z);

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.lineWidth(2.8F);

        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder buf = tesselator.getBuilder();
        Matrix4f m = poseStack.last().pose();

        float time = (mc.player.tickCount + event.getPartialTick()) * 0.14F;
        float pulse = 0.42F + 0.05F * Mth.sin(time * 2.0F);

        // Красный цвет, если точка заблокирована; бирюзовый — если безопасно
        float r1 = target.isSafe() ? 0.25F : 1.0F;
        float g1 = target.isSafe() ? 0.90F : 0.25F;
        float b1 = target.isSafe() ? 1.00F : 0.25F;

        buf.begin(VertexFormat.Mode.DEBUG_LINES, DefaultVertexFormat.POSITION_COLOR);
        int segments = 24;
        for (int i = 0; i < segments; i++) {
            float a1 = (float) (2.0 * Math.PI * i / segments) + time;
            float a2 = (float) (2.0 * Math.PI * (i + 1) / segments) + time;

            float x1 = Mth.cos(a1) * pulse;
            float z1 = Mth.sin(a1) * pulse;
            float x2 = Mth.cos(a2) * pulse;
            float z2 = Mth.sin(a2) * pulse;

            buf.vertex(m, x1, 0.05F, z1).color(r1, g1, b1, 0.95F).endVertex();
            buf.vertex(m, x2, 0.05F, z2).color(r1, g1, b1, 0.95F).endVertex();

            float r2 = pulse * 0.55F;
            buf.vertex(m, Mth.cos(-a1) * r2, 0.95F, Mth.sin(-a1) * r2).color(r1, g1, b1, 0.72F).endVertex();
            buf.vertex(m, Mth.cos(-a2) * r2, 0.95F, Mth.sin(-a2) * r2).color(r1, g1, b1, 0.72F).endVertex();
        }

        // Золотые стрелки вверх при авто-запрыгивании на уступ
        if (target.isSafe() && target.isLedgeVault()) {
            float bob = 0.15F * Mth.sin(time * 3.0F);
            for (int k = 0; k < 2; k++) {
                float yBase = 0.35F + k * 0.35F + bob;
                buf.vertex(m, -0.22F, yBase, 0.0F).color(1.0F, 0.85F, 0.3F, 0.95F).endVertex();
                buf.vertex(m, 0.0F, yBase + 0.22F, 0.0F).color(1.0F, 0.85F, 0.3F, 0.95F).endVertex();
                buf.vertex(m, 0.0F, yBase + 0.22F, 0.0F).color(1.0F, 0.85F, 0.3F, 0.95F).endVertex();
                buf.vertex(m, 0.22F, yBase, 0.0F).color(1.0F, 0.85F, 0.3F, 0.95F).endVertex();
            }
        }

        tesselator.end();

        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
        poseStack.popPose();
    }
}
