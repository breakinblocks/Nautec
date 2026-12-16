package com.breakinblocks.nautec.api.blockentities;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public abstract class LaserRelayBlockEntity extends LaserBlockEntity {
    private long lastRelayTick = Long.MIN_VALUE;

    protected LaserRelayBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void commonTick() {
        // Extra ticks would consume the next input early or overwrite the downstream beam with zero.
        if (!level.isClientSide()) {
            long gameTime = level.getGameTime();
            if (lastRelayTick == gameTime) {
                return;
            }
            lastRelayTick = gameTime;
        }

        super.commonTick();
        transmitPower(getPower());
        onRelayTick();
    }

    protected void onRelayTick() {
    }
}
