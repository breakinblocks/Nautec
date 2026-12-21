package com.breakinblocks.nautec.network;

import com.breakinblocks.nautec.Nautec;
import com.breakinblocks.nautec.content.experience.ExperienceDistributorBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ExperiencePoolRequestPayload(BlockPos pos) implements CustomPacketPayload {
    public static final Type<ExperiencePoolRequestPayload> TYPE = new Type<>(Nautec.rl("experience_pool_request"));

    private static final double REACH = 160.0;

    public static final StreamCodec<RegistryFriendlyByteBuf, ExperiencePoolRequestPayload> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, ExperiencePoolRequestPayload::pos,
            ExperiencePoolRequestPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ExperiencePoolRequestPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)
                    || !(player.level() instanceof ServerLevel level)
                    || !ServerPacketGuards.allow(player, "experience_pool_request", 10)
                    || !level.isLoaded(payload.pos())
                    || player.distanceToSqr(Vec3.atCenterOf(payload.pos())) > REACH * REACH
                    || !(level.getBlockEntity(payload.pos()) instanceof ExperienceDistributorBlockEntity distributor)) {
                return;
            }
            PacketDistributor.sendToPlayer(player, new ExperiencePoolSyncPayload(payload.pos(), distributor.snapshot(level)));
        });
    }
}
