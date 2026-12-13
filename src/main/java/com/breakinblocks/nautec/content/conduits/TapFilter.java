package com.breakinblocks.nautec.content.conduits;

import com.breakinblocks.nautec.NTConfig;
import com.breakinblocks.nautec.api.bacteria.Bacteria;
import com.breakinblocks.nautec.api.bacteria.BacteriaInstance;
import com.breakinblocks.nautec.capabilities.bacteria.DishPort;
import com.breakinblocks.nautec.content.bacteria.SimpleCollapsedStats;
import com.breakinblocks.nautec.utils.ItemTemplates;
import com.breakinblocks.nautec.utils.TemplateSanitizer;
import java.util.Arrays;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceKey;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import com.breakinblocks.nautec.utils.valueio.ValueInput;
import com.breakinblocks.nautec.utils.valueio.ValueOutput;
import net.neoforged.neoforge.fluids.FluidStack;
import com.breakinblocks.nautec.transfer.fluid.FluidResource;
import com.breakinblocks.nautec.transfer.item.ItemResource;

public final class TapFilter {
    public static final int ITEM_SLOTS = 27;
    public static final int BASIC_ITEM_SLOTS = 9;
    public static final int FLUID_SLOTS = 9;
    public static final int MATCH_LOOSE = 0;
    public static final int MATCH_EXACT = 1;
    public static final int MATCH_AT_LEAST = 2;
    public static final int STATS = 4;
    public static final int GROWTH = 0;
    public static final int RESISTANCE = 1;
    public static final int PRODUCTION = 2;
    public static final int LIFESPAN = 3;
    private static final String[] STAT_KEYS = {"growth", "resistance", "production", "lifespan"};

    private final ItemStack[] items = new ItemStack[ITEM_SLOTS];
    private final ItemResource[] exactResources = new ItemResource[ITEM_SLOTS];
    private final ResourceKey<Bacteria>[] strains = newStrainArray();
    private final float[] floors = new float[ITEM_SLOTS * STATS];
    private final FluidStack[] fluids = new FluidStack[FLUID_SLOTS];
    private final Fluid[] fluidTypes = new Fluid[FLUID_SLOTS];
    private int itemMask;
    private int dishMask;
    private int colonyMask;
    private int exactMask;
    private int atLeastMask;
    private int fluidMask;
    private boolean whitelist = true;

    @SuppressWarnings("unchecked")
    private static ResourceKey<Bacteria>[] newStrainArray() {
        return (ResourceKey<Bacteria>[]) new ResourceKey<?>[ITEM_SLOTS];
    }

    public TapFilter() {
        Arrays.fill(items, ItemStack.EMPTY);
        Arrays.fill(fluids, FluidStack.EMPTY);
    }

    public boolean whitelist() {
        return whitelist;
    }

    public void setWhitelist(boolean whitelist) {
        this.whitelist = whitelist;
    }

    public boolean isEmpty() {
        return itemMask == 0 && fluidMask == 0;
    }

    public boolean exact(int slot) {
        return (exactMask & (1 << slot)) != 0;
    }

    public void setExact(int slot, boolean exact) {
        exactMask = exact && !items[slot].isEmpty() ? exactMask | (1 << slot) : exactMask & ~(1 << slot);
        if (!exact) {
            atLeastMask &= ~(1 << slot);
        }
    }

    public boolean atLeast(int slot) {
        return (atLeastMask & (1 << slot)) != 0;
    }

    public boolean canMatchAtLeast(int slot) {
        return (colonyMask & (1 << slot)) != 0;
    }

    public int match(int slot) {
        return atLeast(slot) ? MATCH_AT_LEAST : exact(slot) ? MATCH_EXACT : MATCH_LOOSE;
    }

    public int nextMatch(int slot) {
        return switch (match(slot)) {
            case MATCH_LOOSE -> MATCH_EXACT;
            case MATCH_EXACT -> canMatchAtLeast(slot) ? MATCH_AT_LEAST : MATCH_LOOSE;
            default -> MATCH_LOOSE;
        };
    }

