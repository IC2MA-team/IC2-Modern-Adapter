package com.shipovskijkorp.ic2modernadapter.content;

import com.shipovskijkorp.ic2modernadapter.energy.cable.EuCableVariant;
import com.shipovskijkorp.ic2modernadapter.energy.item.IEuElectricItem;
import com.shipovskijkorp.ic2modernadapter.energy.storage.EuStorageSpec;
import com.shipovskijkorp.ic2modernadapter.energy.util.OriginalEnergyFormat;
import com.shipovskijkorp.ic2modernadapter.energy.util.EuUtil;
import com.shipovskijkorp.ic2modernadapter.content.item.EuElectricItem;
import com.shipovskijkorp.ic2modernadapter.content.item.FoamCharge;
import com.shipovskijkorp.ic2modernadapter.machine.Ic2FluidKind;
import com.shipovskijkorp.ic2modernadapter.fluid.FluidCellData;
import com.shipovskijkorp.ic2modernadapter.machine.MachineSpec;
import com.shipovskijkorp.ic2modernadapter.furnace.FurnaceSpec;
import net.minecraft.nbt.CompoundTag;
import com.shipovskijkorp.ic2modernadapter.registry.IC2Stacks;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** Item-specific tooltip lines independent of the development marker. */
public final class LegacyItemTooltips {
    private static String decimal(String pattern, double value) {
        return new DecimalFormat(pattern, DecimalFormatSymbols.getInstance(Locale.ROOT)).format(value);
    }

    public static void append(
            ItemStack stack,
            String namespace,
            String itemPath,
            List<Component> tooltip,
            boolean showPowerTier, boolean inToolbox, Component attackKey, Component useKey) {
        if (stack == null || stack.isEmpty()) return;
        if (!"ic2ma".equals(namespace)) {
            if (com.shipovskijkorp.ic2modernadapter.energy.item.AttachedJetpackEnergy.attached(stack))
                appendElectricTooltip(stack, tooltip, showPowerTier);
            return;
        }

        var storage = com.shipovskijkorp.ic2modernadapter.storage.StorageSpec.find(itemPath);
        if (storage != null) {
            if (storage.box()) {
                if (storage.portable()) tooltip.add(Component.translatable("ic2ma.storage.retains_items"));
                tooltip.add(Component.translatable("ic2ma.storage.slots",storage.slots));
            } else {
                tooltip.add(Component.translatable("ic2ma.storage.capacity",storage.capacity));
                var tag = IC2Stacks.electricData(stack).getCompound(com.shipovskijkorp.ic2modernadapter.storage.StorageEntityBase.ITEM_KEY);
                int amount = Math.max(0,Math.min(storage.capacity,tag.getInt("Amount")));
                if (storage.portable()) {
                    var id = net.minecraft.resources.ResourceLocation.tryParse(tag.getString("FluidName"));
                    var fluid = id == null ? net.minecraft.world.level.material.Fluids.EMPTY : net.minecraft.core.registries.BuiltInRegistries.FLUID.getOptional(id).orElse(net.minecraft.world.level.material.Fluids.EMPTY);
                    if (amount > 0 && fluid != net.minecraft.world.level.material.Fluids.EMPTY) {
                        var nativeFluid = fluid instanceof com.shipovskijkorp.ic2modernadapter.fluid.Ic2WorldFluid f ? f.spec() : null;
                        tooltip.add(Component.translatable(nativeFluid != null ? nativeFluid.translationKey() : fluid.defaultFluidState().createLegacyBlock().getBlock().getDescriptionId()));
                        tooltip.add(Component.translatable("ic2ma.storage.amount",amount));
                        if (nativeFluid != null) tooltip.add(Component.translatable(nativeFluid.gaseous ? "ic2ma.storage.gas" : "ic2ma.storage.liquid"));
                    } else tooltip.add(Component.translatable("ic2ma.storage.empty"));
                }
            }
        }
        if ("crop_seed_bag".equals(itemPath)) {
            var seed = com.shipovskijkorp.ic2modernadapter.crop.CropSeeds.read(stack);
            if (seed != null) {
                if (seed.scan() >= 2) tooltip.add(Component.translatable("ic2ma.crop.tier",seed.kind().tier));
                if (seed.scan() >= 3) tooltip.add(Component.translatable("ic2ma.crop.growth",seed.genome().growth()));
                if (seed.scan() >= 4) {
                    tooltip.add(Component.translatable("ic2ma.crop.gain",seed.genome().gain()));
                    tooltip.add(Component.translatable("ic2ma.crop.resistance",seed.genome().resistance()));
                }
            }
        }
        appendCableTooltip(itemPath, tooltip);
        appendMachineTooltip(stack, itemPath, tooltip);
        if (stack.getItem() instanceof EuElectricItem electric && electric.spec().chargesHotbar()) {
            tooltip.add(Component.translatable(EuElectricItem.modeKey(stack)));
            if (inToolbox) tooltip.add(Component.translatable("ic2ma.tooltip.mode.boxable")
                    .withStyle(IC2Stacks.chargeMode(stack) == 1 ? ChatFormatting.GREEN : ChatFormatting.RED));
        }
        appendCraftingToolTooltip(stack, itemPath, tooltip);
        appendUpgradeTooltip(stack, itemPath, tooltip);
        appendKnownInformationalTooltip(stack, itemPath, tooltip);
        appendOriginalDetails(stack, itemPath, tooltip, attackKey, useKey);
        // Original item-specific lines precede the charge/tier tooltip event.
        appendElectricTooltip(stack, tooltip, showPowerTier);
    }

