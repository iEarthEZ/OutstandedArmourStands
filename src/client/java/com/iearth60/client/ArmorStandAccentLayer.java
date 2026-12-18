package com.iearth60.client;

import com.iearth60.ArmorStandDyeFeature;
import com.iearth60.OutstandedArmourStands;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.ArmorStandArmorModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.DyeColor;

public final class ArmorStandAccentLayer extends RenderLayer<ArmorStand, ArmorStandArmorModel>
{
    private static final ResourceLocation ACCENT_TEXTURE = OutstandedArmourStands.id("textures/misc/solid_white.png");

    private static final ModelPart CHEST_BAND = createBand("chest_band", -4.08F, 3.35F, -2.08F, 8.16F, 0.95F, 4.16F);

    private static final ModelPart RIGHT_WRIST_BAND = createBand("right_wrist_band", -1.12F, 8.55F, -1.12F, 2.24F, 0.85F, 2.24F);

    private static final ModelPart LEFT_WRIST_BAND = createBand("left_wrist_band", -1.12F, 8.55F, -1.12F, 2.24F, 0.85F, 2.24F);

    private static final ModelPart RIGHT_ANKLE_BAND = createBand("right_ankle_band", -1.12F, 9.65F, -1.12F, 2.24F, 0.9F, 2.24F);

    private static final ModelPart LEFT_ANKLE_BAND = createBand("left_ankle_band", -1.12F, 9.65F, -1.12F, 2.24F, 0.9F, 2.24F);

    public ArmorStandAccentLayer(RenderLayerParent<ArmorStand, ArmorStandArmorModel> context) {
        super(context);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, ArmorStand stand, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        int dyeId = stand.getAttachedOrElse(ArmorStandDyeFeature.DYE_COLOR, -1);
        if (dyeId < 0) {
            return;
        }

        int rgb = DyeColor.byId(dyeId).getFireworkColor();
        int argb = 0xFF000000 | (rgb & 0x00FFFFFF);
        VertexConsumer vertices = buffer.getBuffer(RenderType.entityCutoutNoCull(ACCENT_TEXTURE));

        ArmorStandArmorModel model = getParentModel();

        if (stand.getItemBySlot(EquipmentSlot.CHEST).isEmpty()) {
            renderOnPart(model.body, CHEST_BAND, poseStack, vertices, packedLight, argb);
            renderOnPart(model.rightArm, RIGHT_WRIST_BAND, poseStack, vertices, packedLight, argb);
            renderOnPart(model.leftArm, LEFT_WRIST_BAND, poseStack, vertices, packedLight, argb);
        }

        if (stand.getItemBySlot(EquipmentSlot.LEGS).isEmpty() && stand.getItemBySlot(EquipmentSlot.FEET).isEmpty()) {
            renderOnPart(model.rightLeg, RIGHT_ANKLE_BAND, poseStack, vertices, packedLight, argb);
            renderOnPart(model.leftLeg, LEFT_ANKLE_BAND, poseStack, vertices, packedLight, argb);
        }
    }

    private static void renderOnPart(ModelPart parent, ModelPart accent, PoseStack poseStack, VertexConsumer vertices, int packedLight, int color) {
        if(!parent.visible)
        {
            return;
        }

        poseStack.pushPose();
        parent.translateAndRotate(poseStack);
        accent.render(poseStack, vertices, packedLight, OverlayTexture.NO_OVERLAY, color);
        poseStack.popPose();
    }

    private static ModelPart createBand(String name, float x, float y, float z, float width, float height, float depth) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild(
                name,
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(x, y, z, width, height, depth),
                net.minecraft.client.model.geom.PartPose.ZERO
        );

        return LayerDefinition.create(mesh, 16, 16).bakeRoot().getChild(name);
    }
}
