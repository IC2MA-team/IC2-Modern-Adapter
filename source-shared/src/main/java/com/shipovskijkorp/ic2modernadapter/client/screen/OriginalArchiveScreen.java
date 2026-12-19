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
    private Component status = Component.empty();
    private int buttonTop;

    public OriginalArchiveScreen() {
        super(Component.translatable(KEY + "title"));
    }

    @Override
    protected void init() {
        int panelWidth = Math.min(540, Math.max(10, width - 16));
        int left = (width - panelWidth) / 2;
        int buttonWidth = (panelWidth - 8) / 2;
        int right = left + buttonWidth + 8;
        buttonTop = Math.max(56, height / 2 + 5);
        addRenderableWidget(Button.builder(Component.translatable(KEY + "modrinth"), button -> openLink(MODRINTH))
                .bounds(left, buttonTop, buttonWidth, 20).build());
        addRenderableWidget(Button.builder(Component.translatable(KEY + "curseforge"), button -> openLink(CURSEFORGE))
                .bounds(right, buttonTop, buttonWidth, 20).build());
        addRenderableWidget(Button.builder(Component.translatable(KEY + "folder"), button -> openDirectory())
                .bounds(left, buttonTop + 26, buttonWidth, 20).build());
        addRenderableWidget(Button.builder(Component.translatable(KEY + "quit"), button -> minecraft.stop())
                .bounds(right, buttonTop + 26, buttonWidth, 20).build());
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

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, width, height, 0xFF17191D);
        int center = width / 2;
        int y = Math.max(6, buttonTop - 86);
        graphics.drawCenteredString(font, title, center, y, 0xFFFFFF);
        graphics.drawCenteredString(font, Component.translatable(KEY + "version", OriginalIc2Archive.VERSION),
                center, y + 15, 0xFFFF55);
        y += 30;
        y = drawLines(graphics, Component.translatable(KEY + "place", OriginalIc2Archive.FILE_NAME), y, 0xD0D0D0);
        drawLines(graphics, Component.translatable(KEY + "restart"), y + 3, 0xA0A0A0);
        super.render(graphics, mouseX, mouseY, partialTick);
        drawLines(graphics, status, buttonTop + 52, 0xFFAA55);
    }

    private int drawLines(GuiGraphics graphics, Component text, int y, int color) {
        for (var line : font.split(text, Math.max(1, Math.min(540, width - 16)))) {
            graphics.drawCenteredString(font, line, width / 2, y, color);
            y += font.lineHeight + 2;
        }
        return y;
    }
}