    private static void appendCableTooltip(String path, List<Component> tooltip) {
        EuCableVariant cable = EuCableVariant.fromContentPath(path);
        if (cable == null) {
            return;
        }
        tooltip.add(Component.empty()
                .append(Integer.toString(cable.capacity()))
                .append(" ")
                .append(Component.translatable("ic2ma.generic.text.EUt")));
        tooltip.add(Component.translatable("ic2ma.cable.tooltip.loss", decimal("0.00#", cable.loss())));
    }

    private static Component tier(int tier) {
        return Component.translatable("ic2ma.item.tooltip.PowerTier", tier);
    }

    private static void appendMachineTooltip(ItemStack stack, String path, List<Component> tooltip) {
        if (!NativeContent.inGroup(path, NativeContent.Group.MACHINE)) return;
        EuStorageSpec storage = EuStorageSpec.fromBlockEntityPath(path);
        int machineTier = machineTier(path);
        if (machineTier > 0) tooltip.add(tier(machineTier));
        int transformerTier = switch (path) {
            case "lv_transformer" -> 1;
            case "mv_transformer" -> 2;
            case "hv_transformer" -> 3;
            case "ev_transformer" -> 4;
            default -> 0;
        };
        if (transformerTier != 0) {
            tooltip.add(Component.empty().append(Component.translatable("ic2ma.item.tooltip.Low"))
                    .append(" " + EuUtil.powerFromTier(transformerTier) + " ")
                    .append(Component.translatable("ic2ma.generic.text.EUt")).append(" ")
                    .append(Component.translatable("ic2ma.item.tooltip.High"))
                    .append(" " + EuUtil.powerFromTier(transformerTier + 1) + " ")
                    .append(Component.translatable("ic2ma.generic.text.EUt")));
        }
        if (storage == null) {
            return;
        }
        tooltip.add(Component.empty()
                .append(Component.translatable("ic2ma.item.tooltip.Output"))
                .append(" ")
                .append(Long.toString(storage.outputEuPerTick()))
                .append(" ")
                .append(Component.translatable("ic2ma.generic.text.EUt"))
                .append(" ")
                .append(Component.translatable("ic2ma.item.tooltip.Capacity"))
                .append(" ")
                .append(Long.toString(storage.capacityEu()))
                .append(" ")
                .append(Component.translatable("ic2ma.generic.text.EU")));
        tooltip.add(Component.empty()
                .append(Component.translatable("ic2ma.item.tooltip.Store"))
                .append(" ")
                .append(Long.toString(IC2Stacks.blockEntityEnergy(stack)))
                .append(" ")
                .append(Component.translatable("ic2ma.generic.text.EU")));
    }

