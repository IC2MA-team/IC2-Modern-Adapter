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
    private static final ResourceLocation PUMP_ARROW = ResourceLocation.tryParse("ic2ma:textures/gui/overlay/pump_arrow.png");
    private static final ResourceLocation DISTILLER = ResourceLocation.tryParse("ic2ma:textures/gui/guisolardestiller.png");
    private static final ResourceLocation FLUID_HEAT = ResourceLocation.tryParse("ic2ma:textures/gui/guifluidheatgenerator.png");
    private static final ResourceLocation LIQUID_EXCHANGER = ResourceLocation.tryParse("ic2ma:textures/gui/guiheatsourcefluid.png");
    private static final ResourceLocation SOLID_HEAT = ResourceLocation.tryParse("ic2ma:textures/gui/guisolidheatgenerator.png");
    private static final ResourceLocation RT_HEAT = ResourceLocation.tryParse("ic2ma:textures/gui/guirtheatgenerator.png");
    private static final ResourceLocation INFO = ResourceLocation.tryParse("ic2ma:textures/gui/infobutton.png");
    protected AbstractPowerUnitScreen(PowerUnitMenu menu, Inventory inv, Component title) {
        super(menu,inv,title); imageWidth=176; imageHeight=PowerUnitMenu.screenHeight(menu.spec());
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
        if((spec==PowerUnitSpec.PUMP||spec==PowerUnitSpec.SOLAR_DISTILLER||spec==PowerUnitSpec.STIRLING_KU||spec==PowerUnitSpec.LIQUID_EXCHANGER)
                && isHovering(0,0,13,13,mouseX,mouseY)) {
            var tips = new java.util.ArrayList<Component>();
            tips.add(Component.translatable("ic2ma.generic.text.upgrade"));
            for(var upgrade : com.shipovskijkorp.ic2modernadapter.upgrade.UpgradeKind.values())
                if(com.shipovskijkorp.ic2modernadapter.upgrade.UpgradeProfiles.accepts(spec.id,upgrade))
                    tips.add(com.shipovskijkorp.ic2modernadapter.registry.IC2Stacks.create(upgrade.id).getHoverName());
            graphics.renderComponentTooltip(font,tips,mouseX,mouseY);
        }
        if(spec.utility()) {
            if(spec==PowerUnitSpec.PUMP) {
                tankTip(graphics,mouseX,mouseY,70,16,20,55,menu.outputFluid(),menu.outputAmount(),spec.outputTankCapacity());
                if(isHovering(8,27,16,16,mouseX,mouseY)) {
                    graphics.renderTooltip(font,Component.literal(OriginalEnergyFormat.gauge(menu.energyStored(),menu.kineticData(18)))
                            .append(Component.translatable("ic2ma.generic.text.EU")),mouseX,mouseY);
                }
            }
            if(spec==PowerUnitSpec.SOLAR_DISTILLER) {
                tankTip(graphics,mouseX,mouseY,37,43,53,18,menu.tankFluid(),menu.tankAmount(),spec.tankCapacity);
                tankTip(graphics,mouseX,mouseY,115,55,17,43,menu.outputFluid(),menu.outputAmount(),spec.outputTankCapacity());
            }
            if (spec == PowerUnitSpec.LIQUID_EXCHANGER) {
                tankTip(graphics,mouseX,mouseY,19,47,12,44,menu.tankFluid(),menu.tankAmount(),spec.tankCapacity);
                tankTip(graphics,mouseX,mouseY,145,47,12,44,menu.outputFluid(),menu.outputAmount(),spec.outputTankCapacity());
                if (isHovering(20,28,138,13,mouseX,mouseY))
                    graphics.renderTooltip(font, Component.translatable("ic2ma.LiquidHeatExchanger.gui.tooltipheat"),mouseX,mouseY);
                if (isHovering(46,50,85,17,mouseX,mouseY) || isHovering(46,72,85,17,mouseX,mouseY)) {
                    // Item tooltips take precedence on occupied conductor slots.
                    if (hoveredSlot == null || !hoveredSlot.hasItem())
                        graphics.renderTooltip(font, Component.translatable("ic2ma.LiquidHeatExchanger.gui.tooltipvent"),mouseX,mouseY);
                }
            }
            if(spec==PowerUnitSpec.FLUID_HEAT) tankTip(graphics,mouseX,mouseY,70,20,20,55,menu.tankFluid(),menu.tankAmount(),spec.tankCapacity);
            if ((spec == PowerUnitSpec.RT_HEAT || spec == PowerUnitSpec.SOLID_HEAT)
                    && isHovering(48,66,79,13,mouseX,mouseY)) {
                String key = spec == PowerUnitSpec.SOLID_HEAT ? "SolidHeatGenerator" : "RTHeatGenerator";
                graphics.renderTooltip(font, Component.translatable("ic2ma." + key + ".gui.tooltipheat"), mouseX, mouseY);
            }
            return;
        }
        if(spec.kineticBranch()) {kineticTips(graphics,mouseX,mouseY);return;}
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
        if(menu.spec()==PowerUnitSpec.BOILER && button==0 && boilerClick(mouseX,mouseY))return true;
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
        if(spec.kineticBranch()) {renderKineticBg(g);return;}
        if(spec==PowerUnitSpec.SOLAR_DISTILLER) {
            // The background texture already contains the slots and both tank frames.
            g.blit(DISTILLER,leftPos,topPos,0,0,imageWidth,imageHeight);
            g.blit(INFO,leftPos+3,topPos+3,0,0,10,10);
            plainTank(g,37,43,53,18,menu.tankFluid(),menu.tankAmount(),spec.tankCapacity);
            plainTank(g,115,55,17,43,menu.outputFluid(),menu.outputAmount(),spec.outputTankCapacity());
            if(menu.distillerWorking()) g.blit(DISTILLER,leftPos+36,topPos+26,0,184,97,29);
            return;
        }
        if (spec == PowerUnitSpec.LIQUID_EXCHANGER) {
            g.blit(LIQUID_EXCHANGER,leftPos,topPos,0,0,imageWidth,imageHeight);
            g.blit(INFO,leftPos+3,topPos+3,0,0,10,10);
            plainTank(g,19,47,12,44,menu.tankFluid(),menu.tankAmount(),spec.tankCapacity);
            plainTank(g,145,47,12,44,menu.outputFluid(),menu.outputAmount(),spec.outputTankCapacity());
            return;
        }
        if(spec==PowerUnitSpec.FLUID_HEAT || spec==PowerUnitSpec.RT_HEAT) {
            // Fixed IC2 artwork includes the player inventory and machine slot frames.
            g.blit(spec==PowerUnitSpec.FLUID_HEAT?FLUID_HEAT:RT_HEAT,leftPos,topPos,0,0,imageWidth,imageHeight);
            if(spec==PowerUnitSpec.FLUID_HEAT)
                drawTank(g,leftPos+70,topPos+20,menu.tankFluid(),menu.tankAmount(),spec.tankCapacity);
            return;
        }
        if(spec.transformer()) {
            g.blit(TRANSFORMER,leftPos,topPos,0,0,imageWidth,imageHeight);
            g.renderItem(new ItemStack(IC2ContentRegistries.item("wrench").get()),
                    leftPos+152,topPos+67+20*menu.mode());
            return;
        }
        drawDefaultBackground(g,leftPos,topPos,imageWidth,imageHeight);
        if (spec == PowerUnitSpec.SOLID_HEAT) {
            g.blit(SOLID_HEAT, leftPos + 48, topPos + 45, 47, 44, 81, 36);
            CommonGuiAtlas.fuel(g, leftPos + 81, topPos + 29, menu.kineticData(8), menu.kineticData(9));
        }
        for(var pos:PowerUnitMenu.positions(spec)) drawSlot(g,leftPos+pos.x()-1,topPos+pos.y()-1);
        int inventoryY=PowerUnitMenu.inventoryY(spec)-1;
        CommonGuiAtlas.inventoryFrames(g, leftPos + 7, topPos + inventoryY);
        if(spec.utility()) {
            switch(spec) {
                case PUMP -> {
                    g.blit(INFO,leftPos+3,topPos+3,0,0,10,10);
                    drawTank(g,leftPos+70,topPos+16,menu.outputFluid(),menu.outputAmount(),spec.outputTankCapacity());
                    drawBolt(g,12,28,menu.kineticData(18));
                    // Use ProgressDrop for the pump gauge, not ProgressTriangle.
                    int width=fillPixels(menu.kineticData(8)/(double)Math.max(1,menu.kineticData(9)),22);
                    blit(g,leftPos+31,topPos+34,160,96,32,16);
                    if(width>0)blit(g,leftPos+36,topPos+34,165,112,width,15);
                    g.blit(PUMP_ARROW,leftPos+93,topPos+36,0,0,36,13,36,13);
                }
                default -> {}
            }
            return;
        }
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
        if(spec==PowerUnitSpec.SOLAR_DISTILLER) return;
        if(spec.kineticBranch()) {
            if(spec==PowerUnitSpec.KINETIC_EU)g.drawString(font,playerInventoryTitle,inventoryLabelX,inventoryLabelY,0x404040,false);
            renderKineticLabels(g);return;
        }
        if(spec.transformer()) {
            boolean up=menu.stepUp();
            g.drawString(font,Component.translatable("ic2ma.Transformer.gui.Output"),6,30,0x404040,false);
            g.drawString(font,Component.literal(EuUtil.powerFromTier(spec.lowTier+(up?1:0))+" ")
                    .append(Component.translatable("ic2ma.generic.text.EUt")),52,30,0x20eb3e,false);
            g.drawString(font,Component.translatable("ic2ma.Transformer.gui.Input"),6,43,0x404040,false);
            g.drawString(font,Component.literal(EuUtil.powerFromTier(spec.lowTier+(up?0:1))+" ")
                    .append(Component.translatable("ic2ma.generic.text.EUt")),52,45,0x20eb3e,false);
        } else {
            // The old fixed heat-generator GUIs have no inventory caption. Stirling
            // is a DynamicGui, with a normal inventory caption and two EU/t labels.
            if(spec!=PowerUnitSpec.FLUID_HEAT && spec!=PowerUnitSpec.RT_HEAT && spec!=PowerUnitSpec.SOLID_HEAT
                    && spec!=PowerUnitSpec.LIQUID_EXCHANGER)
                g.drawString(font,playerInventoryTitle,inventoryLabelX,inventoryLabelY,0x404040,false);
            switch(spec) {
                case FLUID_HEAT -> {
                    g.drawString(font,Component.translatable("ic2ma.FluidHeatGenerator.gui.info.Emit")
                            .append(Integer.toString(menu.heatTransmitted())),96,33,5752026,false);
                    g.drawString(font,Component.translatable("ic2ma.FluidHeatGenerator.gui.info.MaxEmit")
                            .append(Integer.toString(menu.heatBandwidth())),96,52,5752026,false);
                }
                case LIQUID_EXCHANGER -> centered(g, Component.literal(menu.heatTransmitted()+" / "+menu.heatBandwidth()),89,30,5752026);
                case SOLID_HEAT, RT_HEAT -> centered(g,Component.literal(menu.heatTransmitted()+" / "+menu.heatBandwidth()),88,69,5752026);
                case STIRLING_EU -> {
                    g.drawString(font,Component.translatable("ic2ma.KineticGenerator.gui.Bandwidth",menu.stirlingBandwidth()),41,33,0x404040,false);
                    g.drawString(font,Component.translatable("ic2ma.KineticGenerator.gui.Output",menu.stirlingProduction()),41,45,0x404040,false);
                }
                default -> {}
            }
        }
    }

    private ResourceLocation kineticTexture() {
        String name=switch(menu.spec()) {
            case ELECTRIC_KU -> "electrickineticgenerator";
            case WIND_KU -> "windkineticgenerator";
            case WATER_KU -> "waterkineticgenerator";
            case STEAM_KU -> "steamkineticgenerator";
            case STIRLING_KU -> "stirlingkineticgenerator";
            case ELECTRIC_HEAT -> "electricheatgenerator";
            case BOILER -> "steamgenerator";
            case CONDENSER -> "condenser";
            default -> "kineticgenerator";
        };
        return ResourceLocation.tryParse("ic2ma:textures/gui/gui"+name+".png");
    }
    private void renderKineticBg(GuiGraphics g) {
        var spec=menu.spec(); var texture=kineticTexture();
        if(spec==PowerUnitSpec.KINETIC_EU) {
            drawDefaultBackground(g,leftPos,topPos,imageWidth,imageHeight);
            int y=PowerUnitMenu.inventoryY(spec)-1;
            CommonGuiAtlas.inventoryFrames(g, leftPos + 7, topPos + y);
            return;
        }
        g.blit(texture,leftPos,topPos,0,0,imageWidth,imageHeight);
        switch(spec) {
            case ELECTRIC_KU,ELECTRIC_HEAT -> drawBolt(g,12,44);
            case WIND_KU -> {if(menu.kineticData(9)==5) {g.blit(texture,leftPos+44,topPos+20,176,0,30,26);g.blit(texture,leftPos+102,topPos+20,176,0,30,26);}}
            case STEAM_KU -> {
                plainTank(g,75,21,26,26,menu.outputFluid(),menu.outputAmount(),spec.outputTankCapacity());
                drawSlot(g,leftPos+79,topPos+25);
                if(menu.hasTurbine() && (menu.kineticData(18)&1)!=0) g.blit(texture,leftPos+36,topPos+20,176,0,30,26);
                if(menu.hasTurbine() && (menu.kineticData(18)&2)!=0) g.blit(texture,leftPos+110,topPos+20,176,0,30,26);
            }
            case STIRLING_KU -> {
                g.blit(INFO,leftPos+3,topPos+3,0,0,10,10);
                plainTank(g,19,47,12,44,menu.tankFluid(),menu.tankAmount(),spec.tankCapacity);
                plainTank(g,145,47,12,44,menu.outputFluid(),menu.outputAmount(),spec.outputTankCapacity());
            }
            case BOILER -> {
                plainTank(g,10,155,75,47,menu.tankFluid(),menu.tankAmount(),spec.tankCapacity);
                int heat=fillPixels(menu.kineticData(14)/5000.0,76), scale=fillPixels(menu.kineticData(15)/100000.0,58);
                if(heat>0)g.blit(texture,leftPos+13,topPos+70+76-heat,177,1+76-heat,7,heat);
                if(scale>0)g.blit(texture,leftPos+155,topPos+61+58-scale,187,1+58-scale,7,scale);
            }
            case CONDENSER -> {
                drawBolt(g,12,26);
                plainTank(g,46,27,84,33,menu.tankFluid(),menu.tankAmount(),spec.tankCapacity);
                plainTank(g,46,74,84,15,menu.outputFluid(),menu.outputAmount(),spec.outputTankCapacity());
                int progress=fillPixels(menu.kineticData(8)/10000.0,82);
                if(progress>0)g.blit(texture,leftPos+47,topPos+63,1,185,progress,7);
            }
            default -> { }
        }
    }
    private void drawBolt(GuiGraphics g,int x,int y) {
        drawBolt(g,x,y,menu.spec().capacity);
    }
    private void drawBolt(GuiGraphics g,int x,int y,int capacity) {
        blit(g,leftPos+x-4,topPos+y-1,96,64,16,16);
        int h=fillPixels(menu.energyStored()/(double)Math.max(1,capacity),13);
        if(h>0)blit(g,leftPos+x,topPos+y+13-h,116,65+13-h,7,h);
    }
    private void plainTank(GuiGraphics g,int x,int y,int w,int h,Fluid f,int amount,int capacity) {
        if(amount<=0||f==Fluids.EMPTY||capacity<=0)return;
        int fill=fillPixels(amount/(double)capacity,h), left=leftPos+x,bottom=topPos+y+h;
        if(fill<=0)return;
        var a=PowerFluidClient.appearance(f,amount);int color=a.argb();
        g.enableScissor(left,bottom-fill,left+w,bottom);
        try {
            for(int ty=bottom-16;ty>=bottom-fill-15;ty-=16)for(int tx=left;tx<left+w;tx+=16)
                g.blit(tx,ty,0,16,16,a.sprite(),((color>>>16)&255)/255f,((color>>>8)&255)/255f,(color&255)/255f,(color>>>24)/255f);
        }finally{g.disableScissor();}
    }
    private void centered(GuiGraphics g,Component text,int center,int y,int color) {
        g.drawString(font,text,center-font.width(text)/2,y,color,false);
    }
    private void renderKineticLabels(GuiGraphics g) {
        final int green=0x20eb3e;
        int status=menu.kineticData(9),output=menu.kineticData(8);
        switch(menu.spec()) {
            case ELECTRIC_KU -> centered(g,Component.translatable("ic2ma.ElectricKineticGenerator.gui.kUmax",status,1000),88,69,5752026);
            case ELECTRIC_HEAT -> centered(g,Component.translatable("ic2ma.ElectricHeatGenerator.gui.hUmax",menu.heatTransmitted(),menu.heatBandwidth()),88,69,5752026);
            case WIND_KU -> {
                String p="ic2ma.WindKineticGenerator.gui.";
                centered(g,Component.translatable(p+(status==1?"rotormiss":status==2?"rotorspace":status==3?"windweak1":"output"),output),88,51,green);
                if(status==3)centered(g,Component.translatable(p+"windweak2"),88,69,green);
                else if(status==0||status==5)centered(g,Component.translatable(p+"rotorhealth",menu.rotorHealth()).append(" %"),88,69,green);
            }
            case WATER_KU -> {
                String p="ic2ma.WaterKineticGenerator.gui.";
                centered(g,Component.translatable(p+(status==4?"wrongbiome1":status==1?"rotormiss":status==2?"rotorspace":"output"),output),88,52,green);
                if(status==4)centered(g,Component.translatable(p+"wrongbiome2"),88,69,green);
                else if(status==0)centered(g,Component.translatable(p+"rotorhealth",menu.rotorHealth()),88,69,green);
            }
            case STEAM_KU -> {
                String p="ic2ma.SteamKineticGenerator.gui.";
                boolean blocked=(menu.kineticData(18)&4)!=0, active=(menu.kineticData(18)&8)!=0;
                boolean error=!menu.hasTurbine()||blocked;
                centered(g,Component.translatable(p+(!menu.hasTurbine()?"error.noturbine":blocked?"error.filledupwithwater":active?"aktive":"waiting")),88,54,error?14946604:green);
                if(!error)centered(g,Component.translatable(p+"turbine.ouput",output),88,71,green);
            }
            case KINETIC_EU -> {
                g.drawString(font,Component.translatable("ic2ma.KineticGenerator.gui.Bandwidth",output),41,33,0x404040,false);
                g.drawString(font,Component.translatable("ic2ma.KineticGenerator.gui.Output",status),41,45,0x404040,false);
            }
            case BOILER -> {
                String p="ic2ma.SteamGenerator.gui.";
                centered(g,Component.translatable(p+"pressurevalve",menu.kineticData(12)),43,38,green);
                centered(g,Component.literal(Integer.toString(menu.kineticData(13))).append(Component.translatable("ic2ma.generic.text.mb")).append(Component.translatable("ic2ma.generic.text.tick")),115,175,green);
                centered(g,Component.translatable(p+"heatInput",menu.kineticData(16)),86,136,green);
                centered(g,Component.literal(Integer.toString(menu.kineticData(17))).append(Component.translatable("ic2ma.generic.text.mb")).append(Component.translatable("ic2ma.generic.text.tick")),106,28,green);
                Fluid fluid=menu.outputFluid();
                String outputKey=fluid==Fluids.WATER?"water":net.minecraft.core.registries.BuiltInRegistries.FLUID.getKey(fluid).getPath();
                String suffix=switch(outputKey){case "distilled_water"->"destiwater";case "superheated_steam"->"hotsteam";case "water","steam"->outputKey;default->"";};
                centered(g,suffix.isEmpty()?Component.empty():Component.translatable("ic2ma.SteamGenerator.output."+suffix),116,48,green);
            }
            default -> { }
        }
    }
    private boolean boilerClick(double x,double y) {
        int[] pressure={8,2,0}, feed={12,10,6,4};
        for(int i=0;i<pressure.length;i++)for(int plus=0;plus<2;plus++)if(isHovering(23+i*10,plus==1?25:49,9,9,x,y)){sendButton(pressure[i]+plus);return true;}
        for(int i=0;i<feed.length;i++)for(int plus=0;plus<2;plus++)if(isHovering(92+i*10,plus==1?162:186,9,9,x,y)){sendButton(feed[i]+plus);return true;}
        return false;
    }
    private void sendButton(int id) {if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,id);}
    private void tankTip(GuiGraphics g,int mx,int my,int x,int y,int w,int h,Fluid fluid,int amount,int capacity) {
        if(isHovering(x,y,w,h,mx,my))g.renderTooltip(font,(amount<=0?Component.translatable("ic2ma.generic.text.empty"):fluidName(fluid,amount).copy().append(": "+amount+" / "+capacity+" mB")),mx,my);
    }
    private void kineticTips(GuiGraphics g,int mx,int my) {
        var spec=menu.spec();
        switch(spec) {
            case STEAM_KU -> {
                String p="ic2ma.SteamKineticGenerator.gui.";
                if(isHovering(80,26,16,16,mx,my)) {
                    if(!menu.hasTurbine())g.renderTooltip(font,Component.translatable(p+"turbineslot"),mx,my);
                } else tankTip(g,mx,my,75,21,26,26,menu.outputFluid(),menu.outputAmount(),1000);
                if(menu.hasTurbine() && (menu.kineticData(18)&1)!=0 && isHovering(36,20,30,26,mx,my))g.renderTooltip(font,Component.translatable(p+"ventingWarning"),mx,my);
                if(menu.hasTurbine() && (menu.kineticData(18)&2)!=0 && isHovering(110,20,30,26,mx,my))g.renderTooltip(font,Component.translatable(p+"condensationwarrning"),mx,my);
            }
            case STIRLING_KU -> {tankTip(g,mx,my,19,47,12,44,menu.tankFluid(),menu.tankAmount(),2000);tankTip(g,mx,my,145,47,12,44,menu.outputFluid(),menu.outputAmount(),2000);}
            case BOILER -> {
                tankTip(g,mx,my,10,155,75,47,menu.tankFluid(),menu.tankAmount(),spec.tankCapacity);
                if(isHovering(13,70,7,76,mx,my))g.renderTooltip(font,Component.translatable("ic2ma.SteamGenerator.gui.systemheat",menu.kineticData(14)/10f),mx,my);
                if(isHovering(155,61,7,58,mx,my))g.renderTooltip(font,Component.translatable("ic2ma.SteamGenerator.gui.calcification",menu.kineticData(15)/1000f).append("%"),mx,my);
                String tip=isHovering(22,35,42,13,mx,my)?"pressvalve":isHovering(66,25,81,13,mx,my)?"fluidoutput":isHovering(39,131,94,14,mx,my)?"heatinput":isHovering(92,173,46,13,mx,my)?"waterinput":null;
                if(tip!=null)g.renderTooltip(font,Component.translatable("ic2ma.SteamGenerator.gui.info."+tip),mx,my);
            }
            case CONDENSER -> {
                tankTip(g,mx,my,46,27,84,33,menu.tankFluid(),menu.tankAmount(),spec.tankCapacity);tankTip(g,mx,my,46,74,84,15,menu.outputFluid(),menu.outputAmount(),spec.outputTankCapacity());
                if(isHovering(25,25,18,36,mx,my)||isHovering(133,25,18,36,mx,my)) {
                    if(hoveredSlot==null||!hoveredSlot.hasItem())g.renderTooltip(font,Component.translatable("ic2ma.Condenser.gui.tooltipvent",2),mx,my);
                }
            }
            case ELECTRIC_KU -> {
                if(isHovering(43,26,90,36,mx,my) && (hoveredSlot==null||!hoveredSlot.hasItem()))g.renderTooltip(font,Component.translatable("ic2ma.ElectricKineticGenerator.gui.motors"),mx,my);
                if(isHovering(29,66,119,13,mx,my))g.renderTooltip(font,Component.translatable("ic2ma.ElectricKineticGenerator.gui.tooltipkin"),mx,my);
            }
            case ELECTRIC_HEAT -> {
                if(isHovering(43,26,90,36,mx,my) && (hoveredSlot==null||!hoveredSlot.hasItem()))g.renderTooltip(font,Component.translatable("ic2ma.ElectricHeatGenerator.gui.coils"),mx,my);
                if(isHovering(34,66,109,13,mx,my))g.renderTooltip(font,Component.translatable("ic2ma.ElectricHeatGenerator.gui.tooltipheat"),mx,my);
            }
            case WIND_KU -> {if(menu.kineticData(9)==5 && (isHovering(44,20,30,26,mx,my)||isHovering(102,20,30,26,mx,my)))g.renderTooltip(font,Component.translatable("ic2ma.WindKineticGenerator.error.overload"),mx,my);}
            default -> { }
        }
        if(spec.electricSink() && isHovering(8,spec==PowerUnitSpec.CONDENSER?25:43,16,16,mx,my))g.renderTooltip(font,Component.literal(OriginalEnergyFormat.gauge(menu.energyStored(),spec.capacity)).append(Component.translatable("ic2ma.generic.text.EU")),mx,my);
    }

    static Component fluidName(Fluid fluid,int amount) {
        if (fluid instanceof Ic2WorldFluid nativeFluid) {
            return Component.translatable(nativeFluid.spec().translationKey());
        }
        return PowerFluidClient.name(fluid,amount);
    }

    static void drawTank(GuiGraphics g,int x,int y,Fluid fluid,int amount,int capacity) {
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

    static void drawDefaultBackground(GuiGraphics graphics, int x, int y, int width, int height) {
        CommonGuiAtlas.panel(graphics, x, y, width, height);
    }

    static void drawSlot(GuiGraphics graphics, int x, int y) {
        CommonGuiAtlas.slot(graphics, x, y);
    }

    private static void drawEnergyGauge(GuiGraphics graphics, int x, int y, int stored, int capacity) {
        // EnergyGaugeStyle.Bar: background offset (-4,-11), inner 24x9 from (132,43), left-to-right.
        CommonGuiAtlas.energyBar(graphics, x, y, stored, capacity);
    }

    private static void blit(GuiGraphics graphics, int x, int y, int u, int v, int width, int height) {
        graphics.blit(COMMON, x, y, u, v, width, height);
    }
}
