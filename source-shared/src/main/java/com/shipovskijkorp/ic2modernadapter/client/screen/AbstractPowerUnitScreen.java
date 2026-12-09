package com.shipovskijkorp.ic2modernadapter.client.screen;

import com.shipovskijkorp.ic2modernadapter.energy.util.EuUtil;
import com.shipovskijkorp.ic2modernadapter.energy.util.OriginalEnergyFormat;
import com.shipovskijkorp.ic2modernadapter.fluid.Ic2WorldFluid;
import com.shipovskijkorp.ic2modernadapter.registry.IC2ContentRegistries;
import com.shipovskijkorp.ic2modernadapter.menu.PowerUnitMenu;
import com.shipovskijkorp.ic2modernadapter.power.PowerUnitSpec;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

/** Native menu state; artwork resolved by the existing runtime resource pack. */
public abstract class AbstractPowerUnitScreen extends AbstractContainerScreen<PowerUnitMenu> {
    private static final ResourceLocation COMMON = ResourceLocation.tryParse("ic2ma:textures/gui/common.png");
    private static final ResourceLocation TRANSFORMER = ResourceLocation.tryParse("ic2ma:textures/gui/guitransfomer.png");
    private static final ResourceLocation SUN = ResourceLocation.tryParse("ic2ma:textures/gui/overlay/solar_sun.png");
    protected AbstractPowerUnitScreen(PowerUnitMenu menu, Inventory inv, Component title) {
        super(menu,inv,title); imageWidth=176; imageHeight=menu.spec().transformer()?219:166;
    }
    @Override protected void init() {
        super.init(); titleLabelX=(imageWidth-font.width(title))/2; titleLabelY=6;
        inventoryLabelY=PowerUnitMenu.inventoryY(menu.spec())-11;
        if(menu.spec().transformer()) for(int i=0;i<3;i++) {
            final int mode=i;
            addRenderableWidget(Button.builder(Component.translatable("ic2ma.Transformer.gui.switch.mode"+(i+1)), button -> {
                if(minecraft!=null && minecraft.gameMode!=null) minecraft.gameMode.handleInventoryButtonClick(menu.containerId,mode);
            }).bounds(leftPos+7,topPos+65+20*i,144,20).build());
        }
    }
    @Override public void render(GuiGraphics graphics,int mouseX,int mouseY,float partialTick) {
        drawVersionBackground(graphics,mouseX,mouseY,partialTick);
        super.render(graphics,mouseX,mouseY,partialTick); renderTooltip(graphics,mouseX,mouseY);
        var spec = menu.spec();
        if (spec.fluidFuel() && isHovering(56,16,20,55,mouseX,mouseY)) {
            Fluid fluid = menu.tankFluid();
            Component text = menu.tankAmount() <= 0 || fluid == Fluids.EMPTY
                    ? Component.translatable("ic2ma.generic.text.empty")
                    : fluidName(fluid, menu.tankAmount()).copy().append(": " + menu.tankAmount() + " ")
                        .append(Component.translatable("ic2ma.generic.text.mb"));
            graphics.renderTooltip(font,text,mouseX,mouseY);
        }
        int gaugeX = spec.fluidFuel() ? 110 : spec == PowerUnitSpec.RT ? 115 : -1;
        int gaugeY = spec.fluidFuel() ? 30 : 39;
        if (gaugeX >= 0 && isHovering(gaugeX,gaugeY,24,9,mouseX,mouseY)) {
            graphics.renderTooltip(font, Component.literal(OriginalEnergyFormat.gauge(menu.energyStored(),spec.capacity))
                    .append(Component.translatable("ic2ma.generic.text.EU")),mouseX,mouseY);
        }
        if (spec.transformer() && isHovering(150,32,18,18,mouseX,mouseY)) {
            graphics.renderTooltip(font,Component.translatable("ic2ma.Transformer.gui.refresh"),mouseX,mouseY);
        }
    }