    private static void appendElectricTooltip(ItemStack stack, List<Component> tooltip, boolean showPowerTier) {
        IEuElectricItem electricItem = com.shipovskijkorp.ic2modernadapter.energy.item.EuItemManager.electric(stack);
        if (electricItem == null) {
            return;
        }
        if (com.shipovskijkorp.ic2modernadapter.energy.item.AttachedJetpackEnergy.attached(stack)) {
            tooltip.add(Component.translatable("ic2ma.jetpackAttached").withStyle(ChatFormatting.YELLOW));
        }
        if (stack.getItem() instanceof com.shipovskijkorp.ic2modernadapter.content.item.EuDebugItem) {
            tooltip.add(Component.literal("infinite EU"));
        } else {
            tooltip.add(Component.literal(OriginalEnergyFormat.item(electricItem.getEuStored(stack), electricItem.getEuCapacity(stack))));
        }
        if (showPowerTier) {
            tooltip.add(Component.translatable("ic2ma.item.tooltip.PowerTier", electricItem.getEuTier(stack)));
        }
    }

    private static void appendCraftingToolTooltip(ItemStack stack, String itemPath, List<Component> tooltip) {
        if (!"cutter".equals(itemPath) && !"forge_hammer".equals(itemPath)) {
            return;
        }
        if (!stack.isDamageableItem()) {
            return;
        }
        int usesLeft = Math.max(0, stack.getMaxDamage() - stack.getDamageValue());
        tooltip.add(Component.translatable("ic2ma.item.ItemTool.tooltip.UsesLeft", usesLeft));
    }

    private static void appendUpgradeTooltip(
            ItemStack stack, String itemPath, List<Component> tooltip) {
        if (!NativeContent.inGroup(itemPath, NativeContent.Group.UPGRADE)) {
            return;
        }
        int count = Math.max(1, stack.getCount());
        String variant = itemPath.substring(0, itemPath.length() - "_upgrade".length());
        switch (variant) {
            case "overclocker" -> {
                tooltip.add(Component.translatable("ic2ma.tooltip.upgrade.overclocker.time", decimal("0.##", 100 * Math.pow(0.7, count))));
                tooltip.add(Component.translatable("ic2ma.tooltip.upgrade.overclocker.power", decimal("0.##", 100 * Math.pow(1.6, count))));
            }
            case "transformer" -> tooltip.add(Component.translatable("ic2ma.tooltip.upgrade.transformer", count));
            case "energy_storage" -> tooltip.add(Component.translatable("ic2ma.tooltip.upgrade.storage", 10_000 * count));
            case "ejector", "advanced_ejector", "fluid_ejector" -> tooltip.add(Component.translatable(
                    "ic2ma.tooltip.upgrade.ejector",
                    upgradeDirection(stack)));
            case "pulling", "advanced_pulling", "fluid_pulling" -> tooltip.add(Component.translatable(
                    "ic2ma.tooltip.upgrade.pulling",
                    upgradeDirection(stack)));
            case "redstone_inverter" -> tooltip.add(Component.translatable("ic2ma.tooltip.upgrade.redstone"));
            case "remote_interface" -> tooltip.add(Component.translatable("ic2ma.tooltip.upgrade.remote_interface", count));
            default -> {
            }
        }
    }

    private static void appendKnownInformationalTooltip(
            ItemStack stack, String itemPath, List<Component> tooltip) {
        if ("jetpack_attachment_plate".equals(itemPath)) {
            tooltip.add(Component.translatable("ic2ma.tooltip.jetpack_attachment_plate").withStyle(ChatFormatting.GRAY));
            return;
        }
        if ("wind_meter".equals(itemPath)) {
            tooltip.add(Component.translatable("ic2ma.wind_meter.tooltipA"));
            tooltip.add(Component.translatable("ic2ma.wind_meter.tooltipB"));
            return;
        }
        if (itemPath.endsWith("_block_cutting_blade")) {
            switch (itemPath) {
                case "iron_block_cutting_blade" -> {
                    tooltip.add(Component.translatable("ic2ma.IronBlockCuttingBlade.info"));
                    tooltip.add(Component.translatable("ic2ma.CuttingBlade.hardness", 3));
                }
                case "steel_block_cutting_blade" -> {
                    tooltip.add(Component.translatable("ic2ma.AdvIronBlockCuttingBlade.info"));
                    tooltip.add(Component.translatable("ic2ma.CuttingBlade.hardness", 6));
                }
                case "diamond_block_cutting_blade" -> {
                    tooltip.add(Component.translatable("ic2ma.DiamondBlockCuttingBlade.info"));
                    tooltip.add(Component.translatable("ic2ma.CuttingBlade.hardness", 9));
                }
                default -> {
                }
            }
            return;
        }
        if ("mfsu_upgrade_kit".equals(itemPath)) {
            tooltip.add(Component.translatable("ic2ma.upgrade_kit.mfsu.info"));
            return;
        }
        appendTransportPipeTooltip(itemPath, tooltip);
    }

