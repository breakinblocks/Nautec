package com.breakinblocks.nautec.network;

import com.breakinblocks.nautec.Nautec;
import com.breakinblocks.nautec.content.experience.ExperienceDistributorBlockEntity;
import com.breakinblocks.nautec.content.experience.ExperiencePoolView;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ExperiencePoolSyncPayload(BlockPos pos, ExperiencePoolView view) implements CustomPacketPayload {
    public static final Type<ExperiencePoolSyncPayload> TYPE = new Type<>(Nautec.rl("experience_pool_sync"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ExperiencePoolSyncPayload> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, ExperiencePoolSyncPayload::pos,
            ExperiencePoolView.STREAM_CODEC, ExperiencePoolSyncPayload::view,
            ExperiencePoolSyncPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ExperiencePoolSyncPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player().level().getBlockEntity(payload.pos()) instanceof ExperienceDistributorBlockEntity distributor) {
                distributor.setView(payload.view());
            }
        });
    }
}
