package com.shipovskijkorp.ic2modernadapter.fluid;

import com.shipovskijkorp.ic2modernadapter.registry.IC2ContentRegistries;
import net.minecraftforge.fluids.FluidType;

/** Exposes the same physical attributes to external fluid-handling mods. */
public final class PlatformFluid extends Ic2WorldFluid {
    public PlatformFluid(Ic2FluidSpec spec, boolean source) { super(spec, source); }
    @Override public FluidType getFluidType() { return IC2ContentRegistries.fluidType(spec().path()).get(); }
    public static FluidType createType(Ic2FluidSpec spec) {
        // Forge can initialize client extensions during the FluidType constructor.
        // Capture the spec before super(), rather than reading a field set afterwards.
        final Ic2FluidSpec fluidSpec = spec;
        return new Type(spec) {
            @Override public void initializeClient(java.util.function.Consumer<net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions> consumer) {
                consumer.accept(new com.shipovskijkorp.ic2modernadapter.client.FluidClientRegistration.Extensions(fluidSpec));
            }
        };
    }

    public static boolean ignoresEntityImmersion(FluidType type) {
        return type instanceof Type ic2 && !ic2.spec.waterLike();
    }

    private static class Type extends FluidType {
        private final Ic2FluidSpec spec;
        private Type(Ic2FluidSpec spec) {
            super(properties(spec));
            this.spec = spec;
        }
        private static Properties properties(Ic2FluidSpec spec) {
            boolean waterLike = spec.waterLike();
            Properties props = Properties.create().descriptionId(spec.translationKey())
                .density(spec.density).viscosity(spec.viscosity).temperature(spec.temperature)
                .lightLevel(spec.luminosity).canConvertToSource(false).canSwim(waterLike)
                .canDrown(waterLike).canPushEntity(waterLike)
                .fallDistanceModifier(waterLike ? 0.5f : 1f);
            if (!waterLike) props.pathType(null).adjacentPathType(null);
            return props;
        }

    }
}
