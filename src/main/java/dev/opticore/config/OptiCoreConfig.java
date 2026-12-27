package dev.opticore.config;

import net.minecraftforge.common.ForgeConfigSpec;

/**
 * Configuration specification for OptiCore's CPU, RAM, and thread-scheduling optimizations.
 */
public final class OptiCoreConfig {
    public static final ForgeConfigSpec COMMON_SPEC;

    public static final ForgeConfigSpec.BooleanValue ENABLE_POST_BAKE_CLEANUP;
    public static final ForgeConfigSpec.BooleanValue ENABLE_RESOURCE_LOCATION_INTERNING;
    public static final ForgeConfigSpec.BooleanValue ENABLE_STRUCTURE_DEDUP;
    public static final ForgeConfigSpec.BooleanValue ENABLE_TERRABLENDER_CACHE;
    public static final ForgeConfigSpec.BooleanValue ENABLE_HYBRID_AQUATIC_FAST_PATH;
    public static final ForgeConfigSpec.BooleanValue ENABLE_CUBIC_SPLINE_FAST_EVAL;
    public static final ForgeConfigSpec.BooleanValue ENABLE_BETTER_CAVES_COLUMN_CACHE;
    public static final ForgeConfigSpec.BooleanValue ENABLE_ADAPTIVE_TICK_BUDGETER;
    public static final ForgeConfigSpec.DoubleValue MSPT_THROTTLE_THRESHOLD_MS;
    public static final ForgeConfigSpec.DoubleValue DISTANT_MOB_AI_DISTANCE;
    public static final ForgeConfigSpec.BooleanValue ENABLE_ADAPTIVE_PARTICLE_BUDGET;
    public static final ForgeConfigSpec.DoubleValue FRAME_BUDGET_MS;
    public static final ForgeConfigSpec.IntValue MAX_PARTICLES_UNDER_PRESSURE;
    public static final ForgeConfigSpec.BooleanValue ENABLE_BIOME_BLEND_FAST_PATH;
    public static final ForgeConfigSpec.BooleanValue ENABLE_ADAPTIVE_MEMORY_GUARD;
    public static final ForgeConfigSpec.DoubleValue HEAP_PRESSURE_THRESHOLD;
    public static final ForgeConfigSpec.BooleanValue ENABLE_THREAD_PRIORITY_HYGIENE;
    public static final ForgeConfigSpec.BooleanValue ENABLE_WINDOWS_MMCSS_BOOST;
    public static final ForgeConfigSpec.BooleanValue ENABLE_CANONICAL_FULL_CUBE_SHAPES;
    public static final ForgeConfigSpec.BooleanValue ENABLE_IDLE_BLOCK_ENTITY_TICKS;
    public static final ForgeConfigSpec.BooleanValue ENABLE_DEBUG_TEXT_CACHE;
    public static final ForgeConfigSpec.IntValue DEBUG_TEXT_CACHE_INTERVAL_MS;
    public static final ForgeConfigSpec.BooleanValue ENABLE_BLOCK_ENTITY_LIGHT_CACHE;
    public static final ForgeConfigSpec.BooleanValue ENABLE_ENTITY_SHADOW_BLOCK_CACHE;
    public static final ForgeConfigSpec.BooleanValue ENABLE_BUFFER_GEOMETRIC_GROWTH;
    public static final ForgeConfigSpec.BooleanValue ENABLE_MCA_PLAYER_RENDERER_CACHE;
    public static final ForgeConfigSpec.BooleanValue ENABLE_ALEXS_CAVES_BIOME_FAST_PATH;
    public static final ForgeConfigSpec.BooleanValue ENABLE_ASTIKOR_AVOID_CART_THROTTLE;
    public static final ForgeConfigSpec.BooleanValue ENABLE_WETSAND_FAST_WATER_CHECK;
    public static final ForgeConfigSpec.BooleanValue ENABLE_FAUNA_ENGINE_CHUNK_GUARD;
    public static final ForgeConfigSpec.BooleanValue ENABLE_SNOW_REAL_MAGIC_CACHE_RESET;
    public static final ForgeConfigSpec.BooleanValue ENABLE_FAUNA_ENGINE_BLOCK_SAMPLER_FAST_PATH;
    public static final ForgeConfigSpec.BooleanValue ENABLE_FORGE_MODEL_DATA_FAST_PATH;
    public static final ForgeConfigSpec.BooleanValue ENABLE_FORGE_RENDER_STAGE_FAST_PATH;
    public static final ForgeConfigSpec.BooleanValue ENABLE_FORGE_GATHER_CAPS_FAST_PATH;
    public static final ForgeConfigSpec.BooleanValue ENABLE_CLIENT_RENDER_THREAD_BOOST;
    public static final ForgeConfigSpec.BooleanValue ENABLE_ARCHITECTURY_BIOME_SYNC_FIX;
    public static final ForgeConfigSpec.BooleanValue ENABLE_BEE_SWARM_CAP;
    public static final ForgeConfigSpec.IntValue MAX_BEES_IN_RADIUS;
    public static final ForgeConfigSpec.DoubleValue BEE_CHECK_RADIUS;
    public static final ForgeConfigSpec.IntValue BEE_TRIM_INTERVAL_TICKS;
    public static final ForgeConfigSpec.BooleanValue ENABLE_NIGHT_MONSTER_FIX;
    public static final ForgeConfigSpec.IntValue MONSTER_CAP_TRIGGER;
    public static final ForgeConfigSpec.IntValue MAX_CAVE_MONSTERS_ALLOWED;
    public static final ForgeConfigSpec.DoubleValue MIN_PLAYER_DIST_FOR_CAVE_CULL;
    public static final ForgeConfigSpec.IntValue CAVE_CULL_MAX_Y;
    public static final ForgeConfigSpec.BooleanValue ENABLE_AMBIENT_SOUNDS_OPTIMIZATION;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();

