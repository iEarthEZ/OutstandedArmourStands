package com.iearth60.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.renderer.entity.ArmorStandRenderer;
import net.minecraft.world.entity.EntityType;

public final class OutstandedArmourStandsClient implements ClientModInitializer {

	@Override
	public void onInitializeClient() {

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
}
