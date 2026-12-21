package com.breakinblocks.nautec.compat.jei;

import com.breakinblocks.nautec.client.screen.ExperienceDistributorScreen;
import mezz.jei.api.gui.handlers.IGuiContainerHandler;
import net.minecraft.client.renderer.Rect2i;

import java.util.List;

public final class ExperienceDistributorJeiHandler implements IGuiContainerHandler<ExperienceDistributorScreen> {
    @Override
    public List<Rect2i> getGuiExtraAreas(ExperienceDistributorScreen screen) {
        return screen.extraAreas();
    }
}
