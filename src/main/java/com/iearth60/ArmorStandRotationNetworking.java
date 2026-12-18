package com.iearth60;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.core.Rotations;

public final class ArmorStandRotationNetworking {

    private static final float MIN_ANGLE = -180.0F;
    private static final float MAX_ANGLE = 180.0F;

    private ArmorStandRotationNetworking() {
    }

    public static void register() {

        PayloadTypeRegistry.playC2S().register(
                ApplyRotationsPayload.TYPE,
                ApplyRotationsPayload.STREAM_CODEC
        );

        ServerPlayNetworking.registerGlobalReceiver(
                ApplyRotationsPayload.TYPE,
                (payload, context) -> {

                    ServerPlayer player = context.player();

                    Entity entity = player.serverLevel().getEntity(
                            payload.entityId()
                    );

                    if (!(entity instanceof ArmorStand stand)) {
                        return;
                    }

                    if (!stand.isAlive() || player.isSpectator()) {
                        return;
                    }

                    if (player.distanceToSqr(stand) > 64.0) {
                        return;
                    }

                    if (!payload.isValid()) {
                        return;
                    }

                    stand.setHeadPose(payload.head().toRotations());
                    stand.setBodyPose(payload.body().toRotations());

                    stand.setLeftArmPose(payload.leftArm().toRotations());
                    stand.setRightArmPose(payload.rightArm().toRotations());

                    stand.setLeftLegPose(payload.leftLeg().toRotations());
                    stand.setRightLegPose(payload.rightLeg().toRotations());
                }
        );
    }

    public record Rotation(float x, float y, float z) {

        public static Rotation read(RegistryFriendlyByteBuf buffer) {
            return new Rotation(
                    buffer.readFloat(),
                    buffer.readFloat(),
                    buffer.readFloat()
            );
        }

        public void write(RegistryFriendlyByteBuf buffer) {
            buffer.writeFloat(x);
            buffer.writeFloat(y);
            buffer.writeFloat(z);
        }

        public boolean isValid() {
            return validAngle(x) && validAngle(y) && validAngle(z);
        }

        private static boolean validAngle(float angle) {
            return Float.isFinite(angle)
                    && angle >= MIN_ANGLE
                    && angle <= MAX_ANGLE;
        }

        public Rotations toRotations() {
            return new Rotations(x, y, z);
        }
    }

    public record ApplyRotationsPayload(
            int entityId,
            Rotation head,
            Rotation body,
            Rotation leftArm,
            Rotation rightArm,
            Rotation leftLeg,
            Rotation rightLeg
    ) implements CustomPacketPayload {

        public static final Type<ApplyRotationsPayload> TYPE =
                new Type<>(
                        OutstandedArmourStands.id("apply_armour_stand_rotations")
                );

        public static final StreamCodec<
                RegistryFriendlyByteBuf,
                ApplyRotationsPayload
                > STREAM_CODEC = StreamCodec.of(

                (buffer, payload) -> {

                    buffer.writeVarInt(payload.entityId());

                    payload.head().write(buffer);
                    payload.body().write(buffer);

                    payload.leftArm().write(buffer);
                    payload.rightArm().write(buffer);

                    payload.leftLeg().write(buffer);
                    payload.rightLeg().write(buffer);
                },

                buffer -> new ApplyRotationsPayload(
                        buffer.readVarInt(),

                        Rotation.read(buffer),
                        Rotation.read(buffer),

                        Rotation.read(buffer),
                        Rotation.read(buffer),

                        Rotation.read(buffer),
                        Rotation.read(buffer)
                )
        );

        public boolean isValid() {
            return head.isValid()
                    && body.isValid()
                    && leftArm.isValid()
                    && rightArm.isValid()
                    && leftLeg.isValid()
                    && rightLeg.isValid();
        }

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }
}
