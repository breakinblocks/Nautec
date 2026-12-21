package com.breakinblocks.nautec.content.distributor;

import com.breakinblocks.nautec.Nautec;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@EventBusSubscriber(modid = Nautec.MODID)
public final class DistributorLinking {
    private static final long TIMEOUT = 20L * 60;
    private static final Map<UUID, Pending> PENDING = new HashMap<>();
    private static final Map<UUID, Pending> CLIENT_PENDING = new HashMap<>();

    private record Pending(GlobalPos distributor, long expires) {
    }

    private DistributorLinking() {
    }

    public static boolean toggle(ServerPlayer player, BlockPos distributor) {
        GlobalPos target = GlobalPos.of(player.level().dimension(), distributor);
        Pending current = PENDING.get(player.getUUID());
        if (current != null && current.distributor().equals(target)) {
            PENDING.remove(player.getUUID());
            player.displayClientMessage(Component.translatable("nautec.distributor.link.stopped").withStyle(ChatFormatting.GRAY), true);
            return false;
        }
        PENDING.put(player.getUUID(), new Pending(target, player.level().getGameTime() + TIMEOUT));
        return true;
    }

    public static void toggleClient(Player player, BlockPos distributor) {
        GlobalPos target = GlobalPos.of(player.level().dimension(), distributor);
        Pending current = CLIENT_PENDING.get(player.getUUID());
        if (current != null && current.distributor().equals(target)) {
            CLIENT_PENDING.remove(player.getUUID());
        } else {
            CLIENT_PENDING.put(player.getUUID(), new Pending(target, player.level().getGameTime() + TIMEOUT));
        }
    }

    public static @Nullable GlobalPos clientPending(Player player) {
        Pending pending = CLIENT_PENDING.get(player.getUUID());
        if (pending == null || pending.expires() < player.level().getGameTime()
                || !pending.distributor().dimension().equals(player.level().dimension())) {
            CLIENT_PENDING.remove(player.getUUID());
            return null;
        }
        return pending.distributor();
    }

    public static @Nullable GlobalPos pending(ServerPlayer player) {
        Pending pending = PENDING.get(player.getUUID());
        if (pending == null || pending.expires() < player.level().getGameTime()) {
            PENDING.remove(player.getUUID());
            return null;
        }
        return pending.distributor();
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        Player eventPlayer = event.getEntity();
        if (event.getHand() != InteractionHand.MAIN_HAND) {
            return;
        }
        if (!eventPlayer.getMainHandItem().is(Tags.Items.TOOLS_WRENCH)) {
            return;
        }
        if (event.getLevel().getBlockEntity(event.getPos()) instanceof LinkHost) {
            if (event.getLevel().isClientSide()) {
                toggleClient(eventPlayer, event.getPos());
            } else if (eventPlayer instanceof ServerPlayer serverPlayer) {
                toggle(serverPlayer, event.getPos());
            }
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
            return;
        }
        if (event.getLevel().isClientSide()) {
            GlobalPos host = clientPending(eventPlayer);
            if (host != null && !host.pos().equals(event.getPos())) {
                CLIENT_PENDING.put(eventPlayer.getUUID(), new Pending(host, eventPlayer.level().getGameTime() + TIMEOUT));
                event.setCanceled(true);
                event.setCancellationResult(InteractionResult.SUCCESS);
            }
            return;
        }
        if (!(eventPlayer instanceof ServerPlayer player)) {
            return;
        }
        GlobalPos source = pending(player);
        if (source == null || source.pos().equals(event.getPos())) {
            return;
        }
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        ServerLevel level = player.serverLevel();
        if (!source.dimension().equals(level.dimension())) {
            player.displayClientMessage(Component.translatable("nautec.distributor.link.other_dimension").withStyle(ChatFormatting.RED), true);
            return;
        }
        if (!(level.getBlockEntity(source.pos()) instanceof LinkHost distributor)) {
            PENDING.remove(player.getUUID());
            player.displayClientMessage(Component.translatable("nautec.distributor.link.missing").withStyle(ChatFormatting.RED), true);
            return;
        }
        Component name = level.getBlockState(event.getPos()).getBlock().getName();
        LinkHost.LinkResult result = distributor.toggle(event.getPos(), event.getFace() == null ? Direction.UP : event.getFace());
        switch (result) {
            case LINKED -> {
                player.displayClientMessage(Component.translatable("nautec.distributor.link.linked", name).withStyle(ChatFormatting.AQUA), true);
                level.playSound(null, event.getPos(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.8F, 1.4F);
            }
            case UNLINKED -> {
                player.displayClientMessage(Component.translatable("nautec.distributor.link.unlinked", name).withStyle(ChatFormatting.GRAY), true);
                level.playSound(null, event.getPos(), SoundEvents.AMETHYST_BLOCK_HIT, SoundSource.BLOCKS, 0.8F, 0.8F);
            }
            case TOO_FAR -> player.displayClientMessage(Component.translatable("nautec.distributor.link.too_far", distributor.linkRange())
                    .withStyle(ChatFormatting.RED), true);
            case FULL -> player.displayClientMessage(Component.translatable("nautec.distributor.link.full", distributor.linkLimit())
                    .withStyle(ChatFormatting.RED), true);
            case INVALID -> player.displayClientMessage(Component.translatable("nautec.distributor.link.invalid", name)
                    .withStyle(ChatFormatting.RED), true);
            case SELF -> {
            }
        }
        PENDING.put(player.getUUID(), new Pending(source, level.getGameTime() + TIMEOUT));
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        PENDING.clear();
    }
}