    private static void appendTransportPipeTooltip(String itemPath, List<Component> tooltip) {
        if (!NativeContent.inGroup(itemPath, NativeContent.Group.TRANSPORT_PIPE)) return;
        String[] parts = itemPath.split("_");
        if (parts.length != 3) return;
        int baseTransferRate = switch (parts[1]) {
            case "bronze" -> 2_400;
            case "steel" -> 4_800;
            default -> 0;
        };
        float multiplier = switch (parts[0]) {
            case "tiny" -> 0.16666667F;
            case "small" -> 0.33333334F;
            case "medium" -> 1.0F;
            case "large" -> 2.0F;
            default -> 0.0F;
        };
        if (baseTransferRate <= 0 || multiplier <= 0.0F) {
            return;
        }
        int rate = (int) (baseTransferRate * multiplier);
        tooltip.add(Component.literal("Transfer rate: " + rate + " mb/sec").withStyle(ChatFormatting.WHITE));
        tooltip.add(Component.literal("Inner capacity: " + rate + " mb").withStyle(ChatFormatting.WHITE));
        tooltip.add(Component.literal("Make connections with a wrench").withStyle(ChatFormatting.GOLD));
    }

    private static Component upgradeDirection(ItemStack stack) {
        return Component.translatable(switch (IC2Stacks.electricData(stack).getByte("dir")) {
            case 1 -> "ic2ma.dir.bottom";
            case 2 -> "ic2ma.dir.top";
            case 3 -> "ic2ma.dir.north";
            case 4 -> "ic2ma.dir.south";
            case 5 -> "ic2ma.dir.west";
            case 6 -> "ic2ma.dir.east";
            default -> "ic2ma.tooltip.upgrade.ejector.anyside";
        });
    }

    private static int machineTier(String key) {
        EuStorageSpec storage = EuStorageSpec.fromBlockEntityPath(key);
        if (storage != null) return storage.tier();
        MachineSpec machine = MachineSpec.fromBlockEntityPath(key);
        if (machine != null) return machine.tier();
        for (FurnaceSpec furnace : FurnaceSpec.values()) {
            if (furnace.contentPath().equals(key)) return furnace.tier();
        }
        // Legacy machine tiers not represented by MachineSpec, with default IC2 config.
        // No claimed tier for tiles which have no Energy component.
        return switch (key) {
            case "generator", "geo_generator", "rt_generator", "semifluid_generator",
                 "solar_generator", "water_generator", "wind_generator", "fluid_bottler",
                 "pump", "luminator", "magnetizer", "recycler", "block_cutter",
                 "crop_harvester", "cropmatron", "miner", "chunk_loader", "batch_crafter" -> 1;
            case "sorting_machine", "tesla_coil", "electrolyzer" -> 2;
            case "advanced_miner", "matter_generator" -> 3;
            case "electric_heat_generator", "electric_kinetic_generator",
                 "fluid_regulator", "terraformer", "replicator", "matter_scanner" -> 4;
            case "condenser" -> 3;
            default -> 0;
        };
    }