        b.push("memory");
        ENABLE_POST_BAKE_CLEANUP = b
                .comment("Clear ModelBakery intermediate caches after ModelManager finishes baking to free ~100-200 MB of heap.")
                .define("enablePostBakeModelCleanup", true);
        ENABLE_RESOURCE_LOCATION_INTERNING = b
                .comment("Intern ResourceLocation namespace/path strings in a bounded pool to cut duplicate String heap.")
                .define("enableResourceLocationInterning", true);
        ENABLE_STRUCTURE_DEDUP = b
                .comment("Deduplicate BlockPos instances inside StructureTemplate palettes to save ~60-120 MB of Old-Gen heap.")
                .define("enableStructureDeduplication", true);
        ENABLE_ADAPTIVE_MEMORY_GUARD = b
                .comment("Monitor heap pressure periodically and softly trim internal caches before Full GC pauses occur.")
                .define("enableAdaptiveMemoryGuard", true);
        HEAP_PRESSURE_THRESHOLD = b
                .comment("Heap usage fraction (0.50 - 0.95) at which OptiCore trims internal caches.")
                .defineInRange("heapPressureThreshold", 0.86, 0.50, 0.95);
        ENABLE_CANONICAL_FULL_CUBE_SHAPES = b
                .comment("Canonicalize empty and full-cube face VoxelShapes during BlockState cache initialization (ported from Polydium).")
                .define("enableCanonicalFullCubeShapes", true);
        b.pop();

        b.push("worldgen");
        ENABLE_TERRABLENDER_CACHE = b
                .comment("Use a lock-free thread-local direct-mapped cache in front of TerraBlender's StampedLock Area.get().")
                .define("enableTerraBlenderThreadLocalCache", true);
        ENABLE_HYBRID_AQUATIC_FAST_PATH = b
                .comment("Cache non-replaced biomes in Hybrid Aquatic's HABiomePlacement to avoid Kotlin MapBuilder lookups.")
                .define("enableHybridAquaticFastPlacement", true);
        ENABLE_CUBIC_SPLINE_FAST_EVAL = b
                .comment("Use fast branchless/unrolled interval lookup for small CubicSpline.Multipoint evaluations.")
                .define("enableCubicSplineFastEval", true);
        ENABLE_BETTER_CAVES_COLUMN_CACHE = b
                .comment("Cache YUNG's Better Caves noise columns per worker thread to eliminate redundant OpenSimplex2S evaluations and 4D array allocations.")
                .define("enableBetterCavesColumnCache", true);
        b.pop();

