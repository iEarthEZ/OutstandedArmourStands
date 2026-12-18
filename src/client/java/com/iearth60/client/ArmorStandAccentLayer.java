package com.iearth60.client;

import com.iearth60.ArmorStandDyeFeature;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.ArmorStandArmorModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.DyeColor;

public final class ArmorStandAccentLayer extends RenderLayer<ArmorStand, ArmorStandArmorModel> {

    public ArmorStandAccentLayer(RenderLayerParent<ArmorStand, ArmorStandArmorModel> parent)
    {
        super(parent);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, ArmorStand stand, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch)
    {
        int dyeId = stand.getAttachedOrElse(ArmorStandDyeFeature.DYE_COLOR, -1);

        if (dyeId < 0 || dyeId >= DyeColor.values().length) {
            return;
        }

        DyeColor dyeColor = DyeColor.byId(dyeId);

        int tint = 0xFF000000 | (dyeColor.getTextureDiffuseColor() & 0x00FFFFFF);

        renderColoredCutoutModel(getParentModel(), getTextureLocation(stand), poseStack, buffer, packedLight, stand, tint);
    }
}
