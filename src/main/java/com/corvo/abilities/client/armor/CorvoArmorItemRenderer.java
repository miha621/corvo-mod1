package com.corvo.abilities.client.armor;

import com.corvo.abilities.client.mask.ModModelLayers;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class CorvoArmorItemRenderer extends BlockEntityWithoutLevelRenderer {
    private final ArmorItem.Type armorType;
    private CorvoArmorModel model;

    public CorvoArmorItemRenderer(ArmorItem.Type armorType) {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(),
                Minecraft.getInstance().getEntityModels());
        this.armorType = armorType;
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext displayContext,
                             PoseStack poseStack, MultiBufferSource buffer,
                             int packedLight, int packedOverlay) {
        if (this.model == null) {
            ModelLayerLocation layer = switch (this.armorType) {
                case CHESTPLATE -> ModModelLayers.CORVO_CHESTPLATE;
                case LEGGINGS -> ModModelLayers.CORVO_LEGGINGS;
                case BOOTS -> ModModelLayers.CORVO_BOOTS;
                default -> ModModelLayers.CORVO_CHESTPLATE;
            };
            this.model = new CorvoArmorModel(
                    Minecraft.getInstance().getEntityModels().bakeLayer(layer)
            );
        }

        poseStack.pushPose();
        switch (this.armorType) {
            case CHESTPLATE -> poseStack.translate(0.5D, 0.90D, 0.5D);
            case LEGGINGS -> poseStack.translate(0.5D, 1.48D, 0.5D);
            case BOOTS -> poseStack.translate(0.5D, 1.82D, 0.5D);
            default -> poseStack.translate(0.5D, 0.5D, 0.5D);
        }
        poseStack.scale(1.0F, -1.0F, -1.0F);

        RenderType renderType = RenderType.entityCutoutNoCull(CorvoArmorTexture.getLocation());
        VertexConsumer vertexConsumer = ItemRenderer.getArmorFoilBuffer(buffer, renderType, false, stack.hasFoil());

        switch (this.armorType) {
            case CHESTPLATE -> this.model.renderChestplateOnly(poseStack, vertexConsumer, packedLight, packedOverlay);
            case LEGGINGS -> this.model.renderLeggingsOnly(poseStack, vertexConsumer, packedLight, packedOverlay);
            case BOOTS -> this.model.renderBootsOnly(poseStack, vertexConsumer, packedLight, packedOverlay);
            default -> {}
        }

        poseStack.popPose();
    }
}
