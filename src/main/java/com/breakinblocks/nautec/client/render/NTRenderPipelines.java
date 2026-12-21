package com.breakinblocks.nautec.client.render;

import com.breakinblocks.nautec.Nautec;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.pipeline.BindGroupLayout;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.pipeline.UniformType;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.RenderPipelines;

import java.util.Optional;

public final class NTRenderPipelines {
    private static final BindGroupLayout SCENE_SAMPLER = sampler("SceneSampler");
    private static final BindGroupLayout DEPTH_SAMPLER = sampler("DepthSampler");
    private static final DepthStencilState TEST_NO_WRITE = new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false);
    private static final DepthStencilState TEST_AND_WRITE = new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, true);
    private static final DepthStencilState SURFACE_OVERLAY_DEPTH = new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false, 1.0F, 10.0F);

    public static final RenderPipeline TELEPORT_BLUR = screenPass("teleport_blur", ColorTargetState.DEFAULT)
            .withBindGroupLayout(SCENE_SAMPLER)
            .withBindGroupLayout(uniform("BlurInfo"))
            .build();

    public static final RenderPipeline SONAR_HIGHLIGHT = RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
            .withBindGroupLayout(BindGroupLayouts.PROJECTION)
            .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
            .withLocation(Nautec.rl("pipeline/sonar_highlight"))
            .withVertexShader("core/position_tex_color")
            .withFragmentShader(Nautec.rl("core/sonar_result"))
            .withColorTargetState(new ColorTargetState(BlendFunction.ADDITIVE))
            .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)
            .withPrimitiveTopology(PrimitiveTopology.QUADS)
            .withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, false))
            .withCull(false)
            .build();

    public static final RenderPipeline LINK_HIGHLIGHT = RenderPipeline.builder()
            .withBindGroupLayout(BindGroupLayouts.PROJECTION)
            .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
            .withLocation(Nautec.rl("pipeline/link_highlight"))
            .withVertexShader("core/position_color")
            .withFragmentShader("core/position_color")
            .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
            .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
            .withPrimitiveTopology(PrimitiveTopology.QUADS)
            .withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, false))
            .withCull(false)
            .build();

    public static final RenderPipeline SONAR_WAVE = depthPass("sonar_wave", "ScanInfo", new ColorTargetState(BlendFunction.ADDITIVE));

    public static final RenderPipeline TIDAL_SHOCKWAVE = depthPass("tidal_shockwave", "ShockwaveInfo", new ColorTargetState(BlendFunction.TRANSLUCENT));

    public static final RenderPipeline PORTAL_ARRIVAL = depthPass("portal_arrival", "ArrivalInfo", new ColorTargetState(BlendFunction.ADDITIVE));

    public static final RenderPipeline SPOTLIGHT_CONE = RenderPipeline.builder()
            .withBindGroupLayout(BindGroupLayouts.PROJECTION)
            .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
            .withLocation(Nautec.rl("pipeline/spotlight_cone"))
            .withVertexShader("core/position_color")
            .withFragmentShader("core/position_color")
            .withColorTargetState(new ColorTargetState(BlendFunction.LIGHTNING))
            .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
            .withPrimitiveTopology(PrimitiveTopology.QUADS)
            .withDepthStencilState(TEST_NO_WRITE)
            .withCull(false)
            .build();

    public static final RenderPipeline REACTOR_GLOW = RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
            .withLocation(Nautec.rl("pipeline/reactor_glow"))
            .withVertexShader("core/rendertype_lightning")
            .withFragmentShader("core/rendertype_lightning")
            .withColorTargetState(new ColorTargetState(BlendFunction.LIGHTNING))
            .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
            .withPrimitiveTopology(PrimitiveTopology.QUADS)
            .withDepthStencilState(TEST_NO_WRITE)
            .withCull(false)
            .build();

    public static final RenderPipeline LASER_BEAM = textured("laser_beam", BlendFunction.ADDITIVE, TEST_NO_WRITE);

    public static final RenderPipeline LASER_FLARE = textured("laser_flare", BlendFunction.ADDITIVE, TEST_NO_WRITE);

    public static final RenderPipeline ENRICHMENT_STREAM = textured("enrichment_stream", BlendFunction.ADDITIVE, TEST_NO_WRITE);

    public static final RenderPipeline ENRICHMENT_PULSE = textured("enrichment_pulse", BlendFunction.ADDITIVE, TEST_NO_WRITE);

    public static final RenderPipeline CRYSTAL_SHELL = crystal("crystal_shell", BlendFunction.TRANSLUCENT, TEST_NO_WRITE);

    public static final RenderPipeline CRYSTAL_DEPTH = RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
            .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
            .withLocation(Nautec.rl("pipeline/crystal_depth"))
            .withVertexShader(Nautec.rl("core/crystal"))
            .withFragmentShader(Nautec.rl("core/crystal_shell"))
            .withColorTargetState(new ColorTargetState(Optional.of(BlendFunction.TRANSLUCENT), GpuFormat.RGBA8_UNORM, ColorTargetState.WRITE_NONE))
            .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR_NORMAL)
            .withPrimitiveTopology(PrimitiveTopology.QUADS)
            .withDepthStencilState(TEST_AND_WRITE)
            .withCull(false)
            .build();

    public static final RenderPipeline CRYSTAL_CORE = crystal("crystal_core", BlendFunction.ADDITIVE, TEST_NO_WRITE);

    public static final RenderPipeline CRYSTAL_HALO = textured("crystal_halo", BlendFunction.ADDITIVE, SURFACE_OVERLAY_DEPTH);

    public static final RenderPipeline GATEWAY_GLOW = crystal("gateway_glow", BlendFunction.ADDITIVE, SURFACE_OVERLAY_DEPTH);

    public static final RenderPipeline GATEWAY_HORIZON = textured("gateway_horizon", BlendFunction.TRANSLUCENT, TEST_NO_WRITE);

    public static final RenderPipeline FUSION_PLASMA = textured("fusion_plasma", BlendFunction.LIGHTNING, TEST_NO_WRITE);

    public static final RenderPipeline FUSION_FIELD = textured("fusion_field", BlendFunction.LIGHTNING, TEST_NO_WRITE);

    public static final RenderPipeline SINGULARITY_DISK = textured("singularity_disk", BlendFunction.LIGHTNING, TEST_NO_WRITE);

    public static final RenderPipeline SINGULARITY_LENS = screenPass("singularity_lens", ColorTargetState.DEFAULT)
            .withBindGroupLayout(SCENE_SAMPLER)
            .withBindGroupLayout(DEPTH_SAMPLER)
            .withBindGroupLayout(BindGroupLayouts.PROJECTION)
            .withBindGroupLayout(uniform("LensInfo"))
            .build();

    private static BindGroupLayout sampler(String name) {
        return BindGroupLayout.builder().withUniform(name, UniformType.COMBINED_IMAGE_SAMPLER).build();
    }

    private static BindGroupLayout uniform(String name) {
        return BindGroupLayout.builder().withUniform(name, UniformType.UNIFORM_BUFFER).build();
    }

    private static RenderPipeline.Builder screenPass(String name, ColorTargetState color) {
        return RenderPipeline.builder()
                .withLocation(Nautec.rl("pipeline/" + name))
                .withVertexShader("core/screenquad")
                .withFragmentShader(Nautec.rl("core/" + name))
                .withColorTargetState(color)
                .withDepthStencilState(Optional.empty())
                .withCull(false)
                .withPrimitiveTopology(PrimitiveTopology.TRIANGLES);
    }

    private static RenderPipeline depthPass(String name, String info, ColorTargetState color) {
        return screenPass(name, color)
                .withBindGroupLayout(DEPTH_SAMPLER)
                .withBindGroupLayout(BindGroupLayouts.PROJECTION)
                .withBindGroupLayout(uniform(info))
                .build();
    }

    private static RenderPipeline textured(String name, BlendFunction blend, DepthStencilState depth) {
        return RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
                .withLocation(Nautec.rl("pipeline/" + name))
                .withVertexShader("core/position_tex_color")
                .withFragmentShader(Nautec.rl("core/" + name))
                .withColorTargetState(new ColorTargetState(blend))
                .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)
                .withPrimitiveTopology(PrimitiveTopology.QUADS)
                .withDepthStencilState(depth)
                .withCull(false)
                .build();
    }

    private static RenderPipeline crystal(String name, BlendFunction blend, DepthStencilState depth) {
        return RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
                .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
                .withLocation(Nautec.rl("pipeline/" + name))
                .withVertexShader(Nautec.rl("core/crystal"))
                .withFragmentShader(Nautec.rl("core/" + name))
                .withColorTargetState(new ColorTargetState(blend))
                .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR_NORMAL)
                .withPrimitiveTopology(PrimitiveTopology.QUADS)
                .withDepthStencilState(depth)
                .withCull(false)
                .build();
    }

    private NTRenderPipelines() {
    }
}
