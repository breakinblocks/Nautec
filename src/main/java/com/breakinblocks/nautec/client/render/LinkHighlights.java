package com.breakinblocks.nautec.client.render;

import com.breakinblocks.nautec.Nautec;
import com.breakinblocks.nautec.content.distributor.DistributorLinking;
import com.breakinblocks.nautec.content.distributor.LinkHost;
import com.breakinblocks.nautec.content.experience.ExperienceDistributorBlockEntity;
import com.breakinblocks.nautec.content.experience.ExperiencePoolView;
import com.breakinblocks.nautec.network.ExperiencePoolRequestPayload;
import com.breakinblocks.nautec.utils.ARGB;
import com.breakinblocks.nautec.utils.NumberText;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.event.GameShuttingDownEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;

import java.util.List;

@EventBusSubscriber(modid = Nautec.MODID, value = Dist.CLIENT)
public final class LinkHighlights {
    public static final int ALL = -1;

    private static final int DURATION = 20 * 30;
    private static final int REFRESH = 20;
    private static final int HOST_COLOR = 0xFFFFFF;
    private static final int LINK_COLOR = 0x4CCBE0;
    private static final int HOLDING_COLOR = 0x5FE8B0;
    private static final int EMPTY_COLOR = 0x8A9A94;
    private static final int OFFLINE_COLOR = 0xE36A5C;
    private static final int TABLE_COLOR = 0xC79BFF;
    private static final float FILL_ALPHA = 0.1F;
    private static final float EDGE_ALPHA = 0.85F;
    private static final float EDGE_WIDTH = 0.045F;
    private static final float LINE_ALPHA = 0.6F;
    private static final float LINE_WIDTH = 0.03F;
    private static final double INFLATE = 0.02;
    private static final float LABEL_SCALE = 0.025F;
    private static final int FULL_BRIGHT = 0xF000F0;

    private static @Nullable GlobalPos host;
    private static long expires;
    private static int only = ALL;
    private static long lastRequest = Long.MIN_VALUE;
    private static @Nullable ByteBufferBuilder renderBuffer;

    private LinkHighlights() {
    }

    public static void show(ClientLevel level, BlockPos pos, int index) {
        host = GlobalPos.of(level.dimension(), pos.immutable());
        expires = level.getGameTime() + DURATION;
        only = index;
        lastRequest = Long.MIN_VALUE;
    }

    public static void clear() {
        host = null;
        only = ALL;
    }

