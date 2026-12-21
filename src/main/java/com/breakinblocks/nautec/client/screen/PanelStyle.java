package com.breakinblocks.nautec.client.screen;

import com.breakinblocks.nautec.api.client.screen.NTGui;
import com.breakinblocks.nautec.Nautec;
import net.minecraft.Util;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

public final class PanelStyle {
    public static final int PANEL = 0xFFC8C7B3;
    public static final int PANEL_LIGHT = 0xFFE7E7D6;
    public static final int OUTLINE = 0xFF070707;
    public static final int SLOT_EDGE = 0xFF1E2221;
    public static final int SLOT_FILL = 0xFF45504A;
    public static final int GHOST_FILL = 0xFF2F3A35;
    public static final int SCREEN_FILL = 0xFF16201F;
    public static final int SCREEN_EDGE = 0xFF2E3A37;
    public static final int LABEL = 0xFF404040;
    public static final int READOUT = 0xFFB3FCFF;
    public static final int READOUT_DIM = 0xFF6FA6A8;
    public static final int ENERGY_FILL = 0xFFD8443C;
    public static final int ENERGY_SHINE = 0xFFF29A8C;
    public static final int SEND_COLOR = 0xFF2E7D4F;
    public static final int SEND_HOVER = 0xFF3C9A63;
    public static final int RECEIVE_COLOR = 0xFF2F5C8C;
    public static final int RECEIVE_HOVER = 0xFF3C73A8;
    public static final int NEUTRAL = 0xFF45504A;
    public static final int NEUTRAL_HOVER = 0xFF5A6A62;
    public static final int DANGER = 0xFF8C2F2F;
    public static final int DANGER_HOVER = 0xFFA83C3C;
    public static final int ONLINE = 0xFF5FE8B0;
    public static final int OFFLINE = 0xFFE36A5C;
    public static final int WARNING = 0xFFE8C35F;
    public static final int TICK = 0xB016201F;
    public static final int GHOST_FADE = 0xA045504A;
    public static final int TEXT_GAP = 6;

    public static final ResourceLocation BACTERIA_SLOT = Nautec.rl("container/bacteria_slot");
    public static final ResourceLocation ICON_NUTRIENT = Nautec.rl("container/icons/nutrient");
    public static final ResourceLocation ICON_UPGRADE = Nautec.rl("container/icons/upgrade");
    public static final ResourceLocation ICON_CLAW = Nautec.rl("container/icons/claw");
    public static final ResourceLocation ICON_PETRI_DISH = Nautec.rl("container/icons/petri_dish");
    public static final ResourceLocation ICON_WHISK = Nautec.rl("container/icons/whisk");

    private PanelStyle() {
    }

    public static void panel(GuiGraphics graphics, int x, int y, int width, int height) {
        graphics.fill(x, y, x + width, y + height, OUTLINE);
        graphics.fill(x + 1, y + 1, x + width - 1, y + height - 1, PANEL_LIGHT);
        graphics.fill(x + 3, y + 3, x + width - 1, y + height - 1, PANEL);
    }

    public static void screen(GuiGraphics graphics, int x, int y, int width, int height) {
        graphics.fill(x - 1, y - 1, x + width + 1, y + height + 1, OUTLINE);
        graphics.fill(x, y, x + width, y + height, SCREEN_EDGE);
        graphics.fill(x + 1, y + 1, x + width - 1, y + height - 1, SCREEN_FILL);
    }

    public static void slot(GuiGraphics graphics, int x, int y) {
        slot(graphics, x, y, SLOT_FILL);
    }

    public static void slot(GuiGraphics graphics, int x, int y, int fill) {
        graphics.fill(x - 1, y - 1, x + 17, y + 17, SLOT_EDGE);
        graphics.fill(x, y, x + 16, y + 16, fill);
    }

    public static void bacteriaSlot(GuiGraphics graphics, int x, int y) {
        NTGui.blitSprite(graphics, BACTERIA_SLOT, x, y, 18, 18);
    }

