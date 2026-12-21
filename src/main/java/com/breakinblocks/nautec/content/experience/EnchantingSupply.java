package com.breakinblocks.nautec.content.experience;

import com.breakinblocks.nautec.Nautec;
import com.breakinblocks.nautec.mixin.EnchantmentMenuAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerContainerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@EventBusSubscriber(modid = Nautec.MODID)
public final class EnchantingSupply {
    private static final int SUPPLY_INTERVAL = 5;
    private static final Map<UUID, Session> SESSIONS = new HashMap<>();

    private record Session(AbstractContainerMenu menu, GlobalPos distributor, long own) {
    }

    private EnchantingSupply() {
    }

    public static boolean begin(ServerPlayer player, EnchantmentMenu menu) {
        end(player);
        if (!(player.level() instanceof ServerLevel level)) {
            return false;
        }
        BlockPos table = ((EnchantmentMenuAccessor) menu).nautec$getAccess().evaluate((tableLevel, pos) -> pos).orElse(null);
        if (table == null) {
            return false;
        }
        ExperienceDistributorBlockEntity distributor = ExperienceDistributorBlockEntity.supplierFor(level, table);
        if (distributor == null) {
            return false;
        }
        SESSIONS.put(player.getUUID(), new Session(menu, GlobalPos.of(level.dimension(), distributor.getBlockPos()), ExperienceMath.pointsOf(player)));
        return true;
    }

    private static @Nullable ExperienceDistributorBlockEntity distributor(ServerPlayer player, Session session) {
        if (!(player.level() instanceof ServerLevel level) || !level.dimension().equals(session.distributor().dimension())) {
            return null;
        }
        BlockPos pos = session.distributor().pos();
        return level.isLoaded(pos) && level.getBlockEntity(pos) instanceof ExperienceDistributorBlockEntity distributor ? distributor : null;
    }

    public static void supply(ServerPlayer player) {
        Session session = SESSIONS.get(player.getUUID());
        if (session == null || player.hasInfiniteMaterials() || !(session.menu() instanceof EnchantmentMenu menu)) {
            return;
        }
        int level = player.experienceLevel;
        int wanted = 0;
        for (int cost : menu.costs) {
            wanted = Math.max(wanted, cost);
        }
        if (wanted <= level) {
            return;
        }
        ExperienceDistributorBlockEntity distributor = distributor(player, session);
        if (distributor == null) {
            return;
        }
        long current = ExperienceMath.pointsOf(player);
        long stored = distributor.storedPoints();
        int reachable = 0;
        for (int cost : menu.costs) {
            if (cost > level && cost > reachable && ExperienceMath.pointsAtLevel(cost) - current <= stored) {
                reachable = cost;
            }
        }
        if (reachable > 0) {
            distributor.moveTo(player, ExperienceMath.pointsAtLevel(reachable));
        }
    }

    public static void end(ServerPlayer player) {
        Session session = SESSIONS.remove(player.getUUID());
        if (session == null || !player.isAlive()) {
            return;
        }
        ExperienceDistributorBlockEntity distributor = distributor(player, session);
        if (distributor != null && ExperienceMath.pointsOf(player) != session.own()) {
            distributor.moveTo(player, session.own(), true);
        }
    }

    @SubscribeEvent
    public static void onOpen(PlayerContainerEvent.Open event) {
        if (event.getEntity() instanceof ServerPlayer player && event.getContainer() instanceof EnchantmentMenu menu) {
            begin(player, menu);
        }
    }

    @SubscribeEvent
    public static void onClose(PlayerContainerEvent.Close event) {
        if (!SESSIONS.isEmpty() && event.getEntity() instanceof ServerPlayer player) {
            end(player);
        }
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (!SESSIONS.isEmpty() && event.getEntity() instanceof ServerPlayer player) {
            end(player);
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (SESSIONS.isEmpty() || !(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        Session session = SESSIONS.get(player.getUUID());
        if (session == null) {
            return;
        }
        if (!player.isAlive() || player.containerMenu != session.menu()) {
            end(player);
        } else if (player.tickCount % SUPPLY_INTERVAL == 0) {
            supply(player);
        }
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        SESSIONS.clear();
        ExperienceDistributorBlockEntity.forgetLoaded();
    }
}
