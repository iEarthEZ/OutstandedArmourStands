package com.iearth60;

import net.fabricmc.fabric.api.event.player.AttackEntityCallback;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Player;
import net.minecraft.network.chat.Component;

public final class ArmorStandLoadoutFeature {

    private static final EquipmentSlot[] EQUIPMENT_SLOTS = {
            EquipmentSlot.HEAD,
            EquipmentSlot.CHEST,
            EquipmentSlot.LEGS,
            EquipmentSlot.FEET,
            EquipmentSlot.MAINHAND,
            EquipmentSlot.OFFHAND
    };

    private ArmorStandLoadoutFeature() {}

    public static void register() {
        AttackEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> {
            if (!(entity instanceof ArmorStand stand)) {
                return InteractionResult.PASS;
            }

            if (!player.isShiftKeyDown()) {
                return InteractionResult.PASS;
            }

            if (player.isSpectator()) {
                return InteractionResult.PASS;
            }

            if (hand != InteractionHand.MAIN_HAND) {
                return InteractionResult.PASS;
            }

            if (level.isClientSide()) {
                return InteractionResult.SUCCESS;
            }

            boolean hasEquipment = false;

            for (EquipmentSlot slot : EQUIPMENT_SLOTS) {

                ItemStack playerItem = player.getItemBySlot(slot).copy();
                ItemStack standItem = stand.getItemBySlot(slot).copy();

                if (!playerItem.isEmpty() || !standItem.isEmpty()) {
                    hasEquipment = true;
                }

                stand.setItemSlot(slot, playerItem);
                player.setItemSlot(slot, standItem);
            }

            if (hasEquipment) {
                player.sendSystemMessage(Component.literal(
                        "Loadout swapped successfully!"
                ));

            } else {
                player.sendSystemMessage(Component.literal(
                        "There is nothing to swap!"
                ));
            }
            return InteractionResult.SUCCESS;
        });
    }
}
