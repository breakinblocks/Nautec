package com.breakinblocks.nautec.content.entities.submarine;

import net.minecraft.world.damagesource.DamageSource;
import com.breakinblocks.nautec.NTConfig;
import com.breakinblocks.nautec.content.entities.SubmarineEntity;
import com.breakinblocks.nautec.content.items.submarine.SubmarineModuleType;
import com.breakinblocks.nautec.content.items.submarine.TeleportModuleItem;
import com.breakinblocks.nautec.data.components.TeleportAnchor;
import com.breakinblocks.nautec.network.SonarPingPayload;
import com.breakinblocks.nautec.network.SubmarineCooldownPayload;
import com.breakinblocks.nautec.network.TeleportFxPayload;
import com.breakinblocks.nautec.registries.NTMobEffects;
import com.breakinblocks.nautec.registries.NTParticles;
import com.breakinblocks.nautec.registries.NTSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import com.breakinblocks.nautec.data.components.SubmarineModuleState;
import com.breakinblocks.nautec.registries.NTCriteriaTriggers;

public class SubmarineModules {
    public static final int TELEPORT_CHARGE_TICKS = 50;

    private static final int SOLAR_INTERVAL = 100;
    private static final int LASER_DAMAGE_INTERVAL = 5;
    private static final double MUZZLE_SIDE = 0.77D;
    private static final double MUZZLE_FORWARD = 2.4D;
    private static final double MUZZLE_UP = -0.75D;
    private static final double LASER_MIN_AIM = 5D;
    private static final double LASER_TARGET_MARGIN = 0.5D;
    private static final float LASER_MIN_LENGTH = 0.25F;
    private static final double SHIELD_KNOCKBACK = 1.5D;
    private static final int SONAR_GLOW_TICKS = 300;
    private static final int SONAR_NIGHT_VISION_TICKS = 900;
    private static final float SONAR_PULSE_RANGE = 48F;
    private static final double STEALTH_AGGRO_RANGE = 32D;

    private final SubmarineEntity submarine;
    private final long[] readyAt = new long[SubmarineEntity.MODULE_SLOTS];
    private final int[] cooldownTicks = new int[SubmarineEntity.MODULE_SLOTS];
    private final int[] activeTicks = new int[SubmarineEntity.MODULE_SLOTS];
    private final Map<SubmarineModuleType, Long> typeReadyAt = new EnumMap<>(SubmarineModuleType.class);

    private int boostTicks;
    private int stealthTicks;
    private int teleportTicks;
    private int teleportRefund;
    private @Nullable TeleportAnchor teleportTarget;

    public SubmarineModules(SubmarineEntity submarine) {
        this.submarine = submarine;
    }

    public void tickServer() {
        solarTick();

        if (this.boostTicks > 0 && --this.boostTicks == 0) {
            updateSpeedMultiplier();
        }

        if (this.stealthTicks > 0 && --this.stealthTicks == 0) {
            this.submarine.setStealthed(false);
            updateSpeedMultiplier();
        }

        laserTick();
        teleportTick();
    }

    public SubmarineModuleState snapshot() {
        List<Integer> remaining = new ArrayList<>();
        List<Integer> active = new ArrayList<>();
        for (int slot = 0; slot < readyAt.length; slot++) {
            int left = remainingCooldown(slot);
            remaining.add(left);
            long elapsed = Math.max(0L, submarine.level().getGameTime() - (readyAt[slot] - cooldownTicks[slot]));
            active.add((int) Math.max(0L, activeTicks[slot] - elapsed));
        }
        return new SubmarineModuleState(remaining, active, boostTicks, stealthTicks);
    }

