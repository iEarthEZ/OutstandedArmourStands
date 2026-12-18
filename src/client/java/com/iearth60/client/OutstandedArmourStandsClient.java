package com.iearth60.client;

import net.fabricmc.api.ClientModInitializer;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.renderer.entity.ArmorStandRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.EntityHitResult;

import org.lwjgl.glfw.GLFW;

public final class OutstandedArmourStandsClient implements ClientModInitializer {

	private static KeyMapping OPEN_EDITOR_KEY;

	@Override
	public void onInitializeClient() {

		registerDyeRenderer();

		registerEditorKey();

		registerEditorInput();
	}

	private void registerDyeRenderer() {

		LivingEntityFeatureRendererRegistrationCallback.EVENT.register(
				(entityType, entityRenderer, registrationHelper, context) -> {

					if (entityType == EntityType.ARMOR_STAND
							&& entityRenderer instanceof ArmorStandRenderer armorStandRenderer) {

						registrationHelper.register(
								new ArmorStandAccentLayer(armorStandRenderer)
						);
					}
				}
		);
	}

	private void registerEditorKey() {

		OPEN_EDITOR_KEY = KeyBindingHelper.registerKeyBinding(
				new KeyMapping(
						"key.outstanded-armour-stands.open_editor",
						InputConstants.Type.KEYSYM,
						GLFW.GLFW_KEY_K,
						"key.categories.outstanded-armour-stands"
				)
		);
	}

	private void registerEditorInput() {

		ClientTickEvents.END_CLIENT_TICK.register(client -> {

			while (OPEN_EDITOR_KEY.consumeClick()) {

				if (client.player == null || client.level == null) {
					continue;
				}

				if (client.screen != null) {
					continue;
				}

				if (client.hitResult instanceof EntityHitResult hitResult
						&& hitResult.getEntity() instanceof ArmorStand stand) {

					ArmorStandEditorScreen.open(stand);

				} else {

					client.player.displayClientMessage(
							Component.literal(
									"Look at an armour stand to edit its rotations."
							),
							true
					);
				}
			}
		});
	}
}
