package com.breakinblocks.nautec.network;

import com.breakinblocks.nautec.Nautec;
import com.breakinblocks.nautec.content.experience.ExperienceMath;
import com.breakinblocks.nautec.content.menus.ExperienceDistributorMenu;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ExperienceDistributorActionPayload(int containerId, int action, int value) implements CustomPacketPayload {
    public static final Type<ExperienceDistributorActionPayload> TYPE = new Type<>(Nautec.rl("experience_distributor_action"));

    public static final int UNLINK = 10;

    public static final StreamCodec<RegistryFriendlyByteBuf, ExperienceDistributorActionPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, ExperienceDistributorActionPayload::containerId,
            ByteBufCodecs.VAR_INT, ExperienceDistributorActionPayload::action,
            ByteBufCodecs.VAR_INT, ExperienceDistributorActionPayload::value,
            ExperienceDistributorActionPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ExperienceDistributorActionPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)
                    || !(player.containerMenu instanceof ExperienceDistributorMenu menu)
                    || menu.containerId != payload.containerId()
                    || !menu.stillValid(player)) {
                return;
            }
            if (payload.action() == UNLINK) {
                menu.blockEntity.unlink(payload.value());
            } else if (payload.action() >= ExperienceMath.RETRIEVE && payload.action() <= ExperienceMath.SET_LEVEL) {
                menu.blockEntity.apply(player, payload.action(), payload.value());
            }
            menu.sync();
        });
    }
}