    public void restore(SubmarineModuleState state) {
        clearCooldowns();
        for (int slot = 0; slot < Math.min(readyAt.length, state.remaining().size()); slot++) {
            int left = state.remaining().get(slot);
            readyAt[slot] = submarine.level().getGameTime() + left;
            cooldownTicks[slot] = left;
            activeTicks[slot] = slot < state.active().size() ? state.active().get(slot) : 0;
            SubmarineModuleType type = submarine.getModuleType(slot);
            if (type != null) {
                typeReadyAt.merge(type, readyAt[slot], Math::max);
            }
        }
        boostTicks = state.boost();
        stealthTicks = state.stealth();
        teleportTicks = 0;
        teleportRefund = 0;
        teleportTarget = null;
        submarine.setCharging(false);
        submarine.stopLaser();
        submarine.setStealthed(stealthTicks > 0);
        updateSpeedMultiplier();
    }

    public void save(ValueOutput output) {
        output.store("moduleState", SubmarineModuleState.CODEC, snapshot());
    }

    public void load(ValueInput input) {
        restore(input.read("moduleState", SubmarineModuleState.CODEC).orElseGet(() ->
                new SubmarineModuleState(List.of(), List.of(), input.getIntOr("boostTicks", 0), input.getIntOr("stealthTicks", 0))));
    }

    public boolean isReady(int slot) {
        return this.submarine.level().getGameTime() >= this.readyAt[slot];
    }

    public int remainingCooldown(int slot) {
        return (int) Math.max(0L, this.readyAt[slot] - this.submarine.level().getGameTime());
    }

    public boolean isBoosting() {
        return this.boostTicks > 0;
    }

    public void startCooldown(int slot, int cooldown, int active) {
        this.readyAt[slot] = this.submarine.level().getGameTime() + cooldown;
        this.cooldownTicks[slot] = cooldown;
        this.activeTicks[slot] = active;
        broadcast(new SubmarineCooldownPayload(this.submarine.getId(), slot, cooldown, active));
    }

    public void clearCooldowns() {
        for (int slot = 0; slot < SubmarineEntity.MODULE_SLOTS; slot++) {
            this.readyAt[slot] = 0L;
            this.cooldownTicks[slot] = 0;
            this.activeTicks[slot] = 0;
        }
        this.typeReadyAt.clear();
    }

    public void sendCooldownSnapshot(ServerPlayer player) {
        for (int slot = 0; slot < SubmarineEntity.MODULE_SLOTS; slot++) {
            int remaining = remainingCooldown(slot);
            if (remaining <= 0) {
                continue;
            }

            int elapsed = this.cooldownTicks[slot] - remaining;
            int activeLeft = Math.max(0, this.activeTicks[slot] - elapsed);
            PacketDistributor.sendToPlayer(player,
                    new SubmarineCooldownPayload(this.submarine.getId(), slot, remaining, activeLeft));
        }
    }

    public void activate(int slot, Player pilot) {
        if (slot < 0 || slot >= SubmarineEntity.MODULE_SLOTS) {
            return;
        }

        SubmarineModuleType type = this.submarine.getModuleType(slot);
        if (type == null || type.isPassive()) {
            return;
        }

        if (type == SubmarineModuleType.IMPULSE_LASER) {
            return;
        }

        if (this.teleportTicks > 0) {
            return;
        }

        if (!isTypeReady(type)) {
            refuse(pilot, "cooldown");
            return;
        }

        if (!hasPowerFor(type, pilot)) {
            refuse(pilot, "no_power");
            return;
        }

        if (!applyAbility(type, slot, pilot)) {
            return;
        }

        startTypeCooldown(type, type.cooldownTicks(), type.activeTicks());
    }

    public boolean isTypeReady(SubmarineModuleType type) {
        if (this.submarine.level().getGameTime() < this.typeReadyAt.getOrDefault(type, 0L)) {
            return false;
        }
        for (int slot = 0; slot < SubmarineEntity.MODULE_SLOTS; slot++) {
            if (this.submarine.getModuleType(slot) == type && !isReady(slot)) {
                return false;
            }
        }
        return true;
    }

    private void startTypeCooldown(SubmarineModuleType type, int cooldown, int active) {
        this.typeReadyAt.put(type, this.submarine.level().getGameTime() + cooldown);
        for (int slot = 0; slot < SubmarineEntity.MODULE_SLOTS; slot++) {
            if (this.submarine.getModuleType(slot) == type) {
                startCooldown(slot, cooldown, active);
            }
        }
    }

