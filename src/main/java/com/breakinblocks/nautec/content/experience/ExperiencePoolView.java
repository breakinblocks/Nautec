package com.breakinblocks.nautec.content.experience;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

import java.util.Arrays;

public record ExperiencePoolView(int ratio, long stored, long room, long[] amounts, byte[] states) {
    public static final byte ONLINE = 0;
    public static final byte UNLOADED = 1;
    public static final byte MISSING = 2;
    public static final byte TABLE = 3;
    public static final int MAX_LINKS = 64;

    public static final ExperiencePoolView EMPTY = new ExperiencePoolView(20, 0, 0, new long[0], new byte[0]);

    public static final StreamCodec<FriendlyByteBuf, ExperiencePoolView> STREAM_CODEC = StreamCodec.of(ExperiencePoolView::write, ExperiencePoolView::read);

    private static void write(FriendlyByteBuf buf, ExperiencePoolView view) {
        buf.writeVarInt(view.ratio);
        buf.writeVarLong(view.stored);
        buf.writeVarLong(view.room);
        buf.writeVarInt(view.amounts.length);
        for (int i = 0; i < view.amounts.length; i++) {
            buf.writeVarLong(view.amounts[i]);
            buf.writeByte(view.states[i]);
        }
    }

    private static ExperiencePoolView read(FriendlyByteBuf buf) {
        int ratio = Math.max(1, buf.readVarInt());
        long stored = buf.readVarLong();
        long room = buf.readVarLong();
        int count = Math.clamp(buf.readVarInt(), 0, MAX_LINKS);
        long[] amounts = new long[count];
        byte[] states = new byte[count];
        for (int i = 0; i < count; i++) {
            amounts[i] = buf.readVarLong();
            states[i] = buf.readByte();
        }
        return new ExperiencePoolView(ratio, stored, room, amounts, states);
    }

    public long storedPoints() {
        return stored / ratio;
    }

    public long roomPoints() {
        return room / ratio;
    }

    public long amount(int index) {
        return index >= 0 && index < amounts.length ? amounts[index] : 0;
    }

    public byte state(int index) {
        return index >= 0 && index < states.length ? states[index] : MISSING;
    }

    public boolean sameAs(ExperiencePoolView other) {
        return ratio == other.ratio && stored == other.stored && room == other.room
                && Arrays.equals(amounts, other.amounts) && Arrays.equals(states, other.states);
    }
}
