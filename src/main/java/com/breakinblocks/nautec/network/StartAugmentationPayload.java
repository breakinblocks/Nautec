package com.breakinblocks.nautec.network;

import net.minecraft.world.phys.Vec3;
import com.breakinblocks.nautec.Nautec;
import com.breakinblocks.nautec.api.augments.AugmentSlot;
import com.breakinblocks.nautec.content.blockentities.multiblock.controller.AugmentationStationBlockEntity;
import com.breakinblocks.nautec.utils.codec.AugmentCodecs;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;


public record StartAugmentationPayload(BlockPos pos, AugmentSlot slot, boolean remove) implements CustomPacketPayload {
    public static final Type<StartAugmentationPayload> TYPE = new Type<>(Nautec.rl("start_augmentation_payload"));

    public static final StreamCodec<RegistryFriendlyByteBuf, StartAugmentationPayload> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC,
            StartAugmentationPayload::pos,
            AugmentCodecs.AUGMENT_SLOT_STREAM_CODEC,
            StartAugmentationPayload::slot,
            ByteBufCodecs.BOOL,
            StartAugmentationPayload::remove,
            StartAugmentationPayload::new
    );

    public StartAugmentationPayload(BlockPos pos, AugmentSlot slot) {
        this(pos, slot, false);
    }

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void startAugmentation(StartAugmentationPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            Level level = context.player().level();
            if (level.isClientSide() || !level.isLoaded(payload.pos())
                    || context.player().distanceToSqr(Vec3.atCenterOf(payload.pos())) > 16) {
                return;
            }
            BlockEntity be = level.getBlockEntity(payload.pos());
            if (be instanceof AugmentationStationBlockEntity asbe) {
                if (payload.remove()) {
                    asbe.startRemoval(context.player(), payload.slot());
                } else {
                    asbe.startAugmentation(context.player(), payload.slot());
                }
            }
        });
    }
}
