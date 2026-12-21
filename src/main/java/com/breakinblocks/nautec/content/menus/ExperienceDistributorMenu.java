package com.breakinblocks.nautec.content.menus;

import com.breakinblocks.nautec.api.menu.NTAbstractContainerMenu;
import com.breakinblocks.nautec.content.experience.ExperienceDistributorBlockEntity;
import com.breakinblocks.nautec.content.experience.ExperiencePoolView;
import com.breakinblocks.nautec.network.ExperiencePoolSyncPayload;
import com.breakinblocks.nautec.registries.NTMenuTypes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class ExperienceDistributorMenu extends NTAbstractContainerMenu<ExperienceDistributorBlockEntity> {
    private static final int SYNC_INTERVAL = 10;

    private int ticks;
    private @Nullable ExperiencePoolView sent;

    public ExperienceDistributorMenu(int containerId, Inventory inv, FriendlyByteBuf extraData) {
        this(containerId, inv, (ExperienceDistributorBlockEntity) inv.player.level().getBlockEntity(extraData.readBlockPos()));
    }

    public ExperienceDistributorMenu(int containerId, @NotNull Inventory inv, @NotNull ExperienceDistributorBlockEntity blockEntity) {
        super(NTMenuTypes.EXPERIENCE_DISTRIBUTOR.get(), containerId, inv, blockEntity);
    }

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();
        if (ticks++ % SYNC_INTERVAL == 0) {
            sync();
        }
    }

    public void sync() {
        if (!(inv.player instanceof ServerPlayer player) || !(player.level() instanceof ServerLevel level)) {
            return;
        }
        ExperiencePoolView view = blockEntity.snapshot(level);
        if (sent == null || !sent.sameAs(view)) {
            sent = view;
            PacketDistributor.sendToPlayer(player, new ExperiencePoolSyncPayload(blockEntity.getBlockPos(), view));
        }
    }

    @Override
    protected int getMergeableSlotCount() {
        return 0;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }
}
