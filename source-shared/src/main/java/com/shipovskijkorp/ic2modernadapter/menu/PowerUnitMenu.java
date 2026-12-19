package com.shipovskijkorp.ic2modernadapter.menu;

import com.shipovskijkorp.ic2modernadapter.power.PowerUnitBlockEntityBase;
import com.shipovskijkorp.ic2modernadapter.power.PowerUnitSpec;
import com.shipovskijkorp.ic2modernadapter.power.WaterMillLogic;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.Container;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public final class PowerUnitMenu extends AbstractContainerMenu {
    public static final int BUTTON_REFRESH = 3;
    public record Position(int index, int x, int y) {}
    private final PowerUnitSpec spec;
    private final Container container;
    private final ContainerData data;
    private final int machineSlots;
    public PowerUnitMenu(MenuType<?> type, int id, Inventory inv, PowerUnitSpec spec) {
        this(type,id,inv,spec,new SimpleContainer(spec.slots),new SimpleContainerData(PowerUnitBlockEntityBase.DATA_COUNT));
    }
    public PowerUnitMenu(MenuType<?> type,int id,Inventory inv,PowerUnitSpec spec,Container container,ContainerData data) {
        super(type,id);
        this.spec=spec; this.container=container; this.data=data;
        checkContainerSize(container,spec.slots);
        checkContainerDataCount(data,PowerUnitBlockEntityBase.DATA_COUNT);
        container.startOpen(inv.player);
        for (Position pos : positions(spec)) addSlot(new Slot(container,pos.index(),pos.x(),pos.y()) {
            @Override public boolean mayPlace(ItemStack stack) { return PowerUnitBlockEntityBase.accepts(spec,pos.index(),stack); }
            @Override public int getMaxStackSize() { return PowerUnitBlockEntityBase.slotLimit(spec,pos.index()); }
        });
        machineSlots=slots.size();
        int y=inventoryY(spec);
        if(spec!=PowerUnitSpec.BOILER) {
            PlayerInventoryLayout.visit(8, y,
                    (slot, sx, sy) -> addSlot(new Slot(inv, slot, sx, sy)));
        }
        addDataSlots(new WideContainerData(data));
    }
    public static int inventoryY(PowerUnitSpec spec) { return spec.transformer()?137:(spec==PowerUnitSpec.STIRLING_KU||spec==PowerUnitSpec.LIQUID_EXCHANGER)?122:(spec==PowerUnitSpec.CONDENSER||spec==PowerUnitSpec.SOLAR_DISTILLER)?102:84; }
    public static List<Position> positions(PowerUnitSpec spec) {
        return switch(spec) {
            // The XML uses slot frame origins; native item slots are inset by one pixel.
            case PUMP -> List.of(new Position(0,99,17),new Position(1,132,34),new Position(2,8,44),
                    new Position(3,152,8),new Position(4,152,26),new Position(5,152,44),new Position(6,152,62));
            // ContainerSolarDestiller uses a fixed artwork, with two visible upgrade slots.
            case SOLAR_DISTILLER -> List.of(new Position(0,17,27),new Position(1,17,45),
                    new Position(2,136,64),new Position(3,136,82),new Position(4,152,8),new Position(5,152,26));
            case FLUID_HEAT -> List.of(new Position(0,27,21),new Position(1,27,54));
            case SOLID_HEAT -> List.of(new Position(0,81,46),new Position(1,114,46));
            case RT_HEAT -> {
                List<Position> ret=new ArrayList<>();
                for(int i=0;i<6;i++)ret.add(new Position(i,62+i%3*18,27+i/3*18));
                yield List.copyOf(ret);
            }
            case GEO, SEMIFLUID -> List.of(new Position(1,27,17),new Position(2,27,53),new Position(0,115,49));
            case RT -> {
                List<Position> ret=new ArrayList<>();
                for(int i=0;i<6;i++) ret.add(new Position(i+1,31+i%3*18,26+i/3*18));
                yield List.copyOf(ret);
            }
            case SOLAR -> List.of(new Position(0,80,26));
            case WATER -> List.of(new Position(0,81,18),new Position(1,81,54));
            case WIND -> List.of(new Position(0,81,27));
            case ELECTRIC_KU, ELECTRIC_HEAT -> {
                List<Position> ret=new ArrayList<>();
                ret.add(new Position(0,8,62));
                for(int i=0;i<10;i++) ret.add(new Position(i+1,44+i%5*18,27+i/5*18));
                yield List.copyOf(ret);
            }
            case WIND_KU, WATER_KU -> List.of(new Position(0,80,26));
            case STEAM_KU -> List.of(new Position(0,80,26),new Position(1,152,26));
            case STIRLING_KU -> List.of(new Position(0,8,103),new Position(1,26,103),new Position(2,134,103),new Position(3,152,103),new Position(4,62,103),new Position(5,80,103),new Position(6,98,103));
            case LIQUID_EXCHANGER -> {
                List<Position> ret = new ArrayList<>(17);
                ret.addAll(List.of(new Position(0,8,103), new Position(1,26,103), new Position(2,134,103), new Position(3,152,103)));
                for (int i = 0; i < 3; i++) ret.add(new Position(4+i,62+i*18,103));
                for (int i = 0; i < 10; i++) ret.add(new Position(7+i,46+i%5*17,50+i/5*22));
                yield List.copyOf(ret);
            }
            case CONDENSER -> List.of(new Position(0,8,44),new Position(1,26,73),new Position(2,134,73),new Position(3,152,73),new Position(4,26,26),new Position(5,26,44),new Position(6,134,26),new Position(7,134,44));
            default -> List.of();
        };
    }
    public static int screenHeight(PowerUnitSpec spec) {return spec.transformer()?219:spec==PowerUnitSpec.BOILER?220:(spec==PowerUnitSpec.STIRLING_KU||spec==PowerUnitSpec.LIQUID_EXCHANGER)?204:(spec==PowerUnitSpec.CONDENSER||spec==PowerUnitSpec.SOLAR_DISTILLER)?184:166;}
    public int kineticData(int index) {return data.get(index);}
    public int heatTransmitted() { return data.get(spec==PowerUnitSpec.ELECTRIC_HEAT?19:14); }
    public int heatBandwidth() { return data.get(spec==PowerUnitSpec.ELECTRIC_HEAT?9:13); }
    public int stirlingBandwidth() { return data.get(15); }
    public int stirlingProduction() { return data.get(16); }
    public boolean distillerWorking() { return spec==PowerUnitSpec.SOLAR_DISTILLER && data.get(19)!=0; }
    public int outputAmount() {return Math.max(0,Math.min(spec.outputTankCapacity(),data.get(10)));}
    public Fluid outputFluid() {Fluid f=BuiltInRegistries.FLUID.byId(data.get(11));return f==null?Fluids.EMPTY:f;}
    public int rotorHealth() {ItemStack stack=container.getItem(0);return stack.getMaxDamage()<=0?0:Math.max(0,(int)(100f-100f*stack.getDamageValue()/stack.getMaxDamage()));}
    public boolean hasTurbine() {return !container.getItem(0).isEmpty();}
    public PowerUnitSpec spec() { return spec; }
    public int energyStored() { return data.get(0); }
    public int mode() { return Math.max(0,Math.min(2,data.get(1))); }
    public boolean stepUp() { return data.get(2)!=0; }
    public int tankAmount() { return Math.max(0,Math.min(spec.tankCapacity,data.get(3))); }
    public Fluid tankFluid() {
        Fluid fluid=BuiltInRegistries.FLUID.byId(data.get(4));
        return fluid==null?Fluids.EMPTY:fluid;
    }
    public int environmentMilli() { return data.get(7); }
    public double waterFuelRatio() { return WaterMillLogic.fuelRatio(data.get(6)); }
    public double windOverloadRatio() {
        // Maximum wind 108, electrical multiplier 0.1; overload starts at half that wind.
        return Math.max(0,Math.min(1,(environmentMilli()/10800.0-0.5)/0.5));
    }
    @Override public boolean stillValid(Player player) { return container.stillValid(player); }
    @Override public boolean clickMenuButton(Player player,int id) {
        if(!stillValid(player)) return false;
        if(spec==PowerUnitSpec.BOILER) {
            if(id<0 || id>13) return false;
            if(container instanceof PowerUnitBlockEntityBase unit) unit.adjustBoiler(id);
            return true;
        }
        if(!spec.transformer() || id<0 || id>BUTTON_REFRESH) return false;
        if(container instanceof PowerUnitBlockEntityBase unit) {
            if(id==BUTTON_REFRESH) unit.refreshNetwork();
            else unit.setMode(id);
        }
        return true;
    }
    @Override public ItemStack quickMoveStack(Player player,int index) {
        if(index<0 || index>=slots.size()) return ItemStack.EMPTY;
        Slot slot=slots.get(index);
        if(!slot.hasItem()) return ItemStack.EMPTY;
        return MenuTransfer.execute(player, slot, MenuTransfer.Completion.UPDATE_THEN_CHECK, source -> {
            if(index<machineSlots) {
                if(!moveItemStackTo(source,machineSlots,slots.size(),true)) return false;
            } else {
                boolean moved=false;
                for(int i=0;i<machineSlots&&!source.isEmpty();i++) {
                    if(slots.get(i).mayPlace(source)) moved |= moveItemStackTo(source,i,i+1,false);
                }
                if(!moved) {
                    moved = TransferRoutes.otherPlayerSection(source, this::moveItemStackTo, index, machineSlots, slots.size());
                }
                if(!moved) return false;
            }
            return true;
        });
    }
    @Override public void removed(Player player) { super.removed(player); container.stopOpen(player); }
}
