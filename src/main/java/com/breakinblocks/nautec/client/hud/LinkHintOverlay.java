package com.breakinblocks.nautec.client.hud;

import com.breakinblocks.nautec.client.screen.PanelStyle;
import com.breakinblocks.nautec.content.distributor.DistributorLinking;
import com.breakinblocks.nautec.content.distributor.LinkHost;
import net.minecraft.ChatFormatting;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import java.util.List;

public final class LinkHintOverlay {
    private static final int PREFERRED_WIDTH = 240;
    private static final int SIDE_MARGIN = 12;
    private static final int LINE_HEIGHT = 10;
    private static final int PADDING = 4;
    private static final int ABOVE_BOTTOM = 80;
    private static final int CROSSHAIR_CLEARANCE = 12;
    private static final int BACKDROP = 0xC0101614;

    private LinkHintOverlay() {
    }

    public static void render(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null || minecraft.gui.hud.isHidden() || minecraft.gui.screen() != null) {
            return;
        }
        GlobalPos host = DistributorLinking.clientPending(player);
        if (host == null) {
            return;
        }
        String hint = player.level().getBlockEntity(host.pos()) instanceof LinkHost linkHost ? linkHost.linkHint() : "nautec.distributor.link.hint";
        Font font = minecraft.font;
        Component text = Component.translatable("nautec.distributor.link.hint.title").withStyle(ChatFormatting.AQUA)
                .append(Component.literal(" ").append(Component.translatable(hint).withStyle(ChatFormatting.WHITE)));
        int widest = graphics.guiWidth() - (SIDE_MARGIN + PADDING) * 2;
        int bottom = graphics.guiHeight() - ABOVE_BOTTOM;
        int maxLines = Math.max(1, (bottom - PADDING * 2 - graphics.guiHeight() / 2 - CROSSHAIR_CLEARANCE) / LINE_HEIGHT);
        List<FormattedCharSequence> lines = font.split(text, Math.min(PREFERRED_WIDTH, widest));
        if (lines.size() > maxLines) {
            lines = font.split(text, widest);
        }
        int count = Math.min(lines.size(), maxLines);
        int width = 0;
        for (int i = 0; i < count; i++) {
            width = Math.max(width, font.width(lines.get(i)));
        }
        int centerX = graphics.guiWidth() / 2;
        int top = bottom - PADDING - count * LINE_HEIGHT;
        graphics.fill(centerX - width / 2 - PADDING, top - PADDING, centerX + (width + 1) / 2 + PADDING, bottom, BACKDROP);
        for (int i = 0; i < count; i++) {
            FormattedCharSequence line = lines.get(i);
            graphics.text(font, line, centerX - font.width(line) / 2, top + i * LINE_HEIGHT, PanelStyle.READOUT, false);
        }
    }
}
