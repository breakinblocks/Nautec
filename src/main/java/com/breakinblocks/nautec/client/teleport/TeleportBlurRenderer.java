package com.breakinblocks.nautec.client.teleport;

import com.mojang.renderpearl.api.GpuFormat;
import java.util.Optional;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.breakinblocks.nautec.Nautec;
import com.breakinblocks.nautec.client.render.NTRenderPipelines;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.renderpearl.api.commands.CommandEncoder;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.textures.FilterMode;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MappableRingBuffer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.event.GameShuttingDownEvent;
import org.jetbrains.annotations.Nullable;


/** Blurs the composited world before hands and HUD, including when Iris is active. */
@EventBusSubscriber(modid = Nautec.MODID, value = Dist.CLIENT)
public final class TeleportBlurRenderer {
    private static @Nullable TextureTarget scene;
    private static @Nullable MappableRingBuffer uniforms;
    private static final int RELEASE_AFTER_IDLE_FRAMES = 120;
    private static int idleFrames;

    private TeleportBlurRenderer() {
    }

    @SubscribeEvent
    public static void render(RenderLevelStageEvent.AfterLevel event) {
        Minecraft minecraft = Minecraft.getInstance();
        float strength = TeleportFxManager.screenStrength(minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(false));
        if (strength <= 0F) {
            if (scene != null && ++idleFrames > RELEASE_AFTER_IDLE_FRAMES) close();
            return;
        }
        idleFrames = 0;

        RenderTarget target = minecraft.gameRenderer.mainRenderTarget();
        if (target.width <= 0 || target.height <= 0 || target.getColorTexture() == null
                || target.getColorTextureView() == null) return;
        if (scene == null) scene = new TextureTarget("Nautec teleport scene", target.width, target.height, GpuFormat.RGBA8_UNORM, null);
        else if (scene.width != target.width || scene.height != target.height) scene.resize(target.width, target.height);
        if (uniforms == null) uniforms = new MappableRingBuffer(() -> "Nautec teleport blur uniforms",
                GpuBuffer.USAGE_UNIFORM | GpuBuffer.USAGE_MAP_WRITE, 16);

        CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();
        encoder.copyTextureToTexture(target.getColorTexture(), scene.getColorTexture(),
                0, 0, 0, 0, 0, target.width, target.height);
        GpuBuffer buffer = uniforms.currentBuffer();
        float dimension = Math.max(target.width, target.height);
        try (GpuBufferSlice.MappedView view = buffer.map(false, true)) {
            Std140Builder.intoBuffer(view.data()).putVec4(strength, target.width / dimension, target.height / dimension, 0F);
        }
        try (RenderPass pass = encoder.createRenderPass(() -> "Nautec teleport radial blur",
                target.getColorTextureView(), Optional.empty())) {
            pass.setPipeline(RenderSystem.getCompiledPipeline(NTRenderPipelines.TELEPORT_BLUR));
            pass.setUniform("BlurInfo", buffer);
            pass.setUniform("SceneSampler", scene.getColorTextureView(),
                    RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR));
            pass.draw(3, 1, 0, 0);
        }
        uniforms.rotate();
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        close();
    }

    @SubscribeEvent
    public static void onShutdown(GameShuttingDownEvent event) {
        close();
    }

    private static void close() {
        idleFrames = 0;
        if (scene != null) {
            scene.destroyBuffers();
            scene = null;
        }
        if (uniforms != null) {
            uniforms.close();
            uniforms = null;
        }
    }
}
