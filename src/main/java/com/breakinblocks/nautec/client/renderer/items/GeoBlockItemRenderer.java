package com.breakinblocks.nautec.client.renderer.items;

import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.GeoItemRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.RenderPassInfo;
import net.minecraft.world.item.Item;

public class GeoBlockItemRenderer<T extends Item & GeoAnimatable> extends GeoItemRenderer<T> {
    public GeoBlockItemRenderer(GeoModel<T> model) {
        super(model);
    }

    @Override
    public void adjustRenderPose(RenderPassInfo<GeoRenderState> renderPassInfo) {
        renderPassInfo.poseStack().translate(0.5F, 0.0F, 0.5F);
    }
}