    public void setMatch(int slot, int match) {
        if (match == MATCH_AT_LEAST) {
            if (!canMatchAtLeast(slot) || atLeast(slot)) {
                return;
            }
            exactMask |= 1 << slot;
            atLeastMask |= 1 << slot;
            BacteriaInstance colony = DishPort.colonyOf(items[slot]);
            if (colony.isAnalyzed() && colony.getStats() instanceof SimpleCollapsedStats stats) {
                for (int stat = 0; stat < STATS; stat++) {
                    setFloor(slot, stat, statValue(stats, stat));
                }
            }
            return;
        }
        setExact(slot, match == MATCH_EXACT);
    }

    public float floor(int slot, int stat) {
        return floors[slot * STATS + stat];
    }

    public void setFloor(int slot, int stat, float value) {
        if (slot < 0 || slot >= ITEM_SLOTS || stat < 0 || stat >= STATS) {
            return;
        }
        float clamped = Float.isNaN(value) ? 0 : Math.clamp(value, 0, statCap(stat));
        floors[slot * STATS + stat] = stat == LIFESPAN ? Math.round(clamped) : clamped;
    }

    public static float statCap(int stat) {
        return switch (stat) {
            case GROWTH -> NTConfig.bacteriaGrowthRateCap;
            case RESISTANCE -> NTConfig.bacteriaMutationResistanceCap;
            case PRODUCTION -> NTConfig.bacteriaProductionRateCap;
            default -> NTConfig.bacteriaLifespanCap;
        };
    }

    public static float statValue(SimpleCollapsedStats stats, int stat) {
        return switch (stat) {
            case GROWTH -> stats.growthRate();
            case RESISTANCE -> stats.mutationResistance();
            case PRODUCTION -> stats.productionRate();
            default -> stats.lifespan();
        };
    }

    private boolean meetsFloors(int slot, ItemResource resource) {
        BacteriaInstance offered = DishPort.colonyOf(resource.toStack());
        if (offered.isEmpty() || !offered.isAnalyzed() || !offered.is(strains[slot])
                || !(offered.getStats() instanceof SimpleCollapsedStats stats)) {
            return false;
        }
        int base = slot * STATS;
        for (int stat = 0; stat < STATS; stat++) {
            if (statValue(stats, stat) < floors[base + stat]) {
                return false;
            }
        }
        return true;
    }

    public ItemStack item(int slot) {
        return items[slot];
    }

    public void setItem(int slot, ItemStack stack) {
        int bit = 1 << slot;
        atLeastMask &= ~bit;
        Arrays.fill(floors, slot * STATS, slot * STATS + STATS, 0);
        strains[slot] = null;
        if (stack.isEmpty()) {
            items[slot] = ItemStack.EMPTY;
            exactResources[slot] = null;
            itemMask &= ~bit;
            dishMask &= ~bit;
            colonyMask &= ~bit;
            exactMask &= ~bit;
            return;
        }
        ItemStack template = TemplateSanitizer.item(stack).copyWithCount(1);
        items[slot] = template;
        exactResources[slot] = ItemResource.of(template);
        itemMask |= bit;
        boolean dish = DishPort.isDish(template);
        BacteriaInstance colony = dish ? DishPort.colonyOf(template) : BacteriaInstance.EMPTY;
        boolean filled = !colony.isEmpty();
        strains[slot] = filled ? colony.getBacteria() : null;
        dishMask = dish ? dishMask | bit : dishMask & ~bit;
        colonyMask = filled ? colonyMask | bit : colonyMask & ~bit;
        exactMask = filled ? exactMask | bit : exactMask & ~bit;
    }

    public boolean dish(int slot) {
        return (dishMask & (1 << slot)) != 0;
    }

    public FluidStack fluid(int slot) {
        return fluids[slot];
    }