    public boolean hasPowerFor(SubmarineModuleType type, Player pilot) {
        return pilot.gameMode().isCreative() || this.submarine.getPowerStored() >= type.powerCost();
    }

    private boolean applyAbility(SubmarineModuleType type, int slot, Player pilot) {
        return switch (type) {
            case BOOSTER -> {
                drain(type.powerCost(), pilot);
                this.boostTicks = NTConfig.submarineBoostDurationTicks;
                updateSpeedMultiplier();
                play(NTSounds.SUBMARINE_BOOST.get(), 0.9F, 1F);
                yield true;
            }
            case STEALTH -> {
                drain(type.powerCost(), pilot);
                this.stealthTicks = NTConfig.submarineStealthDurationTicks;
                this.submarine.setStealthed(true);
                updateSpeedMultiplier();
                dropAggro();
                play(NTSounds.SUBMARINE_STEALTH.get(), 0.8F, 1F);
                yield true;
            }
            case SONAR -> {
                drain(type.powerCost(), pilot);
                sonarPing();
                yield true;
            }
            case SHIELD -> {
                drain(type.powerCost(), pilot);
                shieldDischarge(pilot);
                yield true;
            }
            case IMPULSE_LASER -> false;
            case TELEPORT -> beginTeleport(slot, pilot);
            case CARGO -> {
                if (pilot instanceof ServerPlayer serverPlayer) {
                    this.submarine.openCargo(serverPlayer);
                }
                yield false;
            }
            case SOLAR, ARMOR, FLIGHT -> false;
        };
    }

    private void solarTick() {
        if (this.submarine.tickCount % SOLAR_INTERVAL != 0 || !this.submarine.hasModule(SubmarineModuleType.SOLAR)) {
            return;
        }

        Level level = this.submarine.level();
        if (!level.isBrightOutside() || !level.canSeeSkyFromBelowWater(this.submarine.blockPosition())) {
            return;
        }

        this.submarine.setPowerStored(this.submarine.getPowerStored() + solarGain());
    }

    public static int solarGain() {
        return Mth.ceil(NTConfig.submarinePowerCapacity * NTConfig.submarineSolarPercentPer5s / 100D);
    }

    private void updateSpeedMultiplier() {
        float multiplier = 1F;
        if (this.boostTicks > 0) {
            multiplier *= 1F + (float) NTConfig.submarineBoostSpeedBonus;
        }
        if (this.stealthTicks > 0) {
            multiplier *= 1F - (float) NTConfig.submarineStealthSpeedPenalty;
        }
        this.submarine.setSpeedMultiplier(multiplier);
    }

    private void dropAggro() {
        for (Mob mob : nearbyMobs(STEALTH_AGGRO_RANGE)) {
            LivingEntity target = mob.getTarget();
            if (target == this.submarine || (target != null && target.getVehicle() == this.submarine)) {
                mob.setTarget(null);
            }
        }
    }

    private List<Mob> nearbyMobs(double radius) {
        return this.submarine.level().getEntitiesOfClass(Mob.class, this.submarine.getBoundingBox().inflate(radius));
    }