    @Override public boolean mouseClicked(double mouseX,double mouseY,int button) {
        if (menu.spec().transformer() && button == 0 && isHovering(150,32,18,18,mouseX,mouseY)) {
            if (minecraft != null && minecraft.gameMode != null) {
                minecraft.gameMode.handleInventoryButtonClick(menu.containerId,PowerUnitMenu.BUTTON_REFRESH);
            }
            return true;
        }
        return super.mouseClicked(mouseX,mouseY,button);
    }

    protected abstract void drawVersionBackground(GuiGraphics graphics,int mouseX,int mouseY,float partialTick);

    @Override protected void renderBg(GuiGraphics g,float partialTick,int mouseX,int mouseY) {
        var spec=menu.spec();
        if(spec.transformer()) {
            g.blit(TRANSFORMER,leftPos,topPos,0,0,imageWidth,imageHeight);
            g.renderItem(new ItemStack(IC2ContentRegistries.item("wrench").get()),
                    leftPos+152,topPos+67+20*menu.mode());
            return;
        }
        drawDefaultBackground(g,leftPos,topPos,imageWidth,imageHeight);
        for(var pos:PowerUnitMenu.positions(spec)) drawSlot(g,leftPos+pos.x()-1,topPos+pos.y()-1);
        int inventoryY=PowerUnitMenu.inventoryY(spec)-1;
        for(int row=0;row<3;row++) for(int col=0;col<9;col++) drawSlot(g,leftPos+7+col*18,topPos+inventoryY+row*18);
        for(int col=0;col<9;col++) drawSlot(g,leftPos+7+col*18,topPos+inventoryY+58);
        if(spec.fluidFuel()) {
            drawEnergyGauge(g,leftPos+110,topPos+30,menu.energyStored(),spec.capacity);
            drawTank(g,leftPos+56,topPos+16,menu.tankFluid(),menu.tankAmount(),spec.tankCapacity);
        } else if(spec==PowerUnitSpec.RT) {
            drawEnergyGauge(g,leftPos+115,topPos+39,menu.energyStored(),spec.capacity);
        } else if(spec==PowerUnitSpec.SOLAR) {
            g.blit(SUN,leftPos+81,topPos+45,menu.environmentMilli()>0?14:0,0,14,14,28,14);
        } else if(spec==PowerUnitSpec.WATER) {
            drawVerticalGauge(g,leftPos+82,topPos+36,96,111,110,111,14,16,menu.waterFuelRatio());
        } else if(spec==PowerUnitSpec.WIND) {
            // The fan is green when there is wind; red fill represents the overload range,
            // not the proportion of maximum electrical output.
            drawVerticalGauge(g,leftPos+82,topPos+45,242,menu.environmentMilli()>0?77:63,
                    242,91,13,13,menu.windOverloadRatio());
        }
    }

    @Override protected void renderLabels(GuiGraphics g,int mouseX,int mouseY) {
        g.drawString(font,title,titleLabelX,titleLabelY,0x404040,false);
        var spec=menu.spec();
        if(spec.transformer()) {
            boolean up=menu.stepUp();
            g.drawString(font,Component.translatable("ic2ma.Transformer.gui.Output"),6,30,0x404040,false);
            g.drawString(font,Component.literal(EuUtil.powerFromTier(spec.lowTier+(up?1:0))+" ")
                    .append(Component.translatable("ic2ma.generic.text.EUt")),52,30,0x20eb3e,false);
            g.drawString(font,Component.translatable("ic2ma.Transformer.gui.Input"),6,43,0x404040,false);
            g.drawString(font,Component.literal(EuUtil.powerFromTier(spec.lowTier+(up?0:1))+" ")
                    .append(Component.translatable("ic2ma.generic.text.EUt")),52,45,0x20eb3e,false);
        } else {
            g.drawString(font,playerInventoryTitle,inventoryLabelX,inventoryLabelY,0x404040,false);
        }
    }

    private static Component fluidName(Fluid fluid,int amount) {
        if (fluid instanceof Ic2WorldFluid nativeFluid) {
            return Component.translatable(nativeFluid.spec().translationKey());
        }
        return PowerFluidClient.name(fluid,amount);
    }