    public void setFluid(int slot, FluidStack stack) {
        int bit = 1 << slot;
        if (stack.isEmpty()) {
            fluids[slot] = FluidStack.EMPTY;
            fluidTypes[slot] = null;
            fluidMask &= ~bit;
            return;
        }
        FluidStack template = TemplateSanitizer.fluid(stack).copyWithAmount(1000);
        fluids[slot] = template;
        fluidTypes[slot] = template.getFluid();
        fluidMask |= bit;
    }

    private static int lowBits(int count) {
        return count >= Integer.SIZE ? -1 : (1 << count) - 1;
    }

    public boolean passes(ItemResource resource, int slots) {
        int bits = itemMask & lowBits(slots);
        if (bits == 0) {
            return true;
        }
        for (; bits != 0; bits &= bits - 1) {
            int slot = Integer.numberOfTrailingZeros(bits);
            int bit = 1 << slot;
            boolean matched;
            if ((atLeastMask & bit) != 0) {
                matched = meetsFloors(slot, resource);
            } else if ((exactMask & bit) == 0) {
                matched = resource.is(items[slot].getItem());
            } else if ((dishMask & bit) != 0) {
                matched = ItemTemplates.matches(items[slot], resource);
            } else {
                matched = exactResources[slot].equals(resource);
            }
            if (matched) {
                return whitelist;
            }
        }
        return !whitelist;
    }

    public boolean passes(FluidResource resource, boolean unlocked) {
        if (!unlocked || fluidMask == 0) {
            return true;
        }
        Fluid fluid = resource.getFluid();
        for (int bits = fluidMask; bits != 0; bits &= bits - 1) {
            if (fluidTypes[Integer.numberOfTrailingZeros(bits)] == fluid) {
                return whitelist;
            }
        }
        return !whitelist;
    }

    public void copyFrom(TapFilter other) {
        whitelist = other.whitelist;
        for (int slot = 0; slot < ITEM_SLOTS; slot++) {
            setItem(slot, other.items[slot]);
        }
        exactMask = other.exactMask & itemMask;
        atLeastMask = other.atLeastMask & colonyMask;
        System.arraycopy(other.floors, 0, floors, 0, floors.length);
        for (int slot = 0; slot < FLUID_SLOTS; slot++) {
            setFluid(slot, other.fluids[slot]);
        }
    }

    public void sanitize(HolderLookup.Provider registries) {
        for (int bits = itemMask; bits != 0; bits &= bits - 1) {
            int slot = Integer.numberOfTrailingZeros(bits);
            int match = match(slot);
            float[] kept = Arrays.copyOfRange(floors, slot * STATS, slot * STATS + STATS);
            setItem(slot, TemplateSanitizer.item(items[slot], registries));
            if (match == MATCH_AT_LEAST && canMatchAtLeast(slot)) {
                exactMask |= 1 << slot;
                atLeastMask |= 1 << slot;
                System.arraycopy(kept, 0, floors, slot * STATS, STATS);
            } else {
                setExact(slot, match != MATCH_LOOSE);
            }
        }
    }

    public void save(ValueOutput out) {
        out.putBoolean("whitelist", whitelist);
        out.putInt("exact_mask", exactMask);
        out.putInt("at_least_mask", atLeastMask);
        if (itemMask != 0) {
            ValueOutput.ValueOutputList list = out.childrenList("items");
            for (int bits = itemMask; bits != 0; bits &= bits - 1) {
                int slot = Integer.numberOfTrailingZeros(bits);
                ValueOutput child = list.addChild();
                child.putInt("slot", slot);
                child.store("stack", ItemStack.CODEC, items[slot]);
                if (atLeast(slot)) {
                    for (int stat = 0; stat < STATS; stat++) {
                        child.putFloat(STAT_KEYS[stat], floor(slot, stat));
                    }
                }
            }
        }
        if (fluidMask != 0) {
            ValueOutput.ValueOutputList list = out.childrenList("fluids");
            for (int bits = fluidMask; bits != 0; bits &= bits - 1) {
                int slot = Integer.numberOfTrailingZeros(bits);
                ValueOutput child = list.addChild();
                child.putInt("slot", slot);
                child.store("stack", FluidStack.CODEC, fluids[slot]);
            }
        }
    }