    private static void appendOriginalDetails(ItemStack stack, String path,
            List<Component> tooltip, Component attackKey, Component useKey) {
        CompoundTag data = IC2Stacks.electricData(stack);
        if (NativeContent.inGroup(path, NativeContent.Group.FLUID_CELL)) {
            fluidCellTooltip(stack, tooltip);
        }
        if (NativeContent.inGroup(path, NativeContent.Group.PAINTER) && !"painter".equals(path)) {
            tooltip.add(Component.translatable("item.minecraft." + path.substring(0, path.length() - "_painter".length()) + "_dye"));
        }
        switch (path) {
            case "scanner" -> tooltip.add(Component.translatable("ic2ma.scanner.range", 6));
            case "advanced_scanner" -> tooltip.add(Component.translatable("ic2ma.scanner.range", 12));
            case "rotor_wood" -> rotor(tooltip, 10, 60);
            case "rotor_bronze", "rotor_iron" -> rotor(tooltip, 14, 75);
            case "rotor_steel" -> rotor(tooltip, 17, 90);
            case "rotor_carbon" -> rotor(tooltip, 20, 110);
            case "frequency_transmitter" -> tooltip.add(data.getBoolean("targetSet")
                    ? Component.translatable("ic2ma.frequency_transmitter.tooltip.target", data.getInt("targetX"), data.getInt("targetY"), data.getInt("targetZ"))
                    : Component.translatable("ic2ma.frequency_transmitter.tooltip.blank"));
            case "crystal_memory" -> {
                // No recorded pattern can be created until the original scanner is implemented.
                tooltip.add(Component.translatable("ic2ma.item.CrystalMemory.tooltip.Empty"));
            }
            case "mining_laser" -> {
                String mode = switch (data.getInt("laserSetting")) {
                    case 0 -> "mining"; case 1 -> "lowFocus"; case 2 -> "longRange"; case 3 -> "horizontal";
                    case 4 -> "superHeat"; case 5 -> "scatter"; case 6 -> "explosive"; case 7 -> "3x3";
                    default -> null;
                };
                if (mode != null) tooltip.add(Component.translatable("ic2ma.tooltip.mode", Component.translatable("ic2ma.tooltip.mode." + mode)));
            }
            case "foam_sprayer" -> {
                fluidTooltip(tooltip, Ic2FluidKind.CONSTRUCTION_FOAM, FoamCharge.get(stack));
                tooltip.add(Component.translatable("ic2ma.tooltip.mode", Component.translatable(com.shipovskijkorp.ic2modernadapter.content.item.FoamSprayerItem.single(stack) ? "ic2ma.foam.single" : "ic2ma.foam.normal")));
            }
            case "cf_pack" -> fluidTooltip(tooltip, Ic2FluidKind.CONSTRUCTION_FOAM, FoamCharge.get(stack));
            case "jetpack" -> fluidTooltip(tooltip, Ic2FluidKind.BIOGAS, com.shipovskijkorp.ic2modernadapter.content.item.armor.JetpackFuel.stored(stack));
            case "pump_lv_cover" -> tooltip.add(Component.literal("Transfer rate: 640 mb/sec (as attachment)"));
            case "pump_mv_cover" -> tooltip.add(Component.literal("Transfer rate: 2560 mb/sec (as attachment)"));
            case "remote" -> {
                if (stack.getDamageValue() > 0) tooltip.add(Component.literal("Linked to " + stack.getDamageValue() + " dynamite"));
            }
            case "crowbar" -> {
                tooltip.add(Component.empty().append(useKey).append(":"));
                tooltip.add(Component.literal(" Remove attachments from blocks"));
            }
            case "wrench_new" -> {
                tooltip.add(Component.empty().append(attackKey).append(":"));
                tooltip.add(Component.translatable("ic2ma.tooltip.wrench_new.harvest"));
                tooltip.add(Component.empty());
                tooltip.add(Component.empty().append(useKey).append(":"));
                tooltip.add(Component.translatable("ic2ma.tooltip.wrench_new.rotate"));
            }
            default -> { }
        }
        var reactorComponent = com.shipovskijkorp.ic2modernadapter.reactor.ReactorStacks.spec(stack);
        if (reactorComponent != null && reactorComponent.capacity() > 0) {
            int maximum = reactorComponent.capacity();
            int damage = com.shipovskijkorp.ic2modernadapter.reactor.ReactorStacks.damage(stack);
            tooltip.add(Component.empty().append(Component.translatable("ic2ma.reactoritem.durability"))
                    .append(" " + (maximum - damage) + "/" + maximum));
            if (damage > 0 && (reactorComponent.kind() == com.shipovskijkorp.ic2modernadapter.reactor.ReactorComponent.Kind.STORAGE
                    || reactorComponent.kind() == com.shipovskijkorp.ic2modernadapter.reactor.ReactorComponent.Kind.VENT
                    || reactorComponent.kind() == com.shipovskijkorp.ic2modernadapter.reactor.ReactorComponent.Kind.EXCHANGER)) {
                tooltip.add(Component.translatable("ic2ma.reactoritem.heatwarning.line1"));
                tooltip.add(Component.translatable("ic2ma.reactoritem.heatwarning.line2"));
            }
        }
        String key = path;
        int box = switch (key) {
            case "wooden_storage_box" -> 27;
            case "bronze_storage_box", "iron_storage_box" -> 45;
            case "steel_storage_box" -> 63;
            case "iridium_storage_box" -> 126;
            default -> 0;
        };
        if (box > 0) {
            tooltip.add(Component.literal("Stores items even when broken"));
            tooltip.add(Component.literal("Inventory size: " + box));
        }
        int tank = switch (key) {
            case "bronze_tank", "iron_tank" -> 32000;
            case "steel_tank" -> 128000;
            case "iridium_tank" -> 1024000;
            default -> 0;
        };
        if (tank > 0) {
            // Tank mechanics and item serialization are not implemented yet.
            tooltip.add(Component.literal("Capacity: " + tank + " mB"));
            tooltip.add(Component.literal("Empty"));
        }
        if (key.equals("uu_assembly_bench") || key.equals("mass_fabricator")) {
            tooltip.add(Component.literal("You probably want the ").append(Component.translatable(
                    key.equals("uu_assembly_bench") ? "ic2ma.te.replicator" : "ic2ma.te.matter_generator")));
        }
        if (key.equals("coke_kiln")) {
            tooltip.add(Component.empty());
            tooltip.add(Component.literal("MultiBlock Structure:"));
            tooltip.add(Component.empty());
            tooltip.add(Component.literal(" Bottom Layer - 3x3 of Refractory Blocks with a Coke Kiln Grate in the centre"));
            tooltip.add(Component.empty());
            tooltip.add(Component.literal(" Middle Layer - 3x3 of Refractory Blocks with a hollow centre and this block in the middle of one of the sides"));
            tooltip.add(Component.empty());
            tooltip.add(Component.literal(" Top Layer - 3x3 of Refractory Blocks with a Coke Kiln Hatch in the centre"));
            tooltip.add(Component.empty());
        }
    }

