package com.iearth60;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;

import net.minecraft.core.Rotations;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;

public final class ArmorStandPoses {

    private static final Map<UUID, Integer> LAST_REDSTONE_POWER = new HashMap<>();

    private record Pose(
            String name,
            Rotations head,
            Rotations body,
            Rotations leftArm,
            Rotations rightArm,
            Rotations leftLeg,
            Rotations rightLeg
    ) {}

    private static Rotations r(float x, float y, float z) {
        return new Rotations(x, y, z);
    }

    private static Pose pose(
            String name,
            Rotations head,
            Rotations body,
            Rotations leftArm,
            Rotations rightArm,
            Rotations leftLeg,
            Rotations rightLeg
    ) {
        return new Pose(name, head, body, leftArm, rightArm, leftLeg, rightLeg);
    }

    private static final List<Pose> POSES = List.of(

            pose("Default",
                    r(0, 0, 0),
                    r(0, 0, 0),
                    r(-10, 0, -10),
                    r(-15, 0, 10),
                    r(-1, 0, -1),
                    r(1, 0, 1)),

            pose("No Pose",
                    r(0, 0, 0),
                    r(0, 0, 0),
                    r(0, 0, 0),
                    r(0, 0, 0),
                    r(0, 0, 0),
                    r(0, 0, 0)),

            pose("Solemn",
                    r(15, 0, 0),
                    r(0, 0, 2),
                    r(-30, 15, 15),
                    r(-60, -20, -10),
                    r(-1, 0, -1),
                    r(1, 0, 1)),

            pose("Athena",
                    r(-5, 0, 0),
                    r(0, 0, 2),
                    r(10, 0, -5),
                    r(-60, 20, -10),
                    r(-3, -3, -3),
                    r(3, 3, 3)),

            pose("Brandish",
                    r(-15, 0, 0),
                    r(0, 0, -2),
                    r(20, 0, -10),
                    r(-110, 50, 0),
                    r(5, -3, -3),
                    r(-5, 3, 3)),

            pose("Honor",
                    r(-15, 0, 0),
                    r(0, 0, 0),
                    r(-110, 35, 0),
                    r(-110, -35, 0),
                    r(5, -3, -3),
                    r(-5, 3, 3)),

            pose("Entertain",
                    r(-15, 0, 0),
                    r(0, 0, 0),
                    r(-110, -35, 0),
                    r(-110, 35, 0),
                    r(5, -3, -3),
                    r(-5, 3, 3)),

            pose("Salute",
                    r(0, 0, 0),
                    r(0, 0, 0),
                    r(10, 0, -5),
                    r(-70, -40, 0),
                    r(-1, 0, -1),
                    r(1, 0, 1)),

            pose("Riposte",
                    r(16, 20, 0),
                    r(0, 0, 0),
                    r(4, 8, 237),
                    r(246, 0, 89),
                    r(-14, -18, -16),
                    r(8, 20, 4)),

            pose("Zombie",
                    r(-10, 0, -5),
                    r(0, 0, 0),
                    r(-105, 0, 0),
                    r(-100, 0, 0),
                    r(7, 0, 0),
                    r(-46, 0, 0)),

            pose("CanCan A",
                    r(-5, 18, 0),
                    r(0, 22, 0),
                    r(8, 0, -114),
                    r(0, 84, 111),
                    r(-111, 55, 0),
                    r(0, 23, -13)),

            pose("CanCan B",
                    r(-10, -20, 0),
                    r(0, -18, 0),
                    r(0, 0, -112),
                    r(8, 90, 111),
                    r(0, 0, 13),
                    r(-119, -42, 0)),

            pose("Hero",
                    r(-4, 67, 0),
                    r(0, 8, 0),
                    r(16, 32, -8),
                    r(-99, 63, 0),
                    r(0, -75, -8),
                    r(4, 63, 8))
    );

    private ArmorStandPoses() {
    }

    public static void register() {
        ServerEntityEvents.ENTITY_LOAD.register((entity, world) -> {
            if (entity instanceof ArmorStand stand) {
                stand.setShowArms(true);
            }
        });

        ServerEntityEvents.ENTITY_UNLOAD.register((entity, world) -> {
            if (entity instanceof ArmorStand stand) {
                LAST_REDSTONE_POWER.remove(stand.getUUID());
            }

        });

        UseEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> {

            if (!(entity instanceof ArmorStand stand)) {
                return InteractionResult.PASS;
            }

            if (hand != InteractionHand.MAIN_HAND) {
                return InteractionResult.PASS;
            }

            if (!player.isShiftKeyDown() || player.isSpectator()) {
                return InteractionResult.PASS;
            }

            if (!level.isClientSide()) {
                stand.setShowArms(true);
                int currentPose = findCurrentPose(stand);
                int nextPose = (currentPose + 1) % POSES.size();
                applyPose(stand, POSES.get(nextPose));
            }

            return InteractionResult.SUCCESS;
        });

        ServerTickEvents.END_WORLD_TICK.register(world -> {

            for (Entity entity : world.getAllEntities()) {

                if (!(entity instanceof ArmorStand stand)) {
                    continue;
                }

                UUID id = stand.getUUID();

                int power = world.getBestNeighborSignal(stand.blockPosition());

                Integer previousPower = LAST_REDSTONE_POWER.put(id, power);

                if (previousPower == null) {
                    if (power > 0) {
                        int index = poseIndexForPower(power);
                        applyPose(stand, POSES.get(index));
                    }

                    continue;
                }

                if (previousPower != power) {
                    int index = poseIndexForPower(power);
                    applyPose(stand, POSES.get(index));
                }
            }
        });

    }

    private static int poseIndexForPower(int power) {
        if (power <= 1) {
            return 0;
        }

        return Math.min(power - 1, POSES.size() - 1);
    }

    private static void applyPose(ArmorStand stand, Pose pose) {

        stand.setHeadPose(pose.head());
        stand.setBodyPose(pose.body());

        stand.setLeftArmPose(pose.leftArm());
        stand.setRightArmPose(pose.rightArm());

        stand.setLeftLegPose(pose.leftLeg());
        stand.setRightLegPose(pose.rightLeg());
    }

    private static int findCurrentPose(ArmorStand stand) {
        for (int i = 0; i < POSES.size(); i++) {
            Pose pose = POSES.get(i);
            if (
                    same(stand.getHeadPose(), pose.head()) &&
                            same(stand.getBodyPose(), pose.body()) &&
                            same(stand.getLeftArmPose(), pose.leftArm()) &&
                            same(stand.getRightArmPose(), pose.rightArm()) &&
                            same(stand.getLeftLegPose(), pose.leftLeg()) &&
                            same(stand.getRightLegPose(), pose.rightLeg())
            ) {
                return i;
            }

        }

        return -1;
    }

    private static boolean same(Rotations a, Rotations b) {

        return
                Math.abs(a.getX() - b.getX()) < 0.05f &&
                        Math.abs(a.getY() - b.getY()) < 0.05f &&
                        Math.abs(a.getZ() - b.getZ()) < 0.05f;
    }
}
