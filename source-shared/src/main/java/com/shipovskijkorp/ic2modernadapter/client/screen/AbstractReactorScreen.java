package com.shipovskijkorp.ic2modernadapter.client.screen;

import com.shipovskijkorp.ic2modernadapter.machine.Ic2FluidKind;
import com.shipovskijkorp.ic2modernadapter.menu.ReactorMenu;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

import static com.shipovskijkorp.ic2modernadapter.reactor.ReactorBlockEntityBase.TANK_CAPACITY;

/** Shared rendering for the two Minecraft API generations. */
abstract class AbstractReactorScreen extends AbstractContainerScreen<ReactorMenu> {
    private static final ResourceLocation ELECTRIC = ResourceLocation.tryParse("ic2ma:textures/gui/guinuclearreactor.png");
    private static final ResourceLocation FLUID = ResourceLocation.tryParse("ic2ma:textures/gui/guinuclearreactorfluid.png");
    private static final ResourceLocation COMMON = ResourceLocation.tryParse("ic2ma:textures/gui/common.png");
    private static final String REACTOR_KEY = "ic2ma.NuclearReactor.gui.";
    private static final String GENERIC_KEY = "ic2ma.generic.text.";

    protected AbstractReactorScreen(ReactorMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 212;
        imageHeight = 243;
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        boolean liquid = menu.fluidMode();
        int titleX = liquid ? imageWidth / 2 - font.width(title) / 2 : (imageWidth - font.width(title)) / 2;
        graphics.drawString(font, title, titleX, 6, 0x404040, false);
        graphics.drawString(font, liquid ? Component.translatable(REACTOR_KEY + "info.HUoutput", menu.emittedHu())
                : Component.translatable(REACTOR_KEY + "info.EUoutput", menu.output()), 110, 139, 5752026, false);
    }

    protected final void renderReactorTooltips(GuiGraphics graphics, int mouseX, int mouseY) {
        if (!menu.fluidMode()) {
            if (isHovering(7, 136, 100, 13, mouseX, mouseY)) {
                graphics.renderTooltip(font, Component.literal(menu.heat() + " / " + menu.maxHeat() + " heat"), mouseX, mouseY);
            }
            return;
        }

        int x = mouseX - leftPos;
        int y = mouseY - topPos;
        Component tooltip = null;
        if (ReactorTankGauge.COLD.hovered(x, y)) {
            tooltip = tankTooltip(menu.coldKind(), menu.coldAmount());
        } else if (ReactorTankGauge.HOT.hovered(x, y)) {
            tooltip = tankTooltip(menu.hotKind(), menu.hotAmount());
        } else if (ReactorScreenLayout.heatHovered(x, y)) {
            String percent = String.format(Locale.getDefault(Locale.Category.FORMAT), "%.2f",
                    ReactorScreenLayout.heatPercent(menu.heat(), menu.maxHeat()));
            tooltip = Component.translatable(REACTOR_KEY + "info.temp", percent);
        } else if (ReactorScreenLayout.modeHovered(x, y)) {
            tooltip = Component.translatable(REACTOR_KEY + "mode.fluid");
        }
        if (tooltip != null) graphics.renderTooltip(font, tooltip, mouseX, mouseY);
    }

    private static Component tankTooltip(Ic2FluidKind kind, int amount) {
        if (amount <= 0 || kind.isEmpty()) return Component.translatable(GENERIC_KEY + "empty");
        return AbstractPowerUnitScreen.fluidName(kind.nativeFluid(), amount).copy()
                .append(": " + amount + " ").append(Component.translatable(GENERIC_KEY + "mb"));
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        boolean liquid = menu.fluidMode();
        ResourceLocation texture = liquid ? FLUID : ELECTRIC;
        graphics.blit(texture, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        for (int row = 0; row < 6; row++) {
            for (int column = menu.columns(); column < 9; column++) {
                graphics.blit(texture, leftPos + 26 + column * 18, topPos + 25 + row * 18, 213, 1, 16, 16);
            }
        }

        int heat = ReactorScreenLayout.heatWidth(menu.heat(), menu.maxHeat(), liquid);
        if (heat > 0) graphics.blit(ELECTRIC, leftPos + 7, topPos + 136, 0, 243, heat, 13);
        if (!liquid) return;

        drawTank(graphics, ReactorTankGauge.COLD, menu.coldKind(), menu.coldAmount(), true);
        drawTank(graphics, ReactorTankGauge.HOT, menu.hotKind(), menu.hotAmount(), false);
        int flow = ReactorScreenLayout.flowWidth(menu.heat(), menu.maxHeat());
        if (flow > 0) {
            for (int row = 0; row < 7; row++) {
                graphics.blit(FLUID, leftPos + 186 - flow, topPos + 23 + row * 18, 0, 243, flow, 2);
            }
        }
    }

    private void drawTank(GuiGraphics graphics, ReactorTankGauge gauge, Ic2FluidKind kind, int amount, boolean mirror) {
        int x = leftPos + gauge.x();
        int y = topPos + gauge.y();
        if (amount <= 0 || kind.isEmpty()) {
            drawScale(graphics, x, y, 74, 104, gauge.width(), gauge.height(), mirror);
            return;
        }

        int start = topPos + gauge.fillTop(amount, TANK_CAPACITY);
        int bottom = y + gauge.height();
        var fluid = PowerFluidClient.appearance(kind.nativeFluid(), amount);
        int tint = fluid.argb();
        graphics.enableScissor(x, start, x + gauge.width(), bottom);
        try {
            for (int tileY = bottom - 16; tileY + 16 > start; tileY -= 16) {
                graphics.blit(x, tileY, 0, 16, 16, fluid.sprite(),
                        ((tint >>> 16) & 255) / 255f, ((tint >>> 8) & 255) / 255f,
                        (tint & 255) / 255f, (tint >>> 24) / 255f);
            }
        } finally {
            graphics.disableScissor();
        }
        drawScale(graphics, x - 4, y - 4, 38, 100, gauge.width() + 8, gauge.height() + 8, mirror);
    }

    private static void drawScale(GuiGraphics graphics, int x, int y, int u, int v,
                                  int width, int height, boolean mirror) {
        if (!mirror) {
            graphics.blit(COMMON, x, y, u, v, width, height);
            return;
        }
        // Reverse the sampled region, not the quad's winding.
        graphics.blit(COMMON, x, y, width, height, u + width, v, -width, height, 256, 256);
    }
}
