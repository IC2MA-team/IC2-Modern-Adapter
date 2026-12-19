package com.shipovskijkorp.ic2modernadapter.client.screen;

import java.io.IOException;
import java.net.URI;

import com.shipovskijkorp.ic2modernadapter.resource.OriginalIc2Archive;
import com.shipovskijkorp.ic2modernadapter.resource.OriginalIc2Locator;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class OriginalArchiveScreen extends Screen {
    private static final String KEY = "gui.ic2ma.original_archive.";
    private static final URI MODRINTH = URI.create("https://modrinth.com/mod/industrial-craft/version/k2tOj88k");
    private static final URI CURSEFORGE = URI.create("https://www.curseforge.com/minecraft/mc-mods/industrial-craft/files/3838713");
    private static final int PANEL_WIDTH = 312;
    private static final int BUTTON_HEIGHT = 18;
    private static final int ROW_GAP = 5;
    private static final int TEXT_GAP = 5;
    private static final int BUTTON_GAP = 12;
    private final Component version = Component.translatable(KEY + "version", OriginalIc2Archive.VERSION);
    private final Component place = Component.translatable(KEY + "place", OriginalIc2Archive.FILE_NAME);
    private final Component restart = Component.translatable(KEY + "restart");
    private Component status = Component.empty();
    private int textTop;
    private int buttonTop;

    public OriginalArchiveScreen() {
        super(Component.translatable(KEY + "title"));
    }

    @Override
    protected void init() {
        int panelWidth = Math.min(PANEL_WIDTH, Math.max(10, width - 16));
        int left = (width - panelWidth) / 2;
        int leftWidth = (panelWidth - 8) / 2;
        int rightWidth = panelWidth - 8 - leftWidth;
        int right = left + leftWidth + 8;
        int textHeight = lineHeight(title) + lineHeight(version) + lineHeight(place) + lineHeight(restart)
                + 3 * TEXT_GAP;
        int contentHeight = textHeight + BUTTON_GAP + 2 * BUTTON_HEIGHT + ROW_GAP;
        textTop = Math.max(4, (height - contentHeight) / 2);
        buttonTop = textTop + textHeight + BUTTON_GAP;
        int secondRow = buttonTop + BUTTON_HEIGHT + ROW_GAP;
        addRenderableWidget(Button.builder(Component.translatable(KEY + "modrinth"), button -> openLink(MODRINTH))
                .bounds(left, buttonTop, leftWidth, BUTTON_HEIGHT).build());
        addRenderableWidget(Button.builder(Component.translatable(KEY + "curseforge"), button -> openLink(CURSEFORGE))
                .bounds(right, buttonTop, rightWidth, BUTTON_HEIGHT).build());
        addRenderableWidget(Button.builder(Component.translatable(KEY + "folder"), button -> openDirectory())
                .bounds(left, secondRow, leftWidth, BUTTON_HEIGHT).build());
        addRenderableWidget(Button.builder(Component.translatable(KEY + "quit"), button -> minecraft.stop())
                .bounds(right, secondRow, rightWidth, BUTTON_HEIGHT).build());
    }

    private void openLink(URI url) {
        try {
            Util.getPlatform().openUri(url);
        } catch (RuntimeException failure) {
            minecraft.keyboardHandler.setClipboard(url.toString());
            status = Component.translatable(KEY + "link");
        }
    }

    private void openDirectory() {
        try {
            var path = OriginalIc2Locator.prepareDirectory(minecraft.gameDirectory.toPath());
            Util.getPlatform().openFile(path.toFile());
        } catch (IOException | RuntimeException failure) {
            status = Component.translatable(KEY + "folder_error");
        }
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public void onClose() {
        // No return to the title screen until the full runtime pack is loaded on restart.
    }

    // On 1.21.1 Screen.render invokes this overload, which normally blurs earlier draws.
    // On 1.20.1 it only renders widgets. Use the same flat background in both versions.
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, width, height, 0xFF17191D);
        super.render(graphics, mouseX, mouseY, partialTick);
        int y = drawLines(graphics, title, textTop, 0xFFFFFF) + TEXT_GAP;
        y = drawLines(graphics, version, y, 0xFFFF55) + TEXT_GAP;
        y = drawLines(graphics, place, y, 0xD0D0D0) + TEXT_GAP;
        drawLines(graphics, restart, y, 0xA0A0A0);
        drawLines(graphics, status, buttonTop + 2 * BUTTON_HEIGHT + ROW_GAP + 6, 0xFFAA55);
    }

    private int textWidth() {
        return Math.max(1, Math.min(420, width - 16));
    }

    private int lineHeight(Component text) {
        return font.split(text, textWidth()).size() * (font.lineHeight + 2);
    }

    private int drawLines(GuiGraphics graphics, Component text, int y, int color) {
        for (var line : font.split(text, textWidth())) {
            graphics.drawCenteredString(font, line, width / 2, y, color);
            y += font.lineHeight + 2;
        }
        return y;
    }
}