    public static void tank(GuiGraphics graphics, int x, int y, int width, int height) {
        graphics.fill(x - 1, y - 1, x + width + 1, y + height + 1, SLOT_EDGE);
        graphics.fill(x, y, x + width, y + height, SCREEN_FILL);
    }

    public static void tankTicks(GuiGraphics graphics, int x, int y, int width, int height) {
        for (int ty = y + height - 4; ty > y; ty -= 4) {
            int length = (y + height - ty) % 8 == 0 ? 5 : 3;
            graphics.fill(x + width - length, ty, x + width, ty + 1, TICK);
        }
    }

    public static void icon(GuiGraphics graphics, ResourceLocation sprite, int x, int y, int width, int height) {
        NTGui.blitSprite(graphics, sprite, x, y, width, height);
    }

    public static void bar(GuiGraphics graphics, int x, int y, int width, int height, float fraction, int fill, int shine) {
        graphics.fill(x - 1, y - 1, x + width + 1, y + height + 1, SLOT_EDGE);
        graphics.fill(x, y, x + width, y + height, SCREEN_FILL);
        int filled = Math.round(height * Math.max(0F, Math.min(1F, fraction)));
        if (filled > 0) {
            graphics.fill(x, y + height - filled, x + width, y + height, fill);
            graphics.fill(x, y + height - filled, x + 1, y + height, shine);
        }
    }

    public static void scrollingText(GuiGraphics graphics, Font font, Component text, int x, int y, int width, int color) {
        scrollingText(graphics, font, text, x, y, width, color, false);
    }

    public static void fittedText(GuiGraphics graphics, Font font, Component text, int left, int right, int y, int color, boolean centered) {
        fittedText(graphics, font, text, left, right, y, color, centered, false);
    }

    public static void fittedText(GuiGraphics graphics, Font font, Component text, int left, int right, int y, int color, boolean centered,
                                  boolean shadow) {
        int room = right - left;
        int textWidth = font.width(text);
        if (textWidth > room) {
            scrollingText(graphics, font, text, left, y, room, color, shadow);
            return;
        }
        graphics.drawString(font, text, centered ? left + (room - textWidth) / 2 : right - textWidth, y, color, shadow);
    }

    public static int sideRoom(Font font, Component left, Component right, int room) {
        return Math.max(0, Math.min(font.width(right), Math.max(room / 2, room - font.width(left) - TEXT_GAP)));
    }

    public static void pairedText(GuiGraphics graphics, Font font, Component left, @Nullable Component right, int x, int rightEdge, int y,
                                  int leftColor, int rightColor) {
        int room = rightEdge - x;
        if (right == null) {
            scrollingText(graphics, font, left, x, y, room, leftColor, false);
            return;
        }
        int rightRoom = sideRoom(font, left, right, room);
        scrollingText(graphics, font, left, x, y, Math.max(0, room - rightRoom - TEXT_GAP), leftColor, false);
        fittedText(graphics, font, right, rightEdge - rightRoom, rightEdge, y, rightColor, false, false);
    }

    public static void scrollingText(GuiGraphics graphics, Font font, Component text, int x, int y, int width, int color, boolean shadow) {
        int textWidth = font.width(text);
        if (textWidth <= width) {
            graphics.drawString(font, text, x, y, color, shadow);
            return;
        }
        int overflow = textWidth - width;
        double period = Math.max(overflow * 0.5, 3.0);
        double phase = Math.sin(Math.PI / 2 * Math.cos(Math.PI * 2 * (Util.getMillis() / 1000.0) / period)) / 2 + 0.5;
        int offset = (int) Math.round(Mth.lerp(phase, 0.0, overflow));
        Matrix4f pose = graphics.pose().last().pose();
        int shiftX = Math.round(pose.m30());
        int shiftY = Math.round(pose.m31());
        graphics.enableScissor(x + shiftX, y - 1 + shiftY, x + width + shiftX, y + font.lineHeight + (shadow ? 1 : 0) + shiftY);
        graphics.drawString(font, text, x - offset, y, color, shadow);
        graphics.disableScissor();
    }

    public static boolean inside(double mouseX, double mouseY, int x, int y, int width, int height) {
        return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
    }
}
