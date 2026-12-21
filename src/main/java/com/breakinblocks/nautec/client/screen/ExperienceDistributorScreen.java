package com.breakinblocks.nautec.client.screen;

import com.breakinblocks.nautec.client.render.LinkHighlights;
import com.breakinblocks.nautec.content.experience.ExperienceLink;
import com.breakinblocks.nautec.content.experience.ExperienceMath;
import com.breakinblocks.nautec.content.experience.ExperiencePoolView;
import com.breakinblocks.nautec.content.menus.ExperienceDistributorMenu;
import com.breakinblocks.nautec.network.ExperienceDistributorActionPayload;
import com.breakinblocks.nautec.utils.NumberText;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ExperienceDistributorScreen extends AbstractContainerScreen<ExperienceDistributorMenu> {
    private static final int MIN_WIDTH = 176;
    private static final int MAX_WIDTH = 204;
    private static final int IMAGE_HEIGHT = 120;
    private static final int MARGIN = 8;
    private static final int LABEL_GAP = 6;
    private static final int READOUT_X = MARGIN;
    private static final int READOUT_Y = 19;
    private static final int READOUT_HEIGHT = 36;
    private static final int READOUT_PAD = 5;
    private static final int VALUE_GAP = 6;
    private static final int MIN_BAR = 24;
    private static final int BAR_HEIGHT = 5;
    private static final int XP_FILL = 0xFF8FE85B;
    private static final int XP_SHINE = 0xFFD7F7A0;
    private static final int TABLE_TEXT = 0xFFC79BFF;
    private static final int ROW_RETRIEVE = 62;
    private static final int ROW_STORE = 80;
    private static final int ROW_LEVEL = 98;
    private static final int MIN_BUTTON = 28;
    private static final int BUTTON_HEIGHT = 14;
    private static final int BUTTON_GAP = 2;
    private static final int PRESET_LEVEL = 30;
    private static final int SCREEN_EDGE = 2;
    private static final int PANEL_GAP = 2;
    private static final int PANEL_WIDTH = 124;
    private static final int MAX_PANEL_WIDTH = 164;
    private static final int LINKS_PAD = 6;
    private static final int LIST_X = 6;
    private static final int LIST_Y = 18;
    private static final int ROW_HEIGHT = 20;
    private static final int ROWS = 4;
    private static final int LIST_HEIGHT = ROWS * ROW_HEIGHT;
    private static final int ROW_ICONS = 24;
    private static final int ROW_TEXT_X = 21;
    private static final int HINT_Y = 17;
    private static final int ROW_HOVER = 0xFF2A3634;
    private static final String[] ROW_LABELS = {
            "nautec.experience_distributor.retrieve",
            "nautec.experience_distributor.store",
            "nautec.experience_distributor.level"
    };

    private static boolean panelOpen;

    private record Action(NTPanelButton button, int action, int value) {
    }

    private final List<Action> actions = new ArrayList<>();
    private @Nullable EditBox levelBox;
    private @Nullable NTPanelButton setButton;
    private @Nullable NTPanelButton showButton;
    private String levelDraft = "";
    private int scroll;
    private boolean openedForEmpty;
    private final int labelWidth;
    private final int buttonX;
    private final int buttonWidth;
    private final int readoutWidth;
    private int linksWidth;
    private int panelWidth = PANEL_WIDTH;
    private int listWidth = PANEL_WIDTH - LIST_X * 2;

    public ExperienceDistributorScreen(ExperienceDistributorMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, measuredWidth(Minecraft.getInstance().font, title), IMAGE_HEIGHT);
        this.titleLabelY = 6;
        int rowSpace = this.imageWidth - MARGIN * 2 - LABEL_GAP - BUTTON_GAP * 2;
        int labels = Math.min(widestLabel(Minecraft.getInstance().font), rowSpace - MIN_BUTTON * 3);
        this.buttonWidth = (rowSpace - labels) / 3;
        this.buttonX = this.imageWidth - MARGIN - this.buttonWidth * 3 - BUTTON_GAP * 2;
        this.labelWidth = this.buttonX - LABEL_GAP - MARGIN;
        this.readoutWidth = this.imageWidth - MARGIN * 2;
    }

    private static int widestLabel(Font font) {
        int width = 0;
        for (String key : ROW_LABELS) {
            width = Math.max(width, font.width(Component.translatable(key)));
        }
        return width;
    }

    private static int widestButton(Font font) {
        int width = Math.max(font.width("10"), font.width(Integer.toString(PRESET_LEVEL)));
        width = Math.max(width, font.width(Component.translatable("nautec.experience_distributor.all")));
        width = Math.max(width, font.width(Component.translatable("nautec.experience_distributor.set")));
        return Math.max(MIN_BUTTON, width + 8);
    }

    private static int linksWidth(Font font) {
        return font.width(Component.translatable("nautec.experience_distributor.links", "88")) + LINKS_PAD;
    }

    private static int measuredWidth(Font font, Component title) {
        int rows = MARGIN * 2 + widestLabel(font) + LABEL_GAP + widestButton(font) * 3 + BUTTON_GAP * 2;
        int header = MARGIN * 2 + font.width(title) + LABEL_GAP + linksWidth(font);
        return Mth.clamp(Math.max(rows, header), MIN_WIDTH, MAX_WIDTH);
    }

    private List<ExperienceLink> links() {
        return this.menu.blockEntity.getLinks();
    }

    private ExperiencePoolView view() {
        return this.menu.blockEntity.view();
    }

    private int level() {
        LocalPlayer player = this.minecraft.player;
        return player == null ? 0 : player.experienceLevel;
    }

    private float progress() {
        LocalPlayer player = this.minecraft.player;
        return player == null ? 0 : player.experienceProgress;
    }

    private long current() {
        return ExperienceMath.pointsOf(level(), progress());
    }

    private long settled(int action, int value) {
        ExperiencePoolView view = view();
        return ExperienceMath.settle(current(), ExperienceMath.target(action, value, level(), progress()), view.storedPoints(), view.roomPoints());
    }

    private int panelX() {
        return this.leftPos + this.imageWidth + PANEL_GAP;
    }

    public List<Rect2i> extraAreas() {
        return panelOpen ? List.of(new Rect2i(panelX(), this.topPos, this.panelWidth, this.imageHeight)) : List.of();
    }

    @Override
    protected void init() {
        super.init();
        if (!openedForEmpty && links().isEmpty()) {
            panelOpen = true;
        }
        openedForEmpty = true;
        int beside = this.width - (this.leftPos + this.imageWidth + PANEL_GAP) - SCREEN_EDGE;
        int most = this.width - this.imageWidth - PANEL_GAP - SCREEN_EDGE * 2;
        this.panelWidth = Math.min(most, Mth.clamp(beside, PANEL_WIDTH, MAX_PANEL_WIDTH));
        this.listWidth = this.panelWidth - LIST_X * 2;
        if (panelOpen) {
            int combined = this.imageWidth + PANEL_GAP + this.panelWidth;
            this.leftPos = Math.max(SCREEN_EDGE, Math.min(this.leftPos, this.width - combined - SCREEN_EDGE));
        }
        this.linksWidth = Math.min(this.imageWidth / 2, linksWidth(this.font));
        actions.clear();
        int x = this.leftPos + this.buttonX;
        int step = this.buttonWidth + BUTTON_GAP;
        addAction(x, ROW_RETRIEVE, Component.literal("1"), ExperienceMath.RETRIEVE, 1, true);
        addAction(x + step, ROW_RETRIEVE, Component.literal("10"), ExperienceMath.RETRIEVE, 10, true);
        addAction(x + step * 2, ROW_RETRIEVE, Component.translatable("nautec.experience_distributor.all"), ExperienceMath.RETRIEVE_ALL, 0, true);
        addAction(x, ROW_STORE, Component.literal("1"), ExperienceMath.STORE, 1, false);
        addAction(x + step, ROW_STORE, Component.literal("10"), ExperienceMath.STORE, 10, false);
        addAction(x + step * 2, ROW_STORE, Component.translatable("nautec.experience_distributor.all"), ExperienceMath.STORE_ALL, 0, false);

        this.levelBox = new EditBox(this.font, x + 4, this.topPos + ROW_LEVEL + 3, this.buttonWidth - 6, BUTTON_HEIGHT - 4,
                Component.translatable("nautec.experience_distributor.level")) {
            @Override
            public void insertText(String input) {
                if (input.chars().allMatch(Character::isDigit)) {
                    super.insertText(input);
                }
            }
        };
        this.levelBox.setBordered(false);
        this.levelBox.setTextColor(PanelStyle.READOUT);
        this.levelBox.setMaxLength(5);
        this.levelBox.setValue(levelDraft);
        this.levelBox.setResponder(value -> levelDraft = value);
        addRenderableWidget(this.levelBox);
        this.setButton = addRenderableWidget(new NTPanelButton(this.font, x + step, this.topPos + ROW_LEVEL, this.buttonWidth, BUTTON_HEIGHT,
                () -> Component.translatable("nautec.experience_distributor.set"), () -> PanelStyle.NEUTRAL, () -> PanelStyle.NEUTRAL_HOVER,
                () -> send(ExperienceMath.SET_LEVEL, typedLevel())));
        NTPanelButton preset = addRenderableWidget(new NTPanelButton(this.font, x + step * 2, this.topPos + ROW_LEVEL, this.buttonWidth, BUTTON_HEIGHT,
                () -> Component.literal(Integer.toString(PRESET_LEVEL)), () -> PanelStyle.NEUTRAL, () -> PanelStyle.NEUTRAL_HOVER,
                () -> send(ExperienceMath.SET_LEVEL, PRESET_LEVEL)));
        actions.add(new Action(preset, ExperienceMath.SET_LEVEL, PRESET_LEVEL));

        addRenderableWidget(new NTPanelButton(this.font, this.leftPos + this.imageWidth - MARGIN - this.linksWidth, this.topPos + 4, this.linksWidth, 12,
                () -> Component.translatable("nautec.experience_distributor.links", links().size()),
                () -> panelOpen ? PanelStyle.RECEIVE_COLOR : PanelStyle.NEUTRAL,
                () -> panelOpen ? PanelStyle.RECEIVE_HOVER : PanelStyle.NEUTRAL_HOVER, this::togglePanel));
        this.showButton = addRenderableWidget(new NTPanelButton(this.font, panelX() + LIST_X, this.topPos + LIST_Y + LIST_HEIGHT + 5, this.listWidth, BUTTON_HEIGHT,
                () -> Component.translatable("nautec.experience_distributor.show"), () -> PanelStyle.NEUTRAL, () -> PanelStyle.NEUTRAL_HOVER,
                () -> showInWorld(LinkHighlights.ALL)));
        this.showButton.visible = panelOpen;
        refresh();
    }

    private void addAction(int x, int row, Component label, int action, int value, boolean retrieve) {
        NTPanelButton button = addRenderableWidget(new NTPanelButton(this.font, x, this.topPos + row, this.buttonWidth, BUTTON_HEIGHT, () -> label,
                () -> retrieve ? PanelStyle.SEND_COLOR : PanelStyle.RECEIVE_COLOR,
                () -> retrieve ? PanelStyle.SEND_HOVER : PanelStyle.RECEIVE_HOVER,
                () -> send(action, value)));
        actions.add(new Action(button, action, value));
    }

    private void togglePanel() {
        panelOpen = !panelOpen;
        rebuildWidgets();
    }

    private void send(int action, int value) {
        ClientPacketDistributor.sendToServer(new ExperienceDistributorActionPayload(this.menu.containerId, action, value));
    }

    private int typedLevel() {
        if (levelDraft.isEmpty()) {
            return -1;
        }
        try {
            return Integer.parseInt(levelDraft);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private void showInWorld(int index) {
        ClientLevel level = this.minecraft.level;
        if (level != null) {
            LinkHighlights.show(level, this.menu.blockEntity.getBlockPos(), index);
        }
        onClose();
    }

    private void refresh() {
        long current = current();
        for (Action action : actions) {
            action.button().active = settled(action.action(), action.value()) != current;
        }
        if (this.setButton != null) {
            int typed = typedLevel();
            this.setButton.active = typed >= 0 && settled(ExperienceMath.SET_LEVEL, typed) != current;
        }
        if (this.showButton != null) {
            this.showButton.active = !links().isEmpty();
        }
        scroll = Mth.clamp(scroll, 0, Math.max(0, links().size() - ROWS));
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        refresh();
    }

    private long previewTarget() {
        for (Action action : actions) {
            if (action.button().active && action.button().isHovered()) {
                return settled(action.action(), action.value());
            }
        }
        if (this.setButton != null && this.setButton.active && this.setButton.isHovered()) {
            return settled(ExperienceMath.SET_LEVEL, typedLevel());
        }
        return -1;
    }


    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        PanelStyle.panel(graphics, this.leftPos, this.topPos, this.imageWidth, this.imageHeight);
        PanelStyle.screen(graphics, this.leftPos + READOUT_X, this.topPos + READOUT_Y, this.readoutWidth, READOUT_HEIGHT);
        int boxX = this.leftPos + this.buttonX;
        int boxY = this.topPos + ROW_LEVEL;
        graphics.fill(boxX, boxY, boxX + this.buttonWidth, boxY + BUTTON_HEIGHT, PanelStyle.OUTLINE);
        graphics.fill(boxX + 1, boxY + 1, boxX + this.buttonWidth - 1, boxY + BUTTON_HEIGHT - 1, PanelStyle.SCREEN_FILL);
        if (panelOpen) {
            PanelStyle.panel(graphics, panelX(), this.topPos, this.panelWidth, this.imageHeight);
            PanelStyle.screen(graphics, panelX() + LIST_X, this.topPos + LIST_Y, this.listWidth, LIST_HEIGHT);
        }
    }

    @Override
    public void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractContents(graphics, mouseX, mouseY, partialTick);
        int left = this.leftPos + MARGIN;
        PanelStyle.scrollingText(graphics, this.font, this.title, left, this.topPos + this.titleLabelY,
                this.imageWidth - MARGIN * 2 - this.linksWidth - LABEL_GAP, PanelStyle.LABEL);
        int[] rows = {ROW_RETRIEVE, ROW_STORE, ROW_LEVEL};
        for (int i = 0; i < rows.length; i++) {
            PanelStyle.scrollingText(graphics, this.font, Component.translatable(ROW_LABELS[i]), left, this.topPos + rows[i] + 3, this.labelWidth, PanelStyle.LABEL);
        }
        readout(graphics);
        if (panelOpen) {
            list(graphics, mouseX, mouseY);
        }
    }

    private void readout(GuiGraphicsExtractor graphics) {
        ExperiencePoolView view = view();
        int x = this.leftPos + READOUT_X;
        int y = this.topPos + READOUT_Y;
        int left = x + READOUT_PAD;
        int right = x + this.readoutWidth - READOUT_PAD;
        long current = current();
        long preview = previewTarget();
        boolean previewing = preview >= 0 && preview != current;
        long stored = previewing ? view.storedPoints() - (preview - current) : view.storedPoints();
        int valueColor = previewing ? PanelStyle.WARNING : PanelStyle.READOUT;

        Component storedLabel = Component.translatable("nautec.experience_distributor.stored");
        graphics.text(this.font, storedLabel, left, y + 6, PanelStyle.READOUT_DIM, false);
        int valueLeft = left + this.font.width(storedLabel) + VALUE_GAP + 2;
        if (links().isEmpty()) {
            PanelStyle.fittedText(graphics, this.font, Component.translatable("nautec.experience_distributor.unlinked"), valueLeft, right, y + 6, PanelStyle.WARNING, false);
        } else {
            int room = right - valueLeft;
            long levelCount = ExperienceMath.levelFor(stored);
            Component points = Component.translatable("nautec.experience_distributor.points", NumberText.full(stored));
            Component levels = Component.translatable("nautec.experience_distributor.levels", NumberText.full(levelCount));
            if (this.font.width(points) + VALUE_GAP + this.font.width(levels) > room) {
                points = Component.translatable("nautec.experience_distributor.points", NumberText.compact(stored));
            }
            if (this.font.width(points) + VALUE_GAP + this.font.width(levels) > room) {
                levels = Component.translatable("nautec.experience_distributor.levels", NumberText.compact(levelCount));
            }
            int pointsRight = right;
            if (this.font.width(points) + VALUE_GAP + this.font.width(levels) <= room) {
                graphics.text(this.font, levels, right - this.font.width(levels), y + 6, PanelStyle.READOUT_DIM, false);
                pointsRight = right - this.font.width(levels) - VALUE_GAP;
            }
            PanelStyle.fittedText(graphics, this.font, points, valueLeft, pointsRight, y + 6, valueColor, false);
        }

        Component you = Component.translatable("nautec.experience_distributor.you");
        graphics.text(this.font, you, left, y + 21, PanelStyle.READOUT_DIM, false);
        int shownLevel = previewing ? (int) ExperienceMath.levelFor(preview) : level();
        float shownProgress = previewing
                ? (preview - ExperienceMath.pointsAtLevel(shownLevel)) / (float) ExperienceMath.pointsToNext(shownLevel)
                : progress();
        String from = NumberText.full(level());
        String to = NumberText.full(shownLevel);
        Component now = Component.translatable("nautec.experience_distributor.level_now", to);
        Component change = Component.translatable("nautec.experience_distributor.level_change", from, to);
        int barLeft = left + this.font.width(you) + VALUE_GAP;
        int space = right - barLeft;
        if (space - this.font.width(change) - VALUE_GAP < MIN_BAR) {
            change = Component.translatable("nautec.experience_distributor.level_change.short", from, to);
        }
        Component levelText = previewing ? change : now;
        int reserved = Math.max(this.font.width(now), this.font.width(change));
        int barWidth = space - reserved - VALUE_GAP;
        int textLeft = barLeft;
        if (barWidth >= MIN_BAR) {
            int barY = y + 22;
            graphics.fill(barLeft - 1, barY - 1, barLeft + barWidth + 1, barY + BAR_HEIGHT + 1, PanelStyle.SLOT_EDGE);
            graphics.fill(barLeft, barY, barLeft + barWidth, barY + BAR_HEIGHT, 0xFF0B1413);
            int filled = Math.round(barWidth * Mth.clamp(shownProgress, 0F, 1F));
            if (filled > 0) {
                graphics.fill(barLeft, barY, barLeft + filled, barY + BAR_HEIGHT, XP_FILL);
                graphics.fill(barLeft, barY, barLeft + filled, barY + 1, XP_SHINE);
            }
            textLeft = barLeft + barWidth + VALUE_GAP;
        }
        PanelStyle.fittedText(graphics, this.font, levelText, textLeft, right, y + 21, valueColor, false);
    }

    private int rowWidth() {
        return this.listWidth;
    }

    private void list(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        List<ExperienceLink> links = links();
        ExperiencePoolView view = view();
        int lx = panelX() + LIST_X;
        int ly = this.topPos + LIST_Y;
        PanelStyle.fittedText(graphics, this.font, Component.translatable("nautec.experience_distributor.linked_tanks"),
                panelX() + LIST_X, panelX() + this.panelWidth - LIST_X, this.topPos + 6, PanelStyle.LABEL, true);
        if (links.isEmpty()) {
            PanelStyle.scrollingText(graphics, this.font, Component.translatable("nautec.distributor.empty"), lx + 4, ly + 4, this.listWidth - 8, PanelStyle.READOUT);
            List<FormattedCharSequence> hint = this.font.split(Component.translatable("nautec.experience_distributor.empty.hint"), this.listWidth - 8);
            int shown = Math.min(hint.size(), (LIST_HEIGHT - HINT_Y - 2) / 10);
            for (int i = 0; i < shown; i++) {
                graphics.text(this.font, hint.get(i), lx + 4, ly + HINT_Y + i * 10, PanelStyle.READOUT_DIM, false);
            }
            return;
        }
        List<Component> tooltip = new ArrayList<>();
        int width = rowWidth();
        for (int row = 0; row < ROWS && row + scroll < links.size(); row++) {
            int index = row + scroll;
            ExperienceLink link = links.get(index);
            int y = ly + row * ROW_HEIGHT;
            boolean hover = inside(mouseX, mouseY, lx, y, width, ROW_HEIGHT);
            if (hover) {
                graphics.fill(lx, y, lx + width, y + ROW_HEIGHT, ROW_HOVER);
            }
            BlockState state = this.minecraft.level.getBlockState(link.pos());
            byte status = view.state(index);
            boolean table = status == ExperiencePoolView.TABLE;
            boolean online = status == ExperiencePoolView.ONLINE || table;
            graphics.item(state.getCloneItemStack(this.minecraft.level, link.pos(), false), lx + 2, y + 2);
            Component name = state.isAir() ? Component.translatable("nautec.distributor.missing") : state.getBlock().getName();
            int textWidth = width - ROW_TEXT_X - ROW_ICONS;
            PanelStyle.scrollingText(graphics, this.font, name, lx + ROW_TEXT_X, y + 2, textWidth, online ? PanelStyle.READOUT : PanelStyle.OFFLINE);
            Component detail = switch (status) {
                case ExperiencePoolView.UNLOADED -> Component.translatable("nautec.experience_distributor.link.unloaded");
                case ExperiencePoolView.MISSING -> Component.translatable("nautec.experience_distributor.link.missing");
                case ExperiencePoolView.TABLE -> Component.translatable("nautec.experience_distributor.link.table");
                default -> Component.translatable("nautec.experience_distributor.points", NumberText.compact(view.amount(index) / view.ratio()));
            };
            PanelStyle.scrollingText(graphics, this.font, detail, lx + ROW_TEXT_X, y + 11, textWidth,
                    table ? TABLE_TEXT : online ? (view.amount(index) > 0 ? XP_FILL : PanelStyle.READOUT_DIM) : PanelStyle.OFFLINE);
            boolean overLocate = inside(mouseX, mouseY, lx + width - 22, y + 5, 9, 10);
            boolean overUnlink = inside(mouseX, mouseY, lx + width - 11, y + 5, 9, 10);
            crosshair(graphics, lx + width - 20, y + 7, overLocate ? PanelStyle.READOUT : PanelStyle.READOUT_DIM);
            graphics.text(this.font, "x", lx + width - 9, y + 6, overUnlink ? PanelStyle.OFFLINE : PanelStyle.READOUT_DIM, false);
            if (overUnlink) {
                tooltip.add(Component.translatable("nautec.distributor.unlink"));
            } else if (overLocate) {
                tooltip.add(Component.translatable("nautec.experience_distributor.locate"));
            } else if (hover) {
                BlockPos pos = link.pos();
                tooltip.add(name);
                if (table) {
                    tooltip.add(Component.translatable("nautec.experience_distributor.link.table.tooltip").withStyle(ChatFormatting.LIGHT_PURPLE));
                } else if (online) {
                    tooltip.add(Component.translatable("nautec.experience_distributor.points", NumberText.full(view.amount(index) / view.ratio()))
                            .withStyle(ChatFormatting.GREEN));
                }
                tooltip.add(Component.translatable("nautec.distributor.link.where", pos.getX(), pos.getY(), pos.getZ(),
                        Component.translatable("nautec.distributor.face." + link.face().getSerializedName())).withStyle(ChatFormatting.GRAY));
                tooltip.add(Component.translatable("nautec.distributor.link.distance",
                        String.format(Locale.ROOT, "%.1f", Math.sqrt(pos.distSqr(this.menu.blockEntity.getBlockPos())))).withStyle(ChatFormatting.GRAY));
            }
        }
        if (links.size() > ROWS) {
            int maxScroll = links.size() - ROWS;
            int bx = lx + this.listWidth - 2;
            int thumbHeight = Math.max(8, LIST_HEIGHT * ROWS / links.size());
            int thumbY = ly + (LIST_HEIGHT - thumbHeight) * scroll / maxScroll;
            graphics.fill(bx, thumbY, bx + 2, thumbY + thumbHeight, PanelStyle.READOUT_DIM);
        }
        if (!tooltip.isEmpty()) {
            graphics.setComponentTooltipForNextFrame(this.font, tooltip, mouseX, mouseY);
        }
    }

    private static void crosshair(GuiGraphicsExtractor graphics, int x, int y, int color) {
        graphics.fill(x + 2, y, x + 3, y + 5, color);
        graphics.fill(x, y + 2, x + 5, y + 3, color);
    }

    private static boolean inside(double mouseX, double mouseY, int x, int y, int width, int height) {
        return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
    }

    @Override
    protected void extractTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        super.extractTooltip(graphics, mouseX, mouseY);
        ExperiencePoolView view = view();
        if (!links().isEmpty() && inside(mouseX, mouseY, this.leftPos + READOUT_X, this.topPos + READOUT_Y, this.readoutWidth, 17)) {
            graphics.setComponentTooltipForNextFrame(this.font, List.of(
                    Component.translatable("nautec.experience_distributor.points", NumberText.full(view.storedPoints())),
                    Component.translatable("nautec.experience_distributor.millibuckets", NumberText.full(view.stored())).withStyle(ChatFormatting.GRAY)
            ), mouseX, mouseY);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (panelOpen && event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
            int lx = panelX() + LIST_X;
            int ly = this.topPos + LIST_Y;
            int width = rowWidth();
            if (inside(event.x(), event.y(), lx, ly, width, LIST_HEIGHT)) {
                int index = (int) ((event.y() - ly) / ROW_HEIGHT) + scroll;
                if (index < links().size()) {
                    int rowY = ly + (index - scroll) * ROW_HEIGHT;
                    if (inside(event.x(), event.y(), lx + width - 11, rowY + 5, 9, 10)) {
                        send(ExperienceDistributorActionPayload.UNLINK, index);
                    } else if (inside(event.x(), event.y(), lx + width - 22, rowY + 5, 9, 10)) {
                        showInWorld(index);
                    }
                }
                return true;
            }
        }
        if (this.levelBox != null && this.levelBox.isFocused() && !this.levelBox.isMouseOver(event.x(), event.y())) {
            this.levelBox.setFocused(false);
        }
        if (super.mouseClicked(event, doubleClick)) {
            return true;
        }
        return panelOpen && inside(event.x(), event.y(), panelX(), this.topPos, this.panelWidth, this.imageHeight);
    }

    @Override
    protected boolean hasClickedOutside(double mouseX, double mouseY, int left, int top) {
        return super.hasClickedOutside(mouseX, mouseY, left, top)
                && !(panelOpen && inside(mouseX, mouseY, panelX(), this.topPos, this.panelWidth, this.imageHeight));
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (panelOpen && inside(mouseX, mouseY, panelX(), this.topPos, this.panelWidth, this.imageHeight)) {
            scroll = Mth.clamp(scroll - (int) Math.signum(scrollY), 0, Math.max(0, links().size() - ROWS));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (this.levelBox != null && this.levelBox.isFocused() && event.key() != InputConstants.KEY_ESCAPE) {
            if (event.key() == InputConstants.KEY_RETURN || event.key() == InputConstants.KEY_NUMPADENTER) {
                int typed = typedLevel();
                if (typed >= 0) {
                    send(ExperienceMath.SET_LEVEL, typed);
                }
                return true;
            }
            this.levelBox.keyPressed(event);
            return true;
        }
        return super.keyPressed(event);
    }
}
