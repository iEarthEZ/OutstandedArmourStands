package com.iearth60;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.decoration.ArmorStand;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class OutstandedArmourStands implements ModInitializer {

	public static final String MOD_ID = "outstanded-armour-stands";

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {

		ServerEntityEvents.ENTITY_LOAD.register((entity, world) -> {
			if (entity instanceof ArmorStand armorStand) {
				armorStand.setShowArms(true);
			}
		});

		ArmorStandNameFeature.register();
		ArmorStandLoadoutFeature.register();
		ArmorStandPoses.register();
		ArmorStandDyeFeature.register();

		ArmorStandRotationNetworking.register();
	}

	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}
}
