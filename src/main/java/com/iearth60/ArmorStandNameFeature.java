package com.iearth60;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

public final class ArmorStandNameFeature {

    private ArmorStandNameFeature() {
    }

    public static void register() {
        ServerEntityEvents.ENTITY_LOAD.register((entity, world) -> {

            if (entity instanceof ArmorStand stand) {
                if (stand.getCustomName() != null) {
                    stand.setCustomNameVisible(true);
                }
            }
        });

        UseEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> {
            if (!(entity instanceof ArmorStand stand)) {
                return InteractionResult.PASS;
            }

            if (player.isSpectator()) {
                return InteractionResult.PASS;
            }

            ItemStack heldItem = player.getItemInHand(hand);

            if (!heldItem.is(Items.NAME_TAG)) {
                return InteractionResult.PASS;
            }

            Component customName = heldItem.get(DataComponents.CUSTOM_NAME);

            if (customName == null) {
                return InteractionResult.PASS;
            }

            if (!level.isClientSide()) {

                stand.setCustomName(customName);
                stand.setCustomNameVisible(true);

                level.playSound(
                        null,
                        stand.blockPosition(),
                        SoundEvents.UI_BUTTON_CLICK.value(),
                        SoundSource.PLAYERS,
                        0.7F,
                        1.1F
                );

                if (!player.getAbilities().instabuild) {
                    heldItem.shrink(1);
                }
            }

            return InteractionResult.SUCCESS;
        });
    }
}
