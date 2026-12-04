package com.corvo.abilities.client;

import com.corvo.abilities.CorvoAbilitiesMod;
import com.corvo.abilities.item.ModItems;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ComputeFovModifierEvent;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

@Mod.EventBusSubscriber(modid = CorvoAbilitiesMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class OutsiderMarkRenderer {

    @SubscribeEvent
    public static void onRenderHand(RenderHandEvent event) {
        if (!ClientAbilityState.hasOutsiderMark) return;
        if (event.getHand() != InteractionHand.MAIN_HAND) return;

        Minecraft mc = Minecraft.getInstance();
        AbstractClientPlayer player = mc.player;
        if (player == null) return;

        PoseStack poseStack = event.getPoseStack();
        float pt = event.getPartialTick();

        float blinkProgress = ClientAbilityState.blinkAnimTicks > 0
                ? (ClientAbilityState.blinkAnimTicks - pt) / ClientAbilityState.MAX_BLINK_ANIM_TICKS
                : 0.0F;
        blinkProgress = Mth.clamp(blinkProgress, 0.0F, 1.0F);

        float revealProgress = ClientAbilityState.markRevealTicks > 0
                ? (ClientAbilityState.markRevealTicks - pt) / ClientAbilityState.MAX_MARK_REVEAL_TICKS
                : 0.0F;
        revealProgress = Mth.clamp(revealProgress, 0.0F, 1.0F);

        float aim = ClientAbilityState.aimProgress;

        if (!event.getItemStack().isEmpty()) {
            applyAbilityHandAnimation(poseStack, aim, blinkProgress, revealProgress);
            return;
        }

        if (player.isInvisible() && !ClientAbilityState.isLocalPlayerInvisible()) {
            return;
        }

        event.setCanceled(true);
        poseStack.pushPose();

        applyAbilityHandAnimation(poseStack, aim, blinkProgress, revealProgress);

        float swing = event.getSwingProgress();
        float equip = event.getEquipProgress();
        float f1 = Mth.sqrt(swing);
        float f2 = -0.3F * Mth.sin(f1 * (float) Math.PI);
        float f3 = 0.4F * Mth.sin(f1 * ((float) Math.PI * 2F));
        float f4 = -0.4F * Mth.sin(swing * (float) Math.PI);

        poseStack.translate(f2 + 0.64000005F, f3 - 0.6F + equip * -0.6F, f4 - 0.71999997F);
        poseStack.mulPose(Axis.YP.rotationDegrees(45.0F));
        float f5 = Mth.sin(swing * swing * (float) Math.PI);
        float f6 = Mth.sin(f1 * (float) Math.PI);
        poseStack.mulPose(Axis.YP.rotationDegrees(f6 * 70.0F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(f5 * -20.0F));

        poseStack.translate(-1.0F, 3.6F, 3.5F);
        poseStack.mulPose(Axis.ZP.rotationDegrees(120.0F));
        poseStack.mulPose(Axis.XP.rotationDegrees(200.0F));
        poseStack.mulPose(Axis.YP.rotationDegrees(-135.0F));
        poseStack.translate(5.6F, 0.0F, 0.0F);

        if (!ClientAbilityState.isLocalPlayerInvisible()) {
            PlayerRenderer playerRenderer = (PlayerRenderer) mc.getEntityRenderDispatcher().getRenderer(player);
            MultiBufferSource bufferSource = event.getMultiBufferSource();
            playerRenderer.renderRightHand(poseStack, bufferSource, event.getPackedLight(), player);
            if (bufferSource instanceof MultiBufferSource.BufferSource bs) {
                bs.endBatch();
            }
        }

        renderMarkGlyphOnRightHand(poseStack, player.tickCount + pt, aim, blinkProgress, revealProgress);

        poseStack.popPose();
    }

    private static void applyAbilityHandAnimation(PoseStack poseStack, float aim, float blink, float reveal) {
        if (reveal > 0.0F) {
            float curve = Mth.sin(reveal * (float) Math.PI);
            poseStack.translate(-0.22F * curve, 0.18F * curve, -0.15F * curve);
            poseStack.mulPose(Axis.ZP.rotationDegrees(18.0F * curve));
            poseStack.mulPose(Axis.XP.rotationDegrees(-12.0F * curve));
        }

        if (aim > 0.0F) {
            poseStack.translate(-0.14F * aim, 0.14F * aim, -0.10F * aim);
            poseStack.mulPose(Axis.XP.rotationDegrees(-16.0F * aim));
            poseStack.mulPose(Axis.YP.rotationDegrees(10.0F * aim));
        }

        if (blink > 0.0F) {
            float thrust = Mth.sin(blink * (float) Math.PI);
            poseStack.translate(-0.12F * thrust, 0.08F * thrust, -0.42F * thrust);
            poseStack.mulPose(Axis.XP.rotationDegrees(-32.0F * thrust));
        }
    }

    private static void renderMarkGlyphOnRightHand(PoseStack poseStack, float time,
                                                   float aim, float blink, float reveal) {
        float energy = Math.max(aim * 0.85F, blink);
        boolean invisible = ClientAbilityState.isLocalPlayerInvisible();
        float pulse = 0.72F + 0.18F * Mth.sin(time * 0.14F) + 0.28F * Math.max(energy, reveal);
        pulse = Mth.clamp(pulse, 0.5F, 1.0F);

        float r = invisible ? 0.35F : Mth.lerp(energy, 0.95F, 0.28F);
        float g = invisible ? 0.75F : Mth.lerp(energy, 0.82F, 0.92F);
        float b = invisible ? 0.95F : Mth.lerp(energy, 0.48F, 1.00F);
        float alpha = invisible ? 0.65F : Mth.clamp(0.80F + 0.20F * Math.max(energy, reveal), 0.0F, 1.0F);

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);

        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder buf = tesselator.getBuilder();
        Matrix4f m = poseStack.last().pose();

        float x = -0.506F;
        float cy = 0.57F;
        float cz = 0.0F;
        float s = 0.095F;

        float glowAlpha = (0.14F + 0.26F * Math.max(energy, reveal)) * pulse;
        buf.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        buf.vertex(m, x, cy - s * 1.15F, cz - s * 1.15F).color(r, g, b, glowAlpha).endVertex();
        buf.vertex(m, x, cy + s * 1.15F, cz - s * 1.15F).color(r, g, b, glowAlpha).endVertex();
        buf.vertex(m, x, cy + s * 1.15F, cz + s * 1.15F).color(r, g, b, glowAlpha).endVertex();
        buf.vertex(m, x, cy - s * 1.15F, cz + s * 1.15F).color(r, g, b, glowAlpha).endVertex();
        tesselator.end();

        RenderSystem.lineWidth(2.8F);
        buf.begin(VertexFormat.Mode.DEBUG_LINES, DefaultVertexFormat.POSITION_COLOR);

        markLine(buf, m, x - 0.002F, cy, cz, s, -0.95F, -0.15F, 0.95F, 0.08F, r, g, b, alpha);
        markLine(buf, m, x - 0.002F, cy, cz, s, -0.80F, -0.35F, 0.55F, 0.72F, r, g, b, alpha);
        markLine(buf, m, x - 0.002F, cy, cz, s, 0.55F, 0.72F, 0.95F, 0.08F, r, g, b, alpha);

        markLine(buf, m, x - 0.002F, cy, cz, s, -0.65F, 0.55F, 0.35F, -0.78F, r, g, b, alpha);
        markLine(buf, m, x - 0.002F, cy, cz, s, 0.35F, -0.78F, 0.85F, -0.30F, r, g, b, alpha);

        markLine(buf, m, x - 0.002F, cy, cz, s, -0.25F, 0.0F, 0.05F, 0.32F, 1.0F, 1.0F, 1.0F, alpha);
        markLine(buf, m, x - 0.002F, cy, cz, s, 0.05F, 0.32F, 0.35F, 0.0F, 1.0F, 1.0F, 1.0F, alpha);
        markLine(buf, m, x - 0.002F, cy, cz, s, 0.35F, 0.0F, 0.05F, -0.32F, 1.0F, 1.0F, 1.0F, alpha);
        markLine(buf, m, x - 0.002F, cy, cz, s, 0.05F, -0.32F, -0.25F, 0.0F, 1.0F, 1.0F, 1.0F, alpha);

        tesselator.end();

        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
        RenderSystem.disableBlend();
    }

    private static void markLine(BufferBuilder buf, Matrix4f m, float x, float cy, float cz, float s,
                                 float y1, float z1, float y2, float z2,
                                 float r, float g, float b, float a) {
        buf.vertex(m, x, cy + y1 * s, cz + z1 * s).color(r, g, b, a).endVertex();
        buf.vertex(m, x, cy + y2 * s, cz + z2 * s).color(r, g, b, a).endVertex();
    }

    private static boolean isUsingMaskZoom() {
        Minecraft mc = Minecraft.getInstance();
        return mc.player != null
                && mc.screen == null
                && mc.options.getCameraType().isFirstPerson()
                && mc.player.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.CORVO_MASK.get())
                && ModKeyBindings.MASK_ZOOM_KEY.isDown();
    }

    @SubscribeEvent
    public static void onComputeFov(ComputeFovModifierEvent event) {
        if (isUsingMaskZoom()) {
            event.setNewFovModifier(0.28F);
            return;
        }
        if (ClientAbilityState.blinkAnimTicks > 0) {
            float t = (float) ClientAbilityState.blinkAnimTicks / ClientAbilityState.MAX_BLINK_ANIM_TICKS;
            float fovBoost = Mth.sin(t * (float) Math.PI) * 0.24F;
            event.setNewFovModifier(event.getNewFovModifier() + fovBoost);
        } else if (ClientAbilityState.aimProgress > 0.0F) {
            event.setNewFovModifier(event.getNewFovModifier() - ClientAbilityState.aimProgress * 0.04F);
        }
    }

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        GuiGraphics graphics = event.getGuiGraphics();
        int width = event.getWindow().getGuiScaledWidth();
        int height = event.getWindow().getGuiScaledHeight();

        // Тёмная рамка тени во время невидимости
        if (ClientAbilityState.isLocalPlayerInvisible()) {
            int edge = 10;
            int shadow = 0x55081822;
            graphics.fill(0, 0, width, edge, shadow);
            graphics.fill(0, height - edge, width, height, shadow);
            graphics.fill(0, edge, edge, height - edge, shadow);
            graphics.fill(width - edge, edge, width, height - edge, shadow);
        }

        // Оптический зум линзы маски Корво
        if (isUsingMaskZoom()) {
            int cx = width / 2;
            int cy = height / 2;
            int borderX = width / 6;
            int borderY = height / 8;

            graphics.fill(0, 0, width, borderY, 0xCC06090D);
            graphics.fill(0, height - borderY, width, height, 0xCC06090D);
            graphics.fill(0, borderY, borderX, height - borderY, 0xCC06090D);
            graphics.fill(width - borderX, borderY, width, height - borderY, 0xCC06090D);

            int brass = 0xAAC89B42;
            graphics.fill(borderX, borderY, width - borderX, borderY + 2, brass);
            graphics.fill(borderX, height - borderY - 2, width - borderX, height - borderY, brass);
            graphics.fill(borderX, borderY, borderX + 2, height - borderY, brass);
            graphics.fill(width - borderX - 2, borderY, width - borderX, height - borderY, brass);

            graphics.fill(cx - 18, cy, cx - 5, cy + 1, brass);
            graphics.fill(cx + 6, cy, cx + 19, cy + 1, brass);
            graphics.fill(cx, cy - 18, cx + 1, cy - 5, brass);
            graphics.fill(cx, cy + 6, cx + 1, cy + 19, brass);
        }

        if (ClientAbilityState.blinkAnimTicks > 0) {
            float t = (float) ClientAbilityState.blinkAnimTicks / ClientAbilityState.MAX_BLINK_ANIM_TICKS;
            int alpha = (int) (Mth.sin(t * (float) Math.PI) * 95.0F);
            int color = (alpha << 24) | 0x0A4B6E;
            graphics.fill(0, 0, width, height, color);
        } else if (ClientAbilityState.markRevealTicks > 30) {
            float t = (ClientAbilityState.markRevealTicks - 30) / 20.0F;
            int alpha = (int) (Mth.sin(t * (float) Math.PI) * 85.0F);
            int color = (alpha << 24) | 0xE6B84D;
            graphics.fill(0, 0, width, height, color);
        }
    }
}