    private static void drawTank(GuiGraphics g,int x,int y,Fluid fluid,int amount,int capacity) {
        if (amount <= 0 || fluid == Fluids.EMPTY) {
            blit(g,x,y,70,100,20,55);
            return;
        }
        blit(g,x,y,6,100,20,55);
        int height = fillPixels(amount/(double)capacity,47);
        if (height > 0) {
            var appearance = PowerFluidClient.appearance(fluid,amount);
            int bottom = y+51;
            // Crop whole atlas tiles at the sides and top. Bottom anchoring keeps the
            // animated pattern stationary as the level changes, without stretching it.
            g.enableScissor(x+4,bottom-height,x+16,bottom);
            try {
                int color=appearance.argb();
                for (int tileY=bottom-16;tileY>=bottom-height-15;tileY-=16) {
                    g.blit(x+4,tileY,0,16,16,appearance.sprite(),
                            ((color>>>16)&255)/255f,((color>>>8)&255)/255f,(color&255)/255f,(color>>>24)/255f);
                }
            } finally {
                g.disableScissor();
            }
        }
        blit(g,x,y,38,100,20,55);
    }

    private static void drawVerticalGauge(GuiGraphics g,int x,int y,int bgU,int bgV,int fillU,int fillV,
                                          int width,int height,double ratio) {
        blit(g,x,y,bgU,bgV,width,height);
        int pixels=fillPixels(ratio,height);
        if (pixels>0) {
            int offset=height-pixels;
            blit(g,x,y+offset,fillU,fillV+offset,width,pixels);
        }
    }

    private static int fillPixels(double ratio,int length) {
        return (int)Math.round(Math.max(0,Math.min(1,ratio))*length);
    }

    private static void drawDefaultBackground(GuiGraphics graphics, int x, int y, int width, int height) {
        blit(graphics, x - 16, y - 16, 0, 0, 32, 32);
        blit(graphics, x + width - 16, y - 16, 64, 0, 32, 32);
        blit(graphics, x - 16, y + height - 16, 0, 64, 32, 32);
        blit(graphics, x + width - 16, y + height - 16, 64, 64, 32, 32);

        for (int dx = 16; dx < width - 16; dx += 32) {
            int drawWidth = Math.min(32, width - 16 - dx);
            blit(graphics, x + dx, y - 16, 32, 0, drawWidth, 32);
            blit(graphics, x + dx, y + height - 16, 32, 64, drawWidth, 32);
        }
        for (int dy = 16; dy < height - 16; dy += 32) {
            int drawHeight = Math.min(32, height - 16 - dy);
            blit(graphics, x - 16, y + dy, 0, 32, 32, drawHeight);
            blit(graphics, x + width - 16, y + dy, 64, 32, 32, drawHeight);
            for (int dx = 16; dx < width - 16; dx += 32) {
                int drawWidth = Math.min(32, width - 16 - dx);
                blit(graphics, x + dx, y + dy, 32, 32, drawWidth, drawHeight);
            }
        }
    }

    private static void drawSlot(GuiGraphics graphics, int x, int y) {
        blit(graphics, x, y, 103, 7, 18, 18);
    }

    private static void drawEnergyGauge(GuiGraphics graphics, int x, int y, int stored, int capacity) {
        // EnergyGaugeStyle.Bar: background offset (-4,-11), inner 24x9 from (132,43), left-to-right.
        blit(graphics, x - 4, y - 11, 128, 0, 32, 32);
        if (stored <= 0 || capacity <= 0) {
            return;
        }
        int width = Math.max(0, Math.min(24, Math.round(24.0F * stored / (float) capacity)));
        if (width > 0) {
            blit(graphics, x, y, 132, 43, width, 9);
        }
    }

    private static void blit(GuiGraphics graphics, int x, int y, int u, int v, int width, int height) {
        graphics.blit(COMMON, x, y, u, v, width, height);
    }
}