        b.push("cpu_and_scheduling");
        ENABLE_ADAPTIVE_TICK_BUDGETER = b
                .comment("Dynamically throttle distant mob AI ticks when server MSPT approaches the 50ms cliff.")
                .define("enableAdaptiveTickBudgeter", true);
        MSPT_THROTTLE_THRESHOLD_MS = b
                .comment("MSPT threshold (ms) above which distant non-boss mob AI is throttled.")
                .defineInRange("msptThrottleThresholdMs", 38.0, 20.0, 50.0);
        DISTANT_MOB_AI_DISTANCE = b
                .comment("Distance (blocks) from nearest player beyond which mob AI can be throttled under load.")
                .defineInRange("distantMobAiDistance", 48.0, 24.0, 128.0);
        ENABLE_ADAPTIVE_PARTICLE_BUDGET = b
                .comment("Cap excess distant/ambient particle spawns per frame when client frame time exceeds budget.")
                .define("enableAdaptiveParticleBudget", true);
        FRAME_BUDGET_MS = b
                .comment("Target client frame time (ms) before excess distant particles are throttled.")
                .defineInRange("frameBudgetMs", 16.5, 8.0, 50.0);
        MAX_PARTICLES_UNDER_PRESSURE = b
                .comment("Maximum new particles accepted per frame when frame time is above budget.")
                .defineInRange("maxParticlesUnderPressure", 48, 8, 512);
        ENABLE_BIOME_BLEND_FAST_PATH = b
                .comment("Fast-path uniform-biome chunk regions during ClientLevel.getBlockTint to avoid O(R^2) lookups.")
                .define("enableBiomeBlendFastPath", true);
        ENABLE_THREAD_PRIORITY_HYGIENE = b
                .comment("Ensure Server thread stays prioritized over background worldgen/LOD workers.")
                .define("enableThreadPriorityHygiene", true);
        ENABLE_WINDOWS_MMCSS_BOOST = b
                .comment("Register client Render thread and Server thread with Windows MMCSS ('Games') to reduce scheduling stutters (ported from MinecraftMMCSS).")
                .define("enableWindowsMmcssBoost", true);
        ENABLE_IDLE_BLOCK_ENTITY_TICKS = b
                .comment("Skip client-side ticks for idle vanilla chests, ender chests, and out-of-range spawners (ported from Polydium).")
                .define("enableIdleBlockEntityTicks", true);
        ENABLE_DEBUG_TEXT_CACHE = b
                .comment("Cache F3 debug overlay text lists for a short interval instead of rebuilding every frame (ported from Polydium).")
                .define("enableDebugScreenTextCache", true);
        DEBUG_TEXT_CACHE_INTERVAL_MS = b
                .comment("Refresh interval (ms) for cached F3 debug overlay text.")
                .defineInRange("debugTextCacheIntervalMs", 250, 50, 1000);
        b.pop();

        b.push("rendering");
        ENABLE_BLOCK_ENTITY_LIGHT_CACHE = b
                .comment("Cache BlockEntity lightmap lookups per section lighting generation (ported from Polydium; disabled automatically under VulkanMod).")
                .define("enableBlockEntityLightCache", true);
        ENABLE_ENTITY_SHADOW_BLOCK_CACHE = b
                .comment("Cache block shape and brightness lookups for entity shadow rendering per section lighting generation (ported from Polydium).")
                .define("enableEntityShadowBlockCache", true);
        ENABLE_BUFFER_GEOMETRIC_GROWTH = b
                .comment("Use geometric capacity growth in BufferBuilder to cut ByteBuffer reallocations (ported from Polydium).")
                .define("enableBufferGeometricGrowth", true);
        ENABLE_FORGE_MODEL_DATA_FAST_PATH = b
                .comment("Short-circuit Forge ModelDataManager lookups and avoid ChunkPos allocations when cache/refresh maps are empty.")
                .define("enableForgeModelDataFastPath", true);
        ENABLE_FORGE_RENDER_STAGE_FAST_PATH = b
                .comment("Skip RenderLevelStageEvent allocation, profiler push/pop, and EventBus dispatch when no listeners exist.")
                .define("enableForgeRenderStageFastPath", true);
        ENABLE_FORGE_GATHER_CAPS_FAST_PATH = b
                .comment("Skip AttachCapabilitiesEvent allocation and EventBus dispatch when no listeners exist.")
                .define("enableForgeGatherCapsFastPath", true);
        ENABLE_CLIENT_RENDER_THREAD_BOOST = b
                .comment("Elevate client Render thread priority above background worldgen/LOD workers alongside Windows MMCSS.")
                .define("enableClientRenderThreadBoost", true);
        b.pop();

