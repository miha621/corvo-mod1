package com.corvo.abilities.client.mask;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class CorvoMaskItemRenderer extends BlockEntityWithoutLevelRenderer {
    private CorvoMaskModel model;

    public CorvoMaskItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(),
                Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext displayContext,
                             PoseStack poseStack, MultiBufferSource buffer,
                             int packedLight, int packedOverlay) {
        if (this.model == null) {
            this.model = new CorvoMaskModel(
                    Minecraft.getInstance().getEntityModels().bakeLayer(ModModelLayers.CORVO_MASK)
            );
        }

        poseStack.pushPose();
        poseStack.translate(0.5D, 0.25D, 0.5D);
        poseStack.scale(1.0F, -1.0F, -1.0F);

        RenderType renderType = RenderType.entityCutoutNoCull(CorvoMaskTexture.getLocation());
        VertexConsumer vertexConsumer = ItemRenderer.getArmorFoilBuffer(buffer, renderType, false, stack.hasFoil());
        this.model.renderMaskOnly(poseStack, vertexConsumer, packedLight, packedOverlay);

        poseStack.popPose();
    }
}