    public static boolean showing(ClientLevel level, BlockPos pos) {
        return host != null && host.dimension().equals(level.dimension()) && host.pos().equals(pos) && level.getGameTime() <= expires;
    }

    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_LEVEL) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        Player player = minecraft.player;
        if (level == null || player == null) {
            return;
        }
        BlockPos source = null;
        int index = ALL;
        if (host != null) {
            if (!host.dimension().equals(level.dimension()) || level.getGameTime() > expires) {
                clear();
            } else {
                source = host.pos();
                index = only;
            }
        }
        if (source == null) {
            GlobalPos pending = DistributorLinking.clientPending(player);
            if (pending == null) {
                return;
            }
            source = pending.pos();
        }
        BlockEntity blockEntity = level.getBlockEntity(source);
        if (!(blockEntity instanceof LinkHost linkHost)) {
            return;
        }
        List<BlockPos> positions = linkHost.linkedPositions();
        ExperiencePoolView view = null;
        if (blockEntity instanceof ExperienceDistributorBlockEntity distributor) {
            view = distributor.view();
            if (level.getGameTime() - lastRequest >= REFRESH || level.getGameTime() < lastRequest) {
                lastRequest = level.getGameTime();
                PacketDistributor.sendToServer(new ExperiencePoolRequestPayload(source));
            }
        }
        Vec3 camera = event.getCamera().getPosition();
        Quaternionf orientation = event.getCamera().rotation();
        PoseStack poseStack = new PoseStack();
        poseStack.last().pose().set(event.getModelViewMatrix());
        if (renderBuffer == null) {
            renderBuffer = new ByteBufferBuilder(4096);
        }
        MultiBufferSource.BufferSource buffers = MultiBufferSource.immediate(renderBuffer);
        VertexConsumer buffer = buffers.getBuffer(NTRenderTypes.linkHighlight());
        PoseStack.Pose pose = poseStack.last();
        AABB hostBox = bounds(level, source);
        Vec3 hostCenter = hostBox.getCenter();
        box(pose, buffer, hostBox, camera, HOST_COLOR);
        for (int i = 0; i < positions.size(); i++) {
            if (index != ALL && index != i) {
                continue;
            }
            AABB box = bounds(level, positions.get(i));
            int color = color(view, i);
            box(pose, buffer, box, camera, color);
            ribbon(pose, buffer, hostCenter, box.getCenter(), camera, color);
        }
        buffers.endBatch();
        if (view != null) {
            Font font = minecraft.font;
            for (int i = 0; i < positions.size(); i++) {
                if ((index != ALL && index != i) || i >= view.amounts().length) {
                    continue;
                }
                AABB box = bounds(level, positions.get(i));
                label(poseStack, buffers, font, orientation, camera, box, text(view, i), color(view, i));
            }
            buffers.endBatch();
        }
    }

    private static Component text(ExperiencePoolView view, int index) {
        return switch (view.state(index)) {
            case ExperiencePoolView.UNLOADED -> Component.translatable("nautec.experience_distributor.link.unloaded");
            case ExperiencePoolView.MISSING -> Component.translatable("nautec.experience_distributor.link.missing");
            case ExperiencePoolView.TABLE -> Component.translatable("nautec.experience_distributor.link.table");
            default -> Component.translatable("nautec.experience_distributor.points", NumberText.compact(view.amount(index) / view.ratio()));
        };
    }

    private static int color(@Nullable ExperiencePoolView view, int index) {
        if (view == null || index >= view.states().length) {
            return LINK_COLOR;
        }
        if (view.state(index) == ExperiencePoolView.TABLE) {
            return TABLE_COLOR;
        }
        if (view.state(index) != ExperiencePoolView.ONLINE) {
            return OFFLINE_COLOR;
        }
        return view.amount(index) > 0 ? HOLDING_COLOR : EMPTY_COLOR;
    }

    private static AABB bounds(ClientLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        VoxelShape shape = state.getShape(level, pos);
        AABB box = shape.isEmpty() ? new AABB(pos) : shape.bounds().move(pos);
        return box.inflate(INFLATE);
    }

    private static void label(PoseStack poseStack, MultiBufferSource buffers, Font font, Quaternionf orientation, Vec3 camera, AABB box,
                              Component text, int color) {
        Vec3 center = box.getCenter();
        poseStack.pushPose();
        poseStack.translate(center.x - camera.x, box.maxY + 0.45 - camera.y, center.z - camera.z);
        poseStack.mulPose(orientation);
        poseStack.scale(LABEL_SCALE, -LABEL_SCALE, LABEL_SCALE);
        float x = -font.width(text) / 2.0F;
        font.drawInBatch(text, x, 0, ARGB.opaque(color), false, poseStack.last().pose(), buffers, Font.DisplayMode.SEE_THROUGH, 0x66000000,
                FULL_BRIGHT);
        poseStack.popPose();
    }

    private static void ribbon(PoseStack.Pose pose, VertexConsumer buffer, Vec3 from, Vec3 to, Vec3 camera, int color) {
        Vec3 along = to.subtract(from);
        Vec3 view = from.add(to).scale(0.5).subtract(camera);
        Vec3 side = along.cross(view);
        if (side.lengthSqr() < 1.0e-8) {
            return;
        }
        side = side.normalize().scale(LINE_WIDTH);
        int tinted = ARGB.color((int) (LINE_ALPHA * 255F), color);
        Vec3 a = from.subtract(camera);
        Vec3 b = to.subtract(camera);
        vertex(pose, buffer, a.subtract(side), tinted);
        vertex(pose, buffer, a.add(side), tinted);
        vertex(pose, buffer, b.add(side), tinted);
        vertex(pose, buffer, b.subtract(side), tinted);
    }

    private static void vertex(PoseStack.Pose pose, VertexConsumer buffer, Vec3 point, int color) {
        buffer.addVertex(pose, (float) point.x, (float) point.y, (float) point.z).setColor(color);
    }

    private static void box(PoseStack.Pose pose, VertexConsumer buffer, AABB box, Vec3 camera, int color) {
        float x0 = (float) (box.minX - camera.x);
        float y0 = (float) (box.minY - camera.y);
        float z0 = (float) (box.minZ - camera.z);
        float x1 = (float) (box.maxX - camera.x);
        float y1 = (float) (box.maxY - camera.y);
        float z1 = (float) (box.maxZ - camera.z);
        cuboid(pose, buffer, ARGB.color((int) (FILL_ALPHA * 255F), color), x0, y0, z0, x1, y1, z1);
        int edge = ARGB.color((int) (EDGE_ALPHA * 255F), color);
        float t = EDGE_WIDTH;
        for (int i = 0; i < 4; i++) {
            float ya = (i & 1) == 0 ? y0 : y1 - t;
            float za = (i & 2) == 0 ? z0 : z1 - t;
            cuboid(pose, buffer, edge, x0, ya, za, x1, ya + t, za + t);
            float xa = (i & 1) == 0 ? x0 : x1 - t;
            cuboid(pose, buffer, edge, xa, y0 + t, za, xa + t, y1 - t, za + t);
            float yb = (i & 2) == 0 ? y0 : y1 - t;
            cuboid(pose, buffer, edge, xa, yb, z0 + t, xa + t, yb + t, z1 - t);
        }
    }

    private static void cuboid(PoseStack.Pose pose, VertexConsumer buffer, int color, float x0, float y0, float z0, float x1, float y1, float z1) {
        quad(pose, buffer, color, x0, y0, z0, x0, y1, z0, x1, y1, z0, x1, y0, z0);
        quad(pose, buffer, color, x1, y0, z1, x1, y1, z1, x0, y1, z1, x0, y0, z1);
        quad(pose, buffer, color, x0, y0, z1, x0, y1, z1, x0, y1, z0, x0, y0, z0);
        quad(pose, buffer, color, x1, y0, z0, x1, y1, z0, x1, y1, z1, x1, y0, z1);
        quad(pose, buffer, color, x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0);
        quad(pose, buffer, color, x0, y0, z1, x0, y0, z0, x1, y0, z0, x1, y0, z1);
    }

    private static void quad(PoseStack.Pose pose, VertexConsumer buffer, int color,
                             float x0, float y0, float z0, float x1, float y1, float z1,
                             float x2, float y2, float z2, float x3, float y3, float z3) {
        buffer.addVertex(pose, x0, y0, z0).setColor(color);
        buffer.addVertex(pose, x1, y1, z1).setColor(color);
        buffer.addVertex(pose, x2, y2, z2).setColor(color);
        buffer.addVertex(pose, x3, y3, z3).setColor(color);
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        clear();
        close();
    }

    @SubscribeEvent
    public static void onShutdown(GameShuttingDownEvent event) {
        close();
    }

    private static void close() {
        if (renderBuffer != null) {
            renderBuffer.close();
            renderBuffer = null;
        }
    }
}
