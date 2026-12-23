package dev.opticore;

import com.mojang.brigadier.Command;
import dev.opticore.config.OptiCoreConfig;
import dev.opticore.core.OptiCoreMetrics;
import dev.opticore.core.SpawnControlEvents;
import dev.opticore.core.StringInternPool;
import dev.opticore.platform.WindowsMmcssBoost;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * OptiCore entrypoint: registers config, diagnostic commands, and lifecycle telemetry.
 */
@Mod(OptiCoreMod.MOD_ID)
public final class OptiCoreMod {
    public static final String MOD_ID = "opticore";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public OptiCoreMod() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, OptiCoreConfig.COMMON_SPEC);
        FMLJavaModLoadingContext.get().getModEventBus().addListener(this::onClientSetup);
        MinecraftForge.EVENT_BUS.addListener(this::onRegisterCommands);
        MinecraftForge.EVENT_BUS.addListener(this::onServerStarted);
        MinecraftForge.EVENT_BUS.addListener(this::onServerStopping);
        MinecraftForge.EVENT_BUS.register(SpawnControlEvents.class);
        LOGGER.info("[OptiCore] Initialized targeted CPU/RAM/Thread/SpawnControl optimization subsystems.");
    }

    private void onClientSetup(FMLClientSetupEvent event) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                Minecraft.getInstance().execute(() -> {
                    if (OptiCoreConfig.ENABLE_CLIENT_RENDER_THREAD_BOOST.get()) {
                        Thread rt = Thread.currentThread();
                        if (rt.getPriority() < Thread.NORM_PRIORITY + 2) {
                            rt.setPriority(Math.min(Thread.MAX_PRIORITY, Thread.NORM_PRIORITY + 2));
                        }
                    }
                    WindowsMmcssBoost.registerCurrentThread("Render thread");
                }));
    }

    private void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("opticore")
                        .then(Commands.literal("stats").executes(ctx -> {
                            ctx.getSource().sendSuccess(() -> Component.literal(OptiCoreMetrics.formatSummary()), false);
                            return Command.SINGLE_SUCCESS;
                        }))
                        .then(Commands.literal("trim").requires(src -> src.hasPermission(2)).executes(ctx -> {
                            StringInternPool.trimIfPressured();
                            OptiCoreMetrics.MEMORY_TRIMS.incrementAndGet();
                            ctx.getSource().sendSuccess(() -> Component.literal("[OptiCore] Trimmed internal caches."), false);
                            return Command.SINGLE_SUCCESS;
                        }))
        );
    }

    private void onServerStarted(ServerStartedEvent event) {
        if (OptiCoreConfig.ENABLE_THREAD_PRIORITY_HYGIENE.get()) {
            Thread serverThread = event.getServer().getRunningThread();
            if (serverThread != null && serverThread.getPriority() < Thread.NORM_PRIORITY + 2) {
                serverThread.setPriority(Math.min(Thread.MAX_PRIORITY, Thread.NORM_PRIORITY + 3));
            }
        }
        WindowsMmcssBoost.registerCurrentThread("Server thread");
    }

    private void onServerStopping(ServerStoppingEvent event) {
        SpawnControlEvents.clearAll();
        WindowsMmcssBoost.revertAll();
        LOGGER.info(OptiCoreMetrics.formatSummary());
    }
}
