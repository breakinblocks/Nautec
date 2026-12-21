package com.breakinblocks.nautec.content.experience;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

public record ExperienceLink(BlockPos pos, Direction face, boolean table) {
    public static final Codec<ExperienceLink> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            BlockPos.CODEC.fieldOf("pos").forGetter(ExperienceLink::pos),
            Direction.CODEC.fieldOf("face").forGetter(ExperienceLink::face),
            Codec.BOOL.optionalFieldOf("table", false).forGetter(ExperienceLink::table)
    ).apply(instance, ExperienceLink::new));

    public ExperienceLink(BlockPos pos, Direction face) {
        this(pos, face, false);
    }

    public ExperienceLink {
        pos = pos.immutable();
    }
}
