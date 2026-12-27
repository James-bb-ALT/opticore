package dev.opticore.mixin;

import net.minecraftforge.fml.loading.LoadingModList;
import org.objectweb.asm.tree.ClassNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

/**
 * Mixin plugin that isolates render-layer mixins when VulkanMod (or conflicting
 * specialized mods) is present, matching Polydium's STAND_DOWN compatibility model
 * while preserving full compatibility with Living Horizons and Living Horizons Lux.
 */
public final class OptiCoreMixinPlugin implements IMixinConfigPlugin {
    private static final Logger LOGGER = LoggerFactory.getLogger("opticore");

    private static final Set<String> VULKANMOD_STAND_DOWN = Set.of(
            "dev.opticore.mixin.client.BufferBuilderGrowthMixin",
            "dev.opticore.mixin.client.EntityShadowBlockCacheMixin",
            "dev.opticore.mixin.client.BlockEntityLightRendererMixin",
            "dev.opticore.mixin.client.BlockEntityLightCacheMixin",
            "dev.opticore.mixin.client.ClientLevelLightInvalidationMixin"
    );

    private static final String ZETA_THREAD_SAFETY_MIXIN = "dev.opticore.mixin.compat.ZetaEventBusThreadSafetyMixin";
    private static final String ARCHITECTURY_BIOME_SYNC_MIXIN = "dev.opticore.mixin.compat.BiomeModificationsImplMixin";
    private static final String AMBIENT_SOUNDS_MIXIN = "dev.opticore.mixin.compat.AmbientEngineOptimizationMixin";
    private static final Set<String> FAUNA_ENGINE_MIXINS = Set.of(
            "dev.opticore.mixin.compat.FaunaEngineNearRoostMixin",
            "dev.opticore.mixin.compat.FaunaEngineNearbyBlockMixin",
            "dev.opticore.mixin.compat.FaunaEngineCaveSizeMixin",
            "dev.opticore.mixin.compat.FaunaEngineBlockSamplerMixin"
    );

    private boolean vulkanModLoaded;
    private boolean zetaLoaded;
    private boolean architecturyLoaded;
    private boolean ambientSoundsLoaded;
    private boolean faunaEngineLoaded;

    @Override
    public void onLoad(String mixinPackage) {
        LoadingModList modList = LoadingModList.get();
        this.vulkanModLoaded = modList != null && modList.getModFileById("vulkanmod") != null;
        this.zetaLoaded = modList != null && modList.getModFileById("zeta") != null;
        this.architecturyLoaded = modList != null && modList.getModFileById("architectury") != null;
        this.ambientSoundsLoaded = modList != null && modList.getModFileById("ambientsounds") != null;
        this.faunaEngineLoaded = modList != null && modList.getModFileById("faunaengine") != null;
        if (this.vulkanModLoaded) {
            LOGGER.info("[OptiCore] VulkanMod detected: standing down render-layer mixins for compatibility.");
        }
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (this.vulkanModLoaded && VULKANMOD_STAND_DOWN.contains(mixinClassName)) {
            return false;
        }
        if (!this.zetaLoaded && ZETA_THREAD_SAFETY_MIXIN.equals(mixinClassName)) {
            return false;
        }
        if (!this.architecturyLoaded && ARCHITECTURY_BIOME_SYNC_MIXIN.equals(mixinClassName)) {
            return false;
        }
        if (!this.ambientSoundsLoaded && AMBIENT_SOUNDS_MIXIN.equals(mixinClassName)) {
            return false;
        }
        if (!this.faunaEngineLoaded && FAUNA_ENGINE_MIXINS.contains(mixinClassName)) {
            return false;
        }
        return true;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}
}
