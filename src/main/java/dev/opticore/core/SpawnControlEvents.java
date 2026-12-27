package dev.opticore.core;

import dev.opticore.config.OptiCoreConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.Tags;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Merged from SpawnControl & Ambient Optimizer (MIT, authors="OptimizedFPS").
 * Caps nearby unnamed wild bee swarms and rebalances stale underground monsters so caves
 * do not starve surface night spawns or waste entity ticking budget.
 */
public final class SpawnControlEvents {
    private static final double MONSTER_SPHERE_SQ = 128.0 * 128.0;

    private static final Map<ResourceKey<Level>, Map<UUID, PlayerSpawnState>> LEVEL_PLAYER_STATES =
            new ConcurrentHashMap<>();

    private record PlayerSpawnState(boolean underground, int caveMonsters) {}

    private SpawnControlEvents() {}

    public static void clearAll() {
        LEVEL_PLAYER_STATES.clear();
    }

    @SubscribeEvent
    public static void onEntityJoinLevel(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide()) {
            return;
        }
        if (!OptiCoreConfig.ENABLE_BEE_SWARM_CAP.get()) {
            return;
        }
        if (!(event.getEntity() instanceof Bee bee) || !isTrimmableBee(bee)) {
            return;
        }
        int maxBees = OptiCoreConfig.MAX_BEES_IN_RADIUS.get();
        double radius = OptiCoreConfig.BEE_CHECK_RADIUS.get();
        AABB box = new AABB(bee.blockPosition()).inflate(radius);
        List<Bee> nearby = event.getLevel().getEntitiesOfClass(
                Bee.class, box, other -> other != bee && other.isAlive()
        );
        if (nearby.size() >= maxBees) {
            event.setCanceled(true);
            OptiCoreMetrics.BEES_CAPPED.increment();
        }
    }

    @SubscribeEvent
    public static void onMobPositionCheck(MobSpawnEvent.PositionCheck event) {
        if (!OptiCoreConfig.ENABLE_NIGHT_MONSTER_FIX.get()) {
            return;
        }
        if (event.getSpawnType() != MobSpawnType.NATURAL) {
            return;
        }
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        if (!level.dimensionType().hasSkyLight() || !level.isNight()) {
            return;
        }
        Mob mob = event.getEntity();
        if (mob.getType().getCategory() != MobCategory.MONSTER) {
            return;
        }
        int caveMaxY = OptiCoreConfig.CAVE_CULL_MAX_Y.get();
        BlockPos pos = mob.blockPosition();
        if (pos.getY() >= caveMaxY || level.canSeeSky(pos)) {
            return;
        }
        List<ServerPlayer> players = level.players();
        if (players.isEmpty()) {
            return;
        }
        ServerPlayer nearest = findNearestPlayer(players, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
        if (nearest == null) {
            return;
        }
        Map<UUID, PlayerSpawnState> states = LEVEL_PLAYER_STATES.get(level.dimension());
        PlayerSpawnState state = states != null ? states.get(nearest.getUUID()) : null;
        boolean underground = state != null ? state.underground() : isPlayerUnderground(level, nearest, caveMaxY);
        if (underground) {
            return;
        }
        int caveMonsters = state != null ? state.caveMonsters() : 0;
        if (caveMonsters >= OptiCoreConfig.MAX_CAVE_MONSTERS_ALLOWED.get()) {
            event.setResult(Event.Result.DENY);
            OptiCoreMetrics.CAVE_SPAWNS_DENIED.increment();
        }
    }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level)) {
            return;
        }
        List<ServerPlayer> players = level.players();
        if (players.isEmpty()) {
            LEVEL_PLAYER_STATES.remove(level.dimension());
            return;
        }
        long gameTime = level.getGameTime();
        if (OptiCoreConfig.ENABLE_BEE_SWARM_CAP.get()) {
            int beeInterval = OptiCoreConfig.BEE_TRIM_INTERVAL_TICKS.get();
            if (gameTime % beeInterval == 0L) {
                trimExcessBees(level, players);
            }
        }
        if (OptiCoreConfig.ENABLE_NIGHT_MONSTER_FIX.get()
                && level.dimensionType().hasSkyLight()
                && gameTime % 20L == 0L) {
            boolean shouldCull = (gameTime % 40L == 0L);
            updatePlayerStatesAndRebalance(level, players, shouldCull);
        }
    }

    private static void trimExcessBees(ServerLevel level, List<ServerPlayer> players) {
        int maxBees = OptiCoreConfig.MAX_BEES_IN_RADIUS.get();
        double radius = OptiCoreConfig.BEE_CHECK_RADIUS.get();
        for (ServerPlayer player : players) {
            AABB box = player.getBoundingBox().inflate(radius);
            List<Bee> bees = level.getEntitiesOfClass(Bee.class, box, Bee::isAlive);
            if (bees.size() <= maxBees) {
                continue;
            }
            List<Bee> trimmable = new ArrayList<>();
            for (Bee bee : bees) {
                if (isTrimmableBee(bee)) {
                    trimmable.add(bee);
                }
            }
            int excess = bees.size() - maxBees;
            if (excess <= 0 || trimmable.isEmpty()) {
                continue;
            }
            trimmable.sort(Comparator.comparingDouble((Bee b) -> b.distanceToSqr(player)).reversed());
            int removed = 0;
            for (Bee bee : trimmable) {
                if (removed >= excess) {
                    break;
                }
                bee.discard();
                removed++;
            }
            if (removed > 0) {
                OptiCoreMetrics.BEES_CAPPED.add(removed);
            }
        }
    }

    private static void updatePlayerStatesAndRebalance(
            ServerLevel level, List<ServerPlayer> players, boolean shouldCull) {
        int capTrigger = OptiCoreConfig.MONSTER_CAP_TRIGGER.get();
        int maxCaveMonsters = OptiCoreConfig.MAX_CAVE_MONSTERS_ALLOWED.get();
        double minDist = OptiCoreConfig.MIN_PLAYER_DIST_FOR_CAVE_CULL.get();
        double minDistSq = minDist * minDist;
        int caveMaxY = OptiCoreConfig.CAVE_CULL_MAX_Y.get();

        Map<UUID, PlayerSpawnState> states = LEVEL_PLAYER_STATES.computeIfAbsent(
                level.dimension(), ignored -> new ConcurrentHashMap<>()
        );
        states.keySet().removeIf(uuid -> players.stream().noneMatch(p -> p.getUUID().equals(uuid)));

        for (ServerPlayer player : players) {
            boolean playerUnderground = isPlayerUnderground(level, player, caveMaxY);
            AABB box = player.getBoundingBox().inflate(128.0);
            List<Mob> monsters = level.getEntitiesOfClass(
                    Mob.class,
                    box,
                    m -> m.isAlive()
                            && m.getType().getCategory() == MobCategory.MONSTER
                            && m.distanceToSqr(player) <= MONSTER_SPHERE_SQ
            );

            int caveCount = 0;
            List<Mob> cullCandidates = (shouldCull && !playerUnderground) ? new ArrayList<>() : null;

            for (Mob mob : monsters) {
                if (mob.getY() >= caveMaxY || level.canSeeSky(mob.blockPosition())) {
                    continue;
                }
                caveCount++;
                if (cullCandidates == null) {
                    continue;
                }
                if (!isCullableCaveMonster(mob)) {
                    continue;
                }
                if (hasUndergroundPlayerNear(level, players, mob, caveMaxY)) {
                    continue;
                }
                double minPlayerDistSq = Double.MAX_VALUE;
                for (ServerPlayer other : players) {
                    double dSq = mob.distanceToSqr(other);
                    if (dSq < minPlayerDistSq) {
                        minPlayerDistSq = dSq;
                    }
                }
                if (minPlayerDistSq >= minDistSq) {
                    cullCandidates.add(mob);
                }
            }

            states.put(player.getUUID(), new PlayerSpawnState(playerUnderground, caveCount));

            if (cullCandidates != null && monsters.size() >= capTrigger) {
                int excess = caveCount - maxCaveMonsters;
                if (excess > 0 && !cullCandidates.isEmpty()) {
                    cullCandidates.sort(Comparator.comparingDouble((Mob m) -> m.distanceToSqr(player)).reversed());
                    int culled = 0;
                    for (Mob mob : cullCandidates) {
                        if (culled >= excess) {
                            break;
                        }
                        mob.discard();
                        culled++;
                    }
                    if (culled > 0) {
                        OptiCoreMetrics.CAVE_MONSTERS_CULLED.add(culled);
                    }
                }
            }
        }
    }

    private static boolean hasUndergroundPlayerNear(
            ServerLevel level, List<ServerPlayer> players, Mob mob, int caveMaxY) {
        for (ServerPlayer player : players) {
            if (mob.distanceToSqr(player) <= MONSTER_SPHERE_SQ
                    && isPlayerUnderground(level, player, caveMaxY)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isPlayerUnderground(ServerLevel level, ServerPlayer player, int caveMaxY) {
        return player.getY() < caveMaxY && !level.canSeeSky(player.blockPosition());
    }

    private static ServerPlayer findNearestPlayer(List<ServerPlayer> players, double x, double y, double z) {
        ServerPlayer nearest = null;
        double bestDistSq = Double.MAX_VALUE;
        for (ServerPlayer player : players) {
            double dSq = player.distanceToSqr(x, y, z);
            if (dSq < bestDistSq) {
                bestDistSq = dSq;
                nearest = player;
            }
        }
        return nearest;
    }

    private static boolean isTrimmableBee(Bee bee) {
        return !bee.hasCustomName() && !bee.isPersistenceRequired() && !bee.isLeashed();
    }

    private static boolean isCullableCaveMonster(Mob mob) {
        if (mob.isPersistenceRequired() || mob.hasCustomName() || mob.isVehicle() || mob.getTarget() != null) {
            return false;
        }
        if (mob.getType().is(Tags.EntityTypes.BOSSES)) {
            return false;
        }
        if (mob.getTags().contains("despawntweaks.shouldNotDespawn")) {
            return false;
        }
        return mob.removeWhenFarAway(160.0);
    }
}