    private static void rotor(List<Component> tooltip, int min, int max) {
        tooltip.add(Component.translatable("ic2ma.itemrotor.wind.info", min, max));
    }

    private static void fluidCellTooltip(ItemStack stack, List<Component> tooltip) {
        FluidCellData.Contents contents = FluidCellData.read(stack);
        if (contents.isEmpty() || contents.amountMillibuckets() <= 0) {
            tooltip.add(Component.translatable("ic2ma.item.FluidContainer.Empty"));
            return;
        }
        Component name = FluidCellData.displayNameComponent(contents.fluid());
        tooltip.add(Component.literal("< ").append(name)
                .append(", " + contents.amountMillibuckets() + " mB >"));
    }

    private static void fluidTooltip(List<Component> tooltip, Ic2FluidKind fluid, int amount) {
        if (fluid.isEmpty() || amount <= 0) {
            tooltip.add(Component.translatable("ic2ma.item.FluidContainer.Empty"));
            return;
        }
        Component name = switch (fluid) {
            case WATER -> Component.translatable("block.minecraft.water");
            case LAVA -> Component.translatable("block.minecraft.lava");
            default -> Component.translatable("ic2ma." + fluid.key());
        };
        tooltip.add(Component.literal("< ").append(name).append(", " + amount + " mB >"));
    }

    private LegacyItemTooltips() {
    }
}
