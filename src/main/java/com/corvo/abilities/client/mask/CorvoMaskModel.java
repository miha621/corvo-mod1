package com.corvo.abilities.client.mask;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.world.entity.LivingEntity;

public class CorvoMaskModel extends HumanoidModel<LivingEntity> {

    public CorvoMaskModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
        PartDefinition root = mesh.getRoot();

        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.ZERO);

        // 1. Тёмный кожаный капюшон и каркас
        head.addOrReplaceChild("cowl_back",
                CubeListBuilder.create().texOffs(64, 0).addBox(-4.6F, -8.6F, 1.0F, 9.2F, 9.0F, 3.6F),
                PartPose.ZERO);
        head.addOrReplaceChild("cowl_top",
                CubeListBuilder.create().texOffs(64, 14).addBox(-4.6F, -8.8F, -4.6F, 9.2F, 2.2F, 6.0F),
                PartPose.ZERO);
        head.addOrReplaceChild("cowl_right",
                CubeListBuilder.create().texOffs(64, 24).addBox(-4.7F, -8.4F, -4.2F, 1.5F, 8.6F, 5.8F),
                PartPose.ZERO);
        head.addOrReplaceChild("cowl_left",
                CubeListBuilder.create().texOffs(82, 24).addBox(3.2F, -8.4F, -4.2F, 1.5F, 8.6F, 5.8F),
                PartPose.ZERO);

        head.addOrReplaceChild("inner_shadow",
                CubeListBuilder.create().texOffs(64, 48).addBox(-4.2F, -7.8F, -4.55F, 8.4F, 7.8F, 0.8F),
                PartPose.ZERO);

        // 2. Кованая лобная часть и нахмуренные надбровные дуги
        head.addOrReplaceChild("forehead_plate",
                CubeListBuilder.create().texOffs(0, 0).addBox(-3.8F, -8.4F, -5.05F, 7.6F, 2.6F, 1.1F),
                PartPose.rotation(-0.08F, 0.0F, 0.0F));
        head.addOrReplaceChild("forehead_crest",
                CubeListBuilder.create().texOffs(0, 10).addBox(-1.1F, -8.7F, -5.25F, 2.2F, 3.0F, 1.1F),
                PartPose.rotation(-0.05F, 0.0F, 0.0F));
        head.addOrReplaceChild("brow_right",
                CubeListBuilder.create().texOffs(18, 10).addBox(-4.2F, -6.1F, -5.4F, 3.8F, 1.3F, 1.3F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.05F, 0.14F, 0.16F));
        head.addOrReplaceChild("brow_left",
                CubeListBuilder.create().texOffs(18, 16).addBox(0.4F, -6.1F, -5.4F, 3.8F, 1.3F, 1.3F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.05F, -0.14F, -0.16F));

        // 3. Переносица и носовая полость
        head.addOrReplaceChild("nose_bridge",
                CubeListBuilder.create().texOffs(0, 20).addBox(-0.65F, -5.6F, -5.55F, 1.3F, 2.9F, 1.2F),
                PartPose.rotation(0.10F, 0.0F, 0.0F));
        head.addOrReplaceChild("nose_cavity",
                CubeListBuilder.create().texOffs(68, 60).addBox(-0.85F, -3.5F, -5.15F, 1.7F, 1.4F, 0.7F),
                PartPose.ZERO);

        // 4. Левая глазница
        head.addOrReplaceChild("left_eye_rim_outer",
                CubeListBuilder.create().texOffs(24, 24).addBox(3.15F, -5.4F, -5.2F, 1.1F, 2.4F, 1.2F),
                PartPose.rotation(0.0F, -0.18F, 0.0F));
        head.addOrReplaceChild("left_eye_rim_bottom",
                CubeListBuilder.create().texOffs(0, 28).addBox(0.75F, -3.5F, -5.25F, 3.0F, 0.9F, 1.1F),
                PartPose.rotation(0.0F, -0.12F, -0.08F));

        // 5. Телескопическая латунная линза на правом глазу
        head.addOrReplaceChild("lens_housing",
                CubeListBuilder.create().texOffs(64, 68).addBox(-3.55F, -5.45F, -5.35F, 2.7F, 2.5F, 1.0F),
                PartPose.ZERO);
        head.addOrReplaceChild("lens_brass_ring_1",
                CubeListBuilder.create().texOffs(0, 48).addBox(-3.35F, -5.25F, -6.05F, 2.3F, 2.1F, 0.85F),
                PartPose.ZERO);
        head.addOrReplaceChild("lens_brass_ring_2",
                CubeListBuilder.create().texOffs(14, 48).addBox(-3.05F, -4.95F, -6.75F, 1.7F, 1.5F, 0.8F),
                PartPose.ZERO);
        head.addOrReplaceChild("lens_glass",
                CubeListBuilder.create().texOffs(96, 48).addBox(-2.85F, -4.75F, -6.82F, 1.3F, 1.1F, 0.25F),
                PartPose.ZERO);
        head.addOrReplaceChild("lens_focus_knob",
                CubeListBuilder.create().texOffs(28, 48).addBox(-5.05F, -4.7F, -4.9F, 0.7F, 1.1F, 1.1F),
                PartPose.ZERO);

        // 6. Скуловые пластины
        head.addOrReplaceChild("cheek_right",
                CubeListBuilder.create().texOffs(32, 0).addBox(-4.5F, -3.3F, -4.95F, 2.9F, 2.6F, 1.3F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.08F, 0.28F, 0.08F));
        head.addOrReplaceChild("cheek_left",
                CubeListBuilder.create().texOffs(32, 10).addBox(1.6F, -3.3F, -4.95F, 2.9F, 2.6F, 1.3F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.08F, -0.28F, -0.08F));

        // 7. Нижняя челюсть и стальная решётка-зубья
        head.addOrReplaceChild("jaw_chin_plate",
                CubeListBuilder.create().texOffs(0, 34).addBox(-2.8F, -0.65F, -5.25F, 5.6F, 1.25F, 1.35F),
                PartPose.rotation(-0.06F, 0.0F, 0.0F));
        head.addOrReplaceChild("jaw_side_right",
                CubeListBuilder.create().texOffs(24, 34).addBox(-4.35F, -1.6F, -4.55F, 1.8F, 2.0F, 3.2F),
                PartPose.rotation(0.0F, 0.16F, 0.0F));
        head.addOrReplaceChild("jaw_side_left",
                CubeListBuilder.create().texOffs(40, 34).addBox(2.55F, -1.6F, -4.55F, 1.8F, 2.0F, 3.2F),
                PartPose.rotation(0.0F, -0.16F, 0.0F));

        float[] grilleXs = {-2.25F, -1.2F, -0.2F, 0.8F, 1.85F};
        for (int i = 0; i < grilleXs.length; i++) {
            head.addOrReplaceChild("mouth_bar_" + i,
                    CubeListBuilder.create().texOffs(i * 6, 96).addBox(grilleXs[i], -2.55F, -5.32F, 0.42F, 2.15F, 0.55F),
                    PartPose.ZERO);
        }
        head.addOrReplaceChild("mouth_upper_lip",
                CubeListBuilder.create().texOffs(36, 96).addBox(-2.8F, -2.85F, -5.38F, 5.6F, 0.55F, 0.65F),
                PartPose.ZERO);

        // 8. Серебряные швы и латунные заклёпки
        head.addOrReplaceChild("stitch_forehead_1",
                CubeListBuilder.create().texOffs(56, 96).addBox(-1.6F, -7.8F, -5.35F, 3.2F, 0.35F, 0.35F),
                PartPose.rotation(0.0F, 0.0F, 0.12F));
        head.addOrReplaceChild("stitch_forehead_2",
                CubeListBuilder.create().texOffs(56, 102).addBox(-1.4F, -6.9F, -5.35F, 2.8F, 0.35F, 0.35F),
                PartPose.rotation(0.0F, 0.0F, -0.10F));
        head.addOrReplaceChild("rivet_temple_right",
                CubeListBuilder.create().texOffs(40, 48).addBox(-4.35F, -7.2F, -4.95F, 0.65F, 0.65F, 0.5F),
                PartPose.ZERO);
        head.addOrReplaceChild("rivet_temple_left",
                CubeListBuilder.create().texOffs(46, 48).addBox(3.7F, -7.2F, -4.95F, 0.65F, 0.65F, 0.5F),
                PartPose.ZERO);
        head.addOrReplaceChild("rivet_chin_right",
                CubeListBuilder.create().texOffs(40, 56).addBox(-2.95F, -0.35F, -5.42F, 0.55F, 0.55F, 0.4F),
                PartPose.ZERO);
        head.addOrReplaceChild("rivet_chin_left",
                CubeListBuilder.create().texOffs(46, 56).addBox(2.4F, -0.35F, -5.42F, 0.55F, 0.55F, 0.4F),
                PartPose.ZERO);

        return LayerDefinition.create(mesh, 128, 128);
    }

    public void renderMaskOnly(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay) {
        this.head.setPos(0.0F, 0.0F, 0.0F);
        this.head.setRotation(0.0F, 0.0F, 0.0F);
        this.head.render(poseStack, buffer, packedLight, packedOverlay, 1.0F, 1.0F, 1.0F, 1.0F);
    }
}