    public void clear() {
        whitelist = true;
        for (int bits = itemMask; bits != 0; bits &= bits - 1) {
            setItem(Integer.numberOfTrailingZeros(bits), ItemStack.EMPTY);
        }
        for (int bits = fluidMask; bits != 0; bits &= bits - 1) {
            setFluid(Integer.numberOfTrailingZeros(bits), FluidStack.EMPTY);
        }
    }

    public void load(ValueInput in) {
        clear();
        whitelist = in.getBooleanOr("whitelist", true);
        for (ValueInput child : in.childrenListOrEmpty("items")) {
            int slot = child.getIntOr("slot", -1);
            if (slot >= 0 && slot < ITEM_SLOTS) {
                setItem(slot, child.read("stack", ItemStack.CODEC).orElse(ItemStack.EMPTY));
                for (int stat = 0; stat < STATS; stat++) {
                    setFloor(slot, stat, child.getFloatOr(STAT_KEYS[stat], 0));
                }
            }
        }
        for (ValueInput child : in.childrenListOrEmpty("fluids")) {
            int slot = child.getIntOr("slot", -1);
            if (slot >= 0 && slot < FLUID_SLOTS) {
                setFluid(slot, child.read("stack", FluidStack.CODEC).orElse(FluidStack.EMPTY));
            }
        }
        exactMask = in.getIntOr("exact_mask", 0) & itemMask;
        atLeastMask = in.getIntOr("at_least_mask", 0) & colonyMask & exactMask;
    }

    void write(RegistryFriendlyByteBuf buffer) {
        buffer.writeBoolean(whitelist);
        buffer.writeInt(exactMask);
        buffer.writeInt(atLeastMask);
        buffer.writeVarInt(Integer.bitCount(itemMask));
        for (int bits = itemMask; bits != 0; bits &= bits - 1) {
            int slot = Integer.numberOfTrailingZeros(bits);
            buffer.writeByte(slot);
            ItemStack.STREAM_CODEC.encode(buffer, items[slot]);
            if (atLeast(slot)) {
                for (int stat = 0; stat < STATS; stat++) {
                    buffer.writeFloat(floor(slot, stat));
                }
            }
        }
        buffer.writeVarInt(Integer.bitCount(fluidMask));
        for (int bits = fluidMask; bits != 0; bits &= bits - 1) {
            int slot = Integer.numberOfTrailingZeros(bits);
            buffer.writeByte(slot);
            FluidStack.STREAM_CODEC.encode(buffer, fluids[slot]);
        }
    }

    void read(RegistryFriendlyByteBuf buffer) {
        clear();
        whitelist = buffer.readBoolean();
        int exact = buffer.readInt();
        int atLeast = buffer.readInt();
        float[] read = new float[STATS];
        int itemCount = Math.min(buffer.readVarInt(), ITEM_SLOTS);
        for (int i = 0; i < itemCount; i++) {
            int slot = buffer.readByte();
            ItemStack stack = ItemStack.STREAM_CODEC.decode(buffer);
            boolean valid = slot >= 0 && slot < ITEM_SLOTS;
            boolean floored = valid && (atLeast & (1 << slot)) != 0;
            if (floored) {
                for (int stat = 0; stat < STATS; stat++) {
                    read[stat] = buffer.readFloat();
                }
            }
            if (valid) {
                setItem(slot, stack);
                if (floored) {
                    System.arraycopy(read, 0, floors, slot * STATS, STATS);
                }
            }
        }
        int fluidCount = Math.min(buffer.readVarInt(), FLUID_SLOTS);
        for (int i = 0; i < fluidCount; i++) {
            int slot = buffer.readByte();
            FluidStack stack = FluidStack.STREAM_CODEC.decode(buffer);
            if (slot >= 0 && slot < FLUID_SLOTS) {
                setFluid(slot, stack);
            }
        }
        exactMask = exact & itemMask;
        atLeastMask = atLeast & colonyMask & exactMask;
    }
}
