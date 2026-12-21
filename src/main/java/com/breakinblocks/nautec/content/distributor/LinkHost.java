package com.breakinblocks.nautec.content.distributor;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

import java.util.List;

public interface LinkHost {
    enum LinkResult {
        LINKED,
        UNLINKED,
        TOO_FAR,
        FULL,
        SELF,
        INVALID
    }

    LinkResult toggle(BlockPos pos, Direction face);

    int linkRange();

    int linkLimit();

    List<BlockPos> linkedPositions();

    default String linkHint() {
        return "nautec.distributor.link.hint";
    }
}
