package com.breakinblocks.nautec.content.experience;

import com.breakinblocks.nautec.NTConfig;
import com.breakinblocks.nautec.api.blockentities.ContainerBlockEntity;
import com.breakinblocks.nautec.capabilities.IOActions;
import com.breakinblocks.nautec.content.blockentities.ConfinedSpawnerBlockEntity;
import com.breakinblocks.nautec.content.distributor.LinkHost;
import com.breakinblocks.nautec.content.menus.ExperienceDistributorMenu;
import com.breakinblocks.nautec.registries.NTBlockEntityTypes;
import com.breakinblocks.nautec.tags.NTTags;
import com.google.common.math.LongMath;
import it.unimi.dsi.fastutil.Pair;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EnchantingTableBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import com.breakinblocks.nautec.utils.valueio.ValueInput;
import com.breakinblocks.nautec.utils.valueio.ValueOutput;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import com.breakinblocks.nautec.transfer.TransferCapabilities;
import com.breakinblocks.nautec.transfer.ResourceHandler;
import com.breakinblocks.nautec.transfer.fluid.FluidResource;
import com.breakinblocks.nautec.transfer.transaction.Transaction;
import com.breakinblocks.nautec.transfer.transaction.TransactionContext;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class ExperienceDistributorBlockEntity extends ContainerBlockEntity implements MenuProvider, LinkHost {
    private static final int STATE_INTERVAL = 20;
    private static final Map<ResourceKey<Level>, Set<Long>> LOADED = new ConcurrentHashMap<>();

    private final List<ExperienceLink> links = new ArrayList<>();
    private final List<@Nullable BlockCapabilityCache<ResourceHandler<FluidResource>, @Nullable Direction>> caches = new ArrayList<>();
    private int cacheGeneration;
    private ExperiencePoolView view = ExperiencePoolView.EMPTY;
    private long held;

    public ExperienceDistributorBlockEntity(BlockPos pos, BlockState state) {
        super(NTBlockEntityTypes.EXPERIENCE_DISTRIBUTOR.get(), pos, state);
    }

    public static boolean isTable(BlockState state) {
        return state.getBlock() instanceof EnchantingTableBlock;
    }

    public static void forgetLoaded() {
        LOADED.clear();
    }

    public static @Nullable ExperienceDistributorBlockEntity supplierFor(ServerLevel level, BlockPos table) {
        Set<Long> loaded = LOADED.get(level.dimension());
        if (loaded == null) {
            return null;
        }
        for (long packed : loaded) {
            BlockPos pos = BlockPos.of(packed);
            if (level.isLoaded(pos) && level.getBlockEntity(pos) instanceof ExperienceDistributorBlockEntity distributor && distributor.linksTable(table)) {
                return distributor;
            }
        }
        return null;
    }

    private void track(boolean present) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        Set<Long> loaded = LOADED.computeIfAbsent(serverLevel.dimension(), key -> ConcurrentHashMap.newKeySet());
        if (present) {
            loaded.add(worldPosition.asLong());
        } else {
            loaded.remove(worldPosition.asLong());
        }
    }

    @Override
    public void setLevel(Level level) {
        super.setLevel(level);
        track(true);
    }

    @Override
    public void clearRemoved() {
        super.clearRemoved();
        track(true);
    }

    @Override
    public void setRemoved() {
        track(false);
        super.setRemoved();
    }

    public boolean linksTable(BlockPos pos) {
        for (ExperienceLink link : links) {
            if (link.table() && link.pos().equals(pos)) {
                return true;
            }
        }
        return false;
    }

    public static boolean isExperience(FluidResource resource) {
        return !resource.isEmpty() && resource.typeHolder().is(NTTags.Fluids.EXPERIENCE);
    }

    public List<ExperienceLink> getLinks() {
        return links;
    }

    public ExperiencePoolView view() {
        return view;
    }

    public void setView(ExperiencePoolView view) {
        this.view = view;
    }

    @Override
    public String linkHint() {
        return "nautec.experience_distributor.link.hint";
    }

    @Override
    public int linkRange() {
        return NTConfig.experienceDistributorRange;
    }

    @Override
    public int linkLimit() {
        return Math.min(ExperiencePoolView.MAX_LINKS, NTConfig.experienceDistributorMaxLinks);
    }

    @Override
    public List<BlockPos> linkedPositions() {
        List<BlockPos> positions = new ArrayList<>(links.size());
        for (ExperienceLink link : links) {
            positions.add(link.pos());
        }
        return positions;
    }

    @Override
    public LinkResult toggle(BlockPos pos, Direction face) {
        if (pos.equals(worldPosition)) {
            return LinkResult.SELF;
        }
        for (int i = 0; i < links.size(); i++) {
            if (links.get(i).pos().equals(pos)) {
                links.remove(i);
                changed();
                return LinkResult.UNLINKED;
            }
        }
        if (pos.getCenter().distanceTo(worldPosition.getCenter()) > linkRange()) {
            return LinkResult.TOO_FAR;
        }
        if (links.size() >= linkLimit()) {
            return LinkResult.FULL;
        }
        boolean table = level != null && isTable(level.getBlockState(pos));
        if (!table && level instanceof ServerLevel serverLevel && lookup(serverLevel, pos, face) == null) {
            return LinkResult.INVALID;
        }
        links.add(new ExperienceLink(pos, face, table));
        changed();
        return LinkResult.LINKED;
    }

    public void unlink(int index) {
        if (index >= 0 && index < links.size()) {
            links.remove(index);
            changed();
        }
    }

    public void linkNeighbours() {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        boolean added = false;
        for (Direction direction : Direction.values()) {
            BlockPos target = worldPosition.relative(direction);
            Direction face = direction.getOpposite();
            if (links.size() >= linkLimit() || linked(target)) {
                continue;
            }
            ResourceHandler<FluidResource> handler = lookup(serverLevel, target, face);
            if (handler != null && stored(handler) > 0) {
                links.add(new ExperienceLink(target, face));
                added = true;
            }
        }
        if (added) {
            changed();
        }
    }

    private boolean linked(BlockPos pos) {
        for (ExperienceLink link : links) {
            if (link.pos().equals(pos)) {
                return true;
            }
        }
        return false;
    }

    public void changed() {
        cacheGeneration++;
        caches.clear();
        setChanged();
        if (level != null && !level.isClientSide()) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    private static @Nullable ResourceHandler<FluidResource> lookup(ServerLevel level, BlockPos pos, Direction face) {
        ResourceHandler<FluidResource> handler = level.getCapability(TransferCapabilities.Fluid.BLOCK, pos, face);
        return handler != null ? handler : level.getCapability(TransferCapabilities.Fluid.BLOCK, pos, null);
    }

    private @Nullable ResourceHandler<FluidResource> handler(ServerLevel serverLevel, int index) {
        ExperienceLink link = links.get(index);
        if (link.table() || !serverLevel.isLoaded(link.pos())) {
            return null;
        }
        while (caches.size() <= index) {
            caches.add(null);
        }
        BlockCapabilityCache<ResourceHandler<FluidResource>, @Nullable Direction> cache = caches.get(index);
        if (cache == null) {
            int generation = cacheGeneration;
            cache = BlockCapabilityCache.create(TransferCapabilities.Fluid.BLOCK, serverLevel, link.pos(), link.face(),
                    () -> !isRemoved() && generation == cacheGeneration, () -> {
                    });
            caches.set(index, cache);
        }
        ResourceHandler<FluidResource> handler = cache.getCapability();
        return handler != null ? handler : serverLevel.getCapability(TransferCapabilities.Fluid.BLOCK, link.pos(), null);
    }

    public static long stored(ResourceHandler<FluidResource> handler) {
        long total = 0;
        for (int i = 0; i < handler.size(); i++) {
            if (isExperience(handler.getResource(i))) {
                total = LongMath.saturatedAdd(total, handler.getAmountAsLong(i));
            }
        }
        return total;
    }

    private static long room(ResourceHandler<FluidResource> handler, FluidResource fallback) {
        long total = 0;
        for (int i = 0; i < handler.size(); i++) {
            FluidResource resource = handler.getResource(i);
            if (resource.isEmpty()) {
                if (handler.isValid(i, fallback)) {
                    total = LongMath.saturatedAdd(total, Math.max(0, handler.getCapacityAsLong(i, fallback)));
                }
            } else if (isExperience(resource)) {
                total = LongMath.saturatedAdd(total, Math.max(0, handler.getCapacityAsLong(i, resource) - handler.getAmountAsLong(i)));
            }
        }
        return total;
    }

    public ExperiencePoolView snapshot(ServerLevel serverLevel) {
        int count = links.size();
        long[] amounts = new long[count];
        byte[] states = new byte[count];
        long stored = 0;
        long room = 0;
        FluidResource fallback = FluidResource.of(ConfinedSpawnerBlockEntity.experienceFluid());
        for (int i = 0; i < count; i++) {
            ExperienceLink link = links.get(i);
            if (!serverLevel.isLoaded(link.pos())) {
                states[i] = ExperiencePoolView.UNLOADED;
                continue;
            }
            if (link.table()) {
                states[i] = isTable(serverLevel.getBlockState(link.pos())) ? ExperiencePoolView.TABLE : ExperiencePoolView.MISSING;
                continue;
            }
            ResourceHandler<FluidResource> handler = handler(serverLevel, i);
            if (handler == null) {
                states[i] = ExperiencePoolView.MISSING;
                continue;
            }
            amounts[i] = stored(handler);
            stored = LongMath.saturatedAdd(stored, amounts[i]);
            room = LongMath.saturatedAdd(room, room(handler, fallback));
        }
        int ratio = Math.max(1, NTConfig.experienceDistributorMbPerPoint);
        stored = LongMath.saturatedAdd(stored, LongMath.saturatedMultiply(held, ratio));
        return new ExperiencePoolView(ratio, stored, room, amounts, states);
    }

    private long drain(ServerLevel serverLevel, long amount, TransactionContext transaction) {
        long remaining = amount;
        for (int i = 0; i < links.size() && remaining > 0; i++) {
            ResourceHandler<FluidResource> handler = handler(serverLevel, i);
            if (handler == null) {
                continue;
            }
            for (int slot = 0; slot < handler.size() && remaining > 0; slot++) {
                FluidResource resource = handler.getResource(slot);
                if (!isExperience(resource)) {
                    continue;
                }
                while (remaining > 0) {
                    int step = (int) Math.min(Integer.MAX_VALUE, remaining);
                    int moved = handler.extract(slot, resource, step, transaction);
                    remaining -= moved;
                    if (moved < step) {
                        break;
                    }
                }
            }
        }
        return amount - remaining;
    }

    private static long insert(ResourceHandler<FluidResource> handler, FluidResource resource, long amount, TransactionContext transaction) {
        long remaining = amount;
        while (remaining > 0) {
            int step = (int) Math.min(Integer.MAX_VALUE, remaining);
            int moved = handler.insert(resource, step, transaction);
            remaining -= moved;
            if (moved < step) {
                break;
            }
        }
        return amount - remaining;
    }

    private long fill(ServerLevel serverLevel, long amount, TransactionContext transaction) {
        long remaining = amount;
        FluidResource fallback = FluidResource.of(ConfinedSpawnerBlockEntity.experienceFluid());
        for (int i = 0; i < links.size() && remaining > 0; i++) {
            ResourceHandler<FluidResource> handler = handler(serverLevel, i);
            if (handler == null) {
                continue;
            }
            FluidResource held = FluidResource.EMPTY;
            for (int slot = 0; slot < handler.size(); slot++) {
                if (isExperience(handler.getResource(slot))) {
                    held = handler.getResource(slot);
                    break;
                }
            }
            if (!held.isEmpty()) {
                remaining -= insert(handler, held, remaining, transaction);
                continue;
            }
            long moved = insert(handler, fallback, remaining, transaction);
            if (moved == 0) {
                for (Holder<Fluid> candidate : BuiltInRegistries.FLUID.getTagOrEmpty(NTTags.Fluids.EXPERIENCE)) {
                    Fluid fluid = candidate.value();
                    if (fluid == fallback.getFluid() || !fluid.isSource(fluid.defaultFluidState())) {
                        continue;
                    }
                    moved = insert(handler, FluidResource.of(fluid), remaining, transaction);
                    if (moved > 0) {
                        break;
                    }
                }
            }
            remaining -= moved;
        }
        return amount - remaining;
    }

    private long move(ServerLevel serverLevel, long amount, boolean store) {
        long ratio = Math.max(1, NTConfig.experienceDistributorMbPerPoint);
        long target = amount;
        for (int attempt = 0; attempt < 2 && target > 0; attempt++) {
            try (Transaction transaction = Transaction.openRoot()) {
                long moved = store ? fill(serverLevel, target, transaction) : drain(serverLevel, target, transaction);
                if (moved % ratio == 0) {
                    if (moved > 0) {
                        transaction.commit();
                    }
                    return moved / ratio;
                }
                target = moved - moved % ratio;
            }
        }
        return 0;
    }

    public long held() {
        return held;
    }

    public long retrieve(long points) {
        if (!(level instanceof ServerLevel serverLevel) || points <= 0) {
            return 0;
        }
        long fromHeld = Math.min(held, points);
        if (fromHeld > 0) {
            held -= fromHeld;
            setChanged();
        }
        long rest = points - fromHeld;
        return rest == 0 ? fromHeld
                : fromHeld + move(serverLevel, LongMath.saturatedMultiply(rest, Math.max(1, NTConfig.experienceDistributorMbPerPoint)), false);
    }

    private long giveBack(long points) {
        long rest = points - store(points);
        if (rest > 0) {
            held = LongMath.saturatedAdd(held, rest);
            setChanged();
        }
        return points;
    }

    public long store(long points) {
        if (!(level instanceof ServerLevel serverLevel) || points <= 0) {
            return 0;
        }
        return move(serverLevel, LongMath.saturatedMultiply(points, Math.max(1, NTConfig.experienceDistributorMbPerPoint)), true);
    }

    public long apply(Player player, int action, int value) {
        return moveTo(player, ExperienceMath.target(action, value, player.experienceLevel, player.experienceProgress));
    }

    public long storedPoints() {
        if (!(level instanceof ServerLevel serverLevel)) {
            return 0;
        }
        long stored = 0;
        for (int i = 0; i < links.size(); i++) {
            ResourceHandler<FluidResource> handler = handler(serverLevel, i);
            if (handler != null) {
                stored = LongMath.saturatedAdd(stored, stored(handler));
            }
        }
        return LongMath.saturatedAdd(held, stored / Math.max(1, NTConfig.experienceDistributorMbPerPoint));
    }

    public long moveTo(Player player, long target) {
        return moveTo(player, target, false);
    }

    public long moveTo(Player player, long target, boolean holdRemainder) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return 0;
        }
        long current = ExperienceMath.pointsOf(player);
        long change = 0;
        if (target > current) {
            long capped = Math.min(target, Math.max(current, ExperienceMath.MAX_POINTS));
            change = retrieve(capped - current);
        } else if (target < current) {
            change = -(holdRemainder ? giveBack(current - target) : store(current - target));
        }
        if (change != 0) {
            ExperienceMath.set(player, current + change);
            serverLevel.playSound(null, player.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.35F,
                    change > 0 ? 1.1F : 0.7F);
            refreshState(serverLevel);
        }
        return change;
    }

    public static int fillLevel(long stored, long room) {
        if (stored <= 0) {
            return 0;
        }
        double fraction = stored / ((double) stored + Math.max(0, room));
        return Mth.clamp((int) Math.round(fraction * ExperienceDistributorBlock.MAX_FILL), 1, ExperienceDistributorBlock.MAX_FILL);
    }

    private int fillLevel(ServerLevel serverLevel) {
        long stored = 0;
        long room = 0;
        FluidResource fallback = FluidResource.of(ConfinedSpawnerBlockEntity.experienceFluid());
        for (int i = 0; i < links.size(); i++) {
            ResourceHandler<FluidResource> handler = handler(serverLevel, i);
            if (handler != null) {
                stored = LongMath.saturatedAdd(stored, stored(handler));
                room = LongMath.saturatedAdd(room, room(handler, fallback));
            }
        }
        stored = LongMath.saturatedAdd(stored, LongMath.saturatedMultiply(held, Math.max(1, NTConfig.experienceDistributorMbPerPoint)));
        return fillLevel(stored, room);
    }

    private void refreshState(ServerLevel serverLevel) {
        BlockState state = getBlockState();
        if (!state.hasProperty(ExperienceDistributorBlock.FILL)) {
            return;
        }
        int fill = fillLevel(serverLevel);
        if (state.getValue(ExperienceDistributorBlock.FILL) != fill) {
            serverLevel.setBlock(worldPosition, state.setValue(ExperienceDistributorBlock.FILL, fill), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    public void commonTick() {
        super.commonTick();
        if (level instanceof ServerLevel serverLevel && (serverLevel.getGameTime() + worldPosition.asLong()) % STATE_INTERVAL == 0) {
            if (held > 0) {
                long settled = store(held);
                if (settled > 0) {
                    held -= settled;
                    setChanged();
                }
            }
            refreshState(serverLevel);
        }
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        if (held > 0 && level instanceof ServerLevel serverLevel) {
            ExperienceOrb.award(serverLevel, pos.getCenter(), (int) Math.min(Integer.MAX_VALUE, held));
            held = 0;
        }
    }

    @Override
    public <T> Map<Direction, Pair<IOActions, int[]>> getSidedInteractions(BlockCapability<T, @Nullable Direction> capability) {
        return Map.of();
    }

    @Override
    public Component getDisplayName() {
        return getBlockState().getBlock().getName();
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        return new ExperienceDistributorMenu(containerId, inventory, this);
    }

    @Override
    protected void saveData(ValueOutput out) {
        super.saveData(out);
        out.store("links", ExperienceLink.CODEC.listOf(), links);
        out.putLong("held", held);
    }

    @Override
    protected void loadData(ValueInput in) {
        super.loadData(in);
        cacheGeneration++;
        caches.clear();
        links.clear();
        links.addAll(in.read("links", ExperienceLink.CODEC.listOf()).orElse(List.of()));
        held = Math.max(0, in.getLongOr("held", 0));
    }
}