    private void sonarPing() {
        for (Entity passenger : this.submarine.getPassengers()) {
            if (passenger instanceof LivingEntity living) {
                living.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, SONAR_NIGHT_VISION_TICKS, 0, true, false));
            }
        }

        double radius = NTConfig.submarineSonarRadius;
        Vec3 center = this.submarine.position();
        List<LivingEntity> hostiles = this.submarine.level().getEntitiesOfClass(LivingEntity.class,
                this.submarine.getBoundingBox().inflate(radius),
                living -> living instanceof Enemy && living.position().distanceToSqr(center) <= radius * radius);
        for (LivingEntity hostile : hostiles) {
            hostile.addEffect(new MobEffectInstance(MobEffects.GLOWING, SONAR_GLOW_TICKS, 0, true, false));
        }

        play(NTSounds.SUBMARINE_SONAR_PING.get(), 1F, 1F);

        PacketDistributor.sendToPlayersTrackingEntityAndSelf(this.submarine, new SonarPingPayload(
                this.submarine.getId(), center.x, center.y, center.z, SONAR_PULSE_RANGE, (float) radius, NTConfig.submarineSonarCooldownTicks));
    }

    private void shieldDischarge(Player pilot) {
        double radius = NTConfig.submarineShieldRadius;
        play(NTSounds.SUBMARINE_SHIELD_PULSE.get(), 1F, 1F);
        if (this.submarine.level() instanceof ServerLevel serverLevel) {
            Vec3 center = this.submarine.position();
            serverLevel.sendParticles(NTParticles.SHIELD_RING.get(), center.x, center.y + 1D, center.z, 1, 0D, 0D, 0D, 0D);
        }

        List<LivingEntity> targets = this.submarine.level().getEntitiesOfClass(LivingEntity.class,
                this.submarine.getBoundingBox().inflate(radius),
                living -> living != this.submarine && !this.submarine.hasPassenger(living));

        for (LivingEntity target : targets) {
            target.addEffect(new MobEffectInstance(NTMobEffects.STUNNED, NTConfig.submarineShieldStunTicks, 0, false, true));
            DamageSource source = this.submarine.damageSources().indirectMagic(this.submarine, pilot);
            target.knockback(SHIELD_KNOCKBACK,
                    this.submarine.getX() - target.getX(),
                    this.submarine.getZ() - target.getZ(),
                    source, (float) NTConfig.submarineShieldDamage);
            target.hurt(source, (float) NTConfig.submarineShieldDamage);
        }
    }

    private void laserTick() {
        if (!this.submarine.isLaserHeld()) {
            if (this.submarine.isLaserEngaged()) {
                this.submarine.stopLaser();
            }
            return;
        }

        if (!this.submarine.hasModule(SubmarineModuleType.IMPULSE_LASER) || !(this.submarine.getControllingPassenger() instanceof Player pilot)) {
            this.submarine.stopLaser();
            return;
        }

        int ticks = this.submarine.getLaserTicks() + 1;
        int firing = ticks - NTConfig.submarineLaserChargeTicks;
        float ramp = SubmarineEntity.laserRamp(firing);
        if (firing >= 0 && !drainForLaser(pilot, Math.round(Mth.lerp(ramp, NTConfig.submarineLaserMinDrain, NTConfig.submarineLaserMaxDrain)))) {
            this.submarine.stopLaser();
            refuse(pilot, "no_power");
            return;
        }
        this.submarine.setLaserTicks(ticks);
        if (firing < 0) {
            return;
        }
        if (firing == 0 && pilot instanceof ServerPlayer serverPilot) {
            NTCriteriaTriggers.SUBMARINE_LASER.get().trigger(serverPilot);
        }

        Vec3 position = this.submarine.position();
        Vec3 forward = this.submarine.getForward();
        boolean damageTick = firing % LASER_DAMAGE_INTERVAL == 0;
        float aim = laserAim(position, forward);
        float leftLength = fireBeam(position, forward, aim, true, damageTick, ramp);
        float rightLength = fireBeam(position, forward, aim, false, damageTick, ramp);
        this.submarine.setLaserAim(aim);
        this.submarine.setLaserLengths(leftLength, rightLength);
    }

    private boolean drainForLaser(Player pilot, int cost) {
        if (pilot.gameMode().isCreative()) {
            return true;
        }
        if (this.submarine.getPowerStored() < cost) {
            return false;
        }

        this.submarine.setPowerStored(this.submarine.getPowerStored() - cost);
        return true;
    }

    public static Vec3 laserMuzzle(Vec3 position, Vec3 forward, boolean left) {
        Vec3 right = new Vec3(0D, 1D, 0D).cross(forward).normalize();
        return position.add(0D, SubmarineEntity.HULL_PIVOT_HEIGHT, 0D)
                .add(forward.scale(MUZZLE_FORWARD))
                .add(right.scale(left ? -MUZZLE_SIDE : MUZZLE_SIDE))
                .add(SubmarineEntity.hullUp(forward).scale(MUZZLE_UP));
    }

    public static Vec3 laserDirection(Vec3 position, Vec3 forward, boolean left, float aim) {
        Vec3 target = SubmarineEntity.sightOrigin(position, forward).add(forward.scale(aim));
        return target.subtract(laserMuzzle(position, forward, left)).normalize();
    }

    private float laserAim(Vec3 position, Vec3 forward) {
        Vec3 sight = SubmarineEntity.sightOrigin(position, forward);
        HitResult hit = traceBeam(sight, sight.add(forward.scale(NTConfig.submarineLaserRange)));
        return (float) Math.max(LASER_MIN_AIM, sight.distanceTo(hit.getLocation()));
    }

    private float fireBeam(Vec3 position, Vec3 forward, float aim, boolean left, boolean damageTick, float ramp) {
        Vec3 origin = laserMuzzle(position, forward, left);
        Vec3 direction = laserDirection(position, forward, left, aim);
        HitResult hit = traceBeam(origin, origin.add(direction.scale(NTConfig.submarineLaserRange)));

        if (damageTick && hit instanceof EntityHitResult entityHit && entityHit.getEntity() instanceof LivingEntity target) {
            float damage = (float) (Mth.lerp(ramp, NTConfig.submarineLaserMinDamage, NTConfig.submarineLaserMaxDamage)
                    + target.getMaxHealth() * NTConfig.submarineLaserMaxHealthPercent * Mth.lerp(ramp, 1F / 3F, 1F));
            Player pilot = this.submarine.getControllingPassenger() instanceof Player player ? player : null;
            target.damageCooldownTime = 0;
            target.hurt(this.submarine.damageSources().indirectMagic(this.submarine, pilot), damage);
            target.damageCooldownTime = 0;
        }

        return Math.max(LASER_MIN_LENGTH, (float) origin.distanceTo(hit.getLocation()));
    }

    private HitResult traceBeam(Vec3 from, Vec3 to) {
        Level level = this.submarine.level();
        BlockHitResult blockHit = level.clip(new ClipContext(from, to,
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.empty()));
        Vec3 end = blockHit.getLocation();

        Entity nearest = null;
        Vec3 nearestAt = end;
        double nearestDistance = Double.MAX_VALUE;
        for (Entity entity : level.getEntities(this.submarine, new AABB(from, end).inflate(LASER_TARGET_MARGIN),
                candidate -> candidate.isPickable() && !this.submarine.hasPassenger(candidate))) {
            AABB box = entity.getBoundingBox().inflate(LASER_TARGET_MARGIN);
            Vec3 entry = box.contains(from) ? from : box.clip(from, end).orElse(null);
            if (entry != null && from.distanceToSqr(entry) < nearestDistance) {
                nearest = entity;
                nearestAt = entry;
                nearestDistance = from.distanceToSqr(entry);
            }
        }
        return nearest != null ? new EntityHitResult(nearest, nearestAt) : blockHit;
    }

    private boolean beginTeleport(int slot, Player pilot) {
        TeleportAnchor anchor = TeleportModuleItem.anchorOf(this.submarine.getModule(slot));
        if (anchor == null) {
            refuse(pilot, "not_bound");
            return false;
        }

        int minimum = (int) (NTConfig.submarinePowerCapacity * NTConfig.submarineTeleportMinPowerPercent);
        if (!pilot.gameMode().isCreative() && this.submarine.getPowerStored() < minimum) {
            refuse(pilot, "no_power");
            return false;
        }

        ServerLevel destination = resolveDestination(anchor);
        if (destination == null
                || (destination.isLoaded(anchor.pos().pos()) && !isDestinationClear(destination, anchor))) {
            refuse(pilot, "destination_blocked");
            return false;
        }

        int before = this.submarine.getPowerStored();
        drain(NTConfig.submarineTeleportPowerCost, pilot);
        this.teleportRefund = before - this.submarine.getPowerStored();
        this.teleportTarget = anchor;
        this.teleportTicks = TELEPORT_CHARGE_TICKS;
        this.submarine.setCharging(true);

        Vec3 position = this.submarine.position();
        this.submarine.setPortalTarget(SubmarineEntity.portalCenter(position, this.submarine.getYRot(), this.submarine.getXRot()));
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(this.submarine, new TeleportFxPayload(
                this.submarine.getId(), TeleportFxPayload.STAGE_CHARGE,
                position.x, position.y, position.z, this.submarine.getYRot(), this.submarine.getXRot(), TELEPORT_CHARGE_TICKS));
        return true;
    }

    private void teleportTick() {
        if (this.teleportTicks <= 0) {
            return;
        }

        if (--this.teleportTicks > 0) {
            return;
        }

        this.submarine.setCharging(false);
        TeleportAnchor anchor = this.teleportTarget;
        this.teleportTarget = null;
        if (anchor == null) {
            this.teleportRefund = 0;
            return;
        }

        ServerLevel destination = resolveDestination(anchor);
        if (destination == null || !isDestinationClear(destination, anchor)) {
            abortTeleport();
            return;
        }

        Vec3 target = Vec3.atCenterOf(anchor.pos().pos());
        Entity teleported = this.submarine.teleport(new TeleportTransition(destination, target, Vec3.ZERO,
                anchor.yaw(), 0F, TeleportTransition.DO_NOTHING));
        if (teleported == null) {
            abortTeleport();
            return;
        }
        this.teleportRefund = 0;
        if (teleported instanceof SubmarineEntity arrived) {
            arrived.setExiting(true);
        }

        PacketDistributor.sendToPlayersTrackingEntityAndSelf(teleported, new TeleportFxPayload(
                teleported.getId(), TeleportFxPayload.STAGE_ARRIVE,
                target.x, target.y, target.z, anchor.yaw(), 0F, TELEPORT_CHARGE_TICKS));
    }

    private void abortTeleport() {
        this.submarine.setPowerStored(this.submarine.getPowerStored() + this.teleportRefund);
        this.teleportRefund = 0;
        startTypeCooldown(SubmarineModuleType.TELEPORT, 0, 0);

        Vec3 position = this.submarine.position();
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(this.submarine, new TeleportFxPayload(
                this.submarine.getId(), TeleportFxPayload.STAGE_ABORT,
                position.x, position.y, position.z, this.submarine.getYRot(), this.submarine.getXRot(), 0));

        if (this.submarine.getControllingPassenger() instanceof Player pilot) {
            refuse(pilot, "destination_blocked");
        }
    }

    private @Nullable ServerLevel resolveDestination(TeleportAnchor anchor) {
        return this.submarine.level().getServer() == null
                ? null
                : this.submarine.level().getServer().getLevel(anchor.pos().dimension());
    }

    private boolean isDestinationClear(ServerLevel destination, TeleportAnchor anchor) {
        BlockPos pos = anchor.pos().pos();
        if (!destination.getFluidState(pos).is(FluidTags.WATER)) {
            return false;
        }

        Vec3 target = Vec3.atCenterOf(pos);
        AABB hull = this.submarine.getBoundingBox().move(target.subtract(this.submarine.position()));
        return destination.noCollision(this.submarine, hull);
    }

    private void drain(int amount, Player pilot) {
        if (pilot.gameMode().isCreative()) {
            return;
        }
        this.submarine.setPowerStored(this.submarine.getPowerStored() - amount);
    }

    private void play(SoundEvent sound, float volume, float pitch) {
        this.submarine.level().playSound(null, this.submarine, sound, SoundSource.PLAYERS, volume, pitch);
    }

    private void refuse(Player pilot, String reason) {
        pilot.sendOverlayMessage(Component.translatable("nautec.submarine.ability." + reason)
                .withStyle(ChatFormatting.RED));
    }

    private void broadcast(SubmarineCooldownPayload payload) {
        for (Entity passenger : this.submarine.getPassengers()) {
            if (passenger instanceof ServerPlayer player) {
                PacketDistributor.sendToPlayer(player, payload);
            }
        }
    }
}
