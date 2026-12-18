package com.iearth60;

import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;

@SuppressWarnings("UnstableApiUsage")
public class ArmorStandDyeFeature {

    public  static final AttachmentType<Integer> DYE_COLOR = AttachmentRegistry.create(
            OutstandedArmourStands.id("armor_stand_accent_color"),
            builder -> builder
                    .persistent(Codec.INT)
                    .syncWith(ByteBufCodecs.VAR_INT, AttachmentSyncPredicate.all())
    );

    private ArmorStandDyeFeature() { }

    public static void register() {
        UseEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> {
            if(!(entity instanceof ArmorStand stand)) {
                return InteractionResult.PASS;
            }

            if(player.isSpectator()) {
                return InteractionResult.PASS;
            }

            ItemStack heldItem = player.getItemInHand(hand);
            if(!(heldItem.getItem() instanceof DyeItem dyeItem)) {
                return InteractionResult.PASS;
            }

            DyeColor dyeColor = dyeItem.getDyeColor();

            if(level.isClientSide())
            {
                return InteractionResult.SUCCESS;
            }

            int currentColor = stand.getAttachedOrElse(DYE_COLOR, -1);
            if (currentColor == dyeColor.getId()) {
                player.displayClientMessage(
                        Component.literal("This armor stand already has a ")
                                .withStyle(ChatFormatting.GRAY)
                                .append(Component.translatable("color.minecraft." + dyeColor.getName())
                                    .withStyle(ChatFormatting.YELLOW))
                        .append(Component.literal(" accent.").withStyle(ChatFormatting.GRAY)),
                    true
                );
                return InteractionResult.SUCCESS;
            }

            stand.setAttached(DYE_COLOR, dyeColor.getId());

            if (!player.getAbilities().instabuild)
            {
                heldItem.shrink(1);
            }

            level.playSound(
                    null,
                    stand.blockPosition(),
                    SoundEvents.ARMOR_STAND_HIT,
                    SoundSource.PLAYERS,
                    0.75F,
                    1.15F
            );

            player.displayClientMessage(
                    Component.literal("Armor stand accent: ")
                            .withStyle(ChatFormatting.GRAY)
                            .append(Component.translatable("color.minecraft." + dyeColor.getName())
                                    .withStyle(ChatFormatting.YELLOW)),
                    true
            );

            return InteractionResult.SUCCESS;
        });
    }
}
