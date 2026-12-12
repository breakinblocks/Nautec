package com.breakinblocks.nautec.client.sonar;

import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;
import com.breakinblocks.nautec.Nautec;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import com.breakinblocks.nautec.client.render.NTRenderTypes;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.util.ARGB;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@EventBusSubscriber(modid = Nautec.MODID, value = Dist.CLIENT)
public final class SonarHighlightRenderer {
    private record VisibleBox(AABB box, int color) { }
    private static final Map<VisibleBox, Float> MERGED = new HashMap<>();

    private SonarHighlightRenderer() {
    }

    @SubscribeEvent
    public static void onSubmitGeometry(SubmitCustomGeometryEvent event) {
        if (!NautecSonarManager.isActive()) {
            return;
        }
        Vec3 cameraPos = event.getLevelRenderState().cameraRenderState.pos;
        float partialTick = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
        event.getSubmitNodeCollector().submitCustomGeometry(event.getPoseStack(), NTRenderTypes.sonarHighlight(),
                (pose, buffer) -> render(pose, buffer, cameraPos, partialTick));
    }

    private static void render(PoseStack.Pose pose, VertexConsumer buffer, Vec3 cameraPos, float partialTick) {
        List<SonarScan> scans = NautecSonarManager.scans();
        if (scans.size() == 1) {
            SonarScan scan = scans.getFirst();
            float pulse = scan.pulseRadius(partialTick);
            emit(pose, buffer, cameraPos, scan.marks(), pulse, partialTick, scan.fade() * 0.45F);
            emit(pose, buffer, cameraPos, scan.hostiles(), pulse, partialTick, scan.fade() * 0.55F);
            return;
        }

        MERGED.clear();
        for (SonarScan scan : scans) {
            collect(MERGED, scan.marks(), scan.pulseRadius(partialTick), partialTick, scan.fade() * 0.45F);
            collect(MERGED, scan.hostiles(), scan.pulseRadius(partialTick), partialTick, scan.fade() * 0.55F);
        }
        for (Map.Entry<VisibleBox, Float> entry : MERGED.entrySet()) {
            VisibleBox visible = entry.getKey();
            box(pose, buffer, visible.box(), cameraPos, visible.color(), entry.getValue());
        }
        MERGED.clear();
    }

    private static void emit(PoseStack.Pose pose, VertexConsumer buffer, Vec3 cameraPos, List<NautecSonarManager.Mark> marks,
                             float pulse, float partialTick, float alpha) {
        for (NautecSonarManager.Mark mark : marks) {
            if (mark.revealAt() <= pulse) {
                box(pose, buffer, mark.interpolatedBox(partialTick), cameraPos, mark.color(), alpha);
            }
        }
    }

    private static void collect(Map<VisibleBox, Float> boxes, List<NautecSonarManager.Mark> marks,
                                float pulse, float partialTick, float alpha) {
        for (NautecSonarManager.Mark mark : marks) {
            if (mark.revealAt() <= pulse) {
                boxes.merge(new VisibleBox(mark.interpolatedBox(partialTick), mark.color()), alpha, Math::max);
            }
        }
    }


    private static void box(PoseStack.Pose pose, VertexConsumer buffer, AABB box, Vec3 cameraPos, int color, float alpha) {
        int tinted = ARGB.color((int) (alpha * 255F), color);

        float x0 = (float) (box.minX - cameraPos.x);
        float y0 = (float) (box.minY - cameraPos.y);
        float z0 = (float) (box.minZ - cameraPos.z);
        float x1 = (float) (box.maxX - cameraPos.x);
        float y1 = (float) (box.maxY - cameraPos.y);
        float z1 = (float) (box.maxZ - cameraPos.z);

        quad(pose, buffer, tinted, x0, y0, z0, x0, y1, z0, x1, y1, z0, x1, y0, z0);
        quad(pose, buffer, tinted, x1, y0, z1, x1, y1, z1, x0, y1, z1, x0, y0, z1);
        quad(pose, buffer, tinted, x0, y0, z1, x0, y1, z1, x0, y1, z0, x0, y0, z0);
        quad(pose, buffer, tinted, x1, y0, z0, x1, y1, z0, x1, y1, z1, x1, y0, z1);
        quad(pose, buffer, tinted, x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0);
        quad(pose, buffer, tinted, x0, y0, z1, x0, y0, z0, x1, y0, z0, x1, y0, z1);
    }

    private static void quad(PoseStack.Pose pose, VertexConsumer buffer, int color,
                             float x0, float y0, float z0, float x1, float y1, float z1,
                             float x2, float y2, float z2, float x3, float y3, float z3) {
        buffer.addVertex(pose, x0, y0, z0).setUv(0F, 0F).setColor(color);
        buffer.addVertex(pose, x1, y1, z1).setUv(0F, 1F).setColor(color);
        buffer.addVertex(pose, x2, y2, z2).setUv(1F, 1F).setColor(color);
        buffer.addVertex(pose, x3, y3, z3).setUv(1F, 0F).setColor(color);
    }
}