        b.push("compat_patches");
        ENABLE_MCA_PLAYER_RENDERER_CACHE = b
                .comment("Cache MCAClient.isPlayerRendererAllowed() instead of allocating a blacklist Stream per call.")
                .define("enableMcaPlayerRendererCache", true);
        ENABLE_ALEXS_CAVES_BIOME_FAST_PATH = b
                .comment("Short-circuit Alex's Caves 6x6x6 Gaussian biome sampler when no Alex's Caves biome is nearby.")
                .define("enableAlexsCavesBiomeFastPath", true);
        ENABLE_ASTIKOR_AVOID_CART_THROTTLE = b
                .comment("Throttle AstikorCartsRedux AvoidCartGoal entity scans to reduce mob AI and FaunaEngine PartIndex overhead.")
                .define("enableAstikorAvoidCartThrottle", true);
        ENABLE_WETSAND_FAST_WATER_CHECK = b
                .comment("Use single-lookup non-creating chunk checks and cached puddle block lookup in Wet Sand's Wettable checks.")
                .define("enableWetSandFastWaterCheck", true);
        ENABLE_FAUNA_ENGINE_CHUNK_GUARD = b
                .comment("Guard FaunaEngine SpawnCondition chunk lookups (NearRoost, NearbyBlock, CaveSize) so unloaded chunks never trigger synchronous server-thread chunk loads.")
                .define("enableFaunaEngineChunkGuard", true);
        ENABLE_SNOW_REAL_MAGIC_CACHE_RESET = b
                .comment("Clear Snow! Real Magic!'s static cachedSnowModel and cachedOverlayModel after ModelManager.apply() to prevent stale atlas UVs (random snow textures) after resource reloads.")
                .define("enableSnowRealMagicCacheReset", true);
        ENABLE_FAUNA_ENGINE_BLOCK_SAMPLER_FAST_PATH = b
                .comment("Prevent static dynamic-shape blocks (grass, flowers, snow layers, modded fences/branches) from invalidating FaunaEngine's GatherCache every frame, and add an AABB pre-check before Shapes.joinIsNotEmpty.")
                .define("enableFaunaEngineBlockSamplerFastPath", true);
        ENABLE_ARCHITECTURY_BIOME_SYNC_FIX = b
                .comment("Merged from architectury-biome-sync-fix: replace Architectury BiomeModificationsImpl lists with CopyOnWriteArrayList to avoid parallel mod-loading races.")
                .define("enableArchitecturyBiomeSyncFix", true);
        b.pop();

        b.push("spawncontrol");
        ENABLE_BEE_SWARM_CAP = b
                .comment("Merged from SpawnControl: cap excess unnamed wild bees around spawns/players to prevent bee-swarm TPS drops.")
                .define("enableBeeSwarmCap", true);
        MAX_BEES_IN_RADIUS = b
                .comment("Maximum number of bees allowed within beeCheckRadius blocks around any spawn/player.")
                .defineInRange("maxBeesInRadius", 12, 1, 128);
        BEE_CHECK_RADIUS = b
                .comment("Radius in blocks for enforcing maxBeesInRadius.")
                .defineInRange("beeCheckRadius", 48.0, 8.0, 128.0);
        BEE_TRIM_INTERVAL_TICKS = b
                .comment("Ticks between periodic checks trimming excess unnamed wild bees around players.")
                .defineInRange("beeTrimIntervalTicks", 100, 20, 1200);
        ENABLE_NIGHT_MONSTER_FIX = b
                .comment("Merged from SpawnControl: rebalance underground stale monsters while any player is on the surface so caves do not starve surface night spawns.")
                .define("enableNightMonsterFix", true);
        MONSTER_CAP_TRIGGER = b
                .comment("Start trimming distant stale underground monsters when total MONSTER count in 128 blocks reaches this threshold.")
                .defineInRange("monsterCapTrigger", 24, 10, 120);
        MAX_CAVE_MONSTERS_ALLOWED = b
                .comment("Maximum underground monsters allowed within 128 blocks while the nearest player is on the surface.")
                .defineInRange("maxCaveMonstersAllowed", 10, 0, 70);
        MIN_PLAYER_DIST_FOR_CAVE_CULL = b
                .comment("Minimum distance in blocks from ANY player before an underground monster is eligible for cave rebalance removal.")
                .defineInRange("minPlayerDistForCaveCull", 40.0, 16.0, 112.0);
        CAVE_CULL_MAX_Y = b
                .comment("Maximum Y coordinate (with no sky visibility) considered underground for both player state and cave spawns.")
                .defineInRange("caveCullMaxY", 52, -64, 128);
        b.pop();

        b.push("ambientsounds");
        ENABLE_AMBIENT_SOUNDS_OPTIMIZATION = b
                .comment("Merged from SpawnControl & Ambient Optimizer: throttle AmbientSounds air-pocket BFS size and scan interval to eliminate heavy int[] GC churn.")
                .define("optimizeAmbientSounds", true);
        b.pop();

        COMMON_SPEC = b.build();
    }

    private OptiCoreConfig() {}
}
