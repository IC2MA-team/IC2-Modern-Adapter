package com.shipovskijkorp.ic2modernadapter.tesla;

import com.shipovskijkorp.ic2modernadapter.content.block.MachineFacingBlock;
import com.shipovskijkorp.ic2modernadapter.content.item.armor.HazmatSuit;
import com.shipovskijkorp.ic2modernadapter.energy.api.IEuEnergyStorage;
import com.shipovskijkorp.ic2modernadapter.energy.net.EuNetwork;
import com.shipovskijkorp.ic2modernadapter.energy.storage.EuStorageBounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** Redstone-gated MV receiver; one successfully shocked living entity per pulse. */
public abstract class AbstractTeslaBlockEntity extends BlockEntity implements IEuEnergyStorage {
    public static final String PATH = "tesla_coil";
    public static final ResourceKey<DamageType> ELECTRICITY = ResourceKey.create(Registries.DAMAGE_TYPE,ResourceLocation.tryParse("ic2ma:electricity"));
    private long energy;
    private int ticker = -1;
    private boolean initialized;
    protected AbstractTeslaBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) { super(type,pos,state); }
    public static boolean isTesla(BlockState state) { return PATH.equals(MachineFacingBlock.path(state)); }
    public void serverTick() {
        if (!(level instanceof ServerLevel server)) return;
        if (!initialized) { initialized = true; EuNetwork.invalidate(level,worldPosition); }
        if (ticker < 0) ticker = server.random.nextInt(TeslaRules.INTERVAL);
        if (!server.hasNeighborSignal(worldPosition) || energy < TeslaRules.STANDBY) return;
        energy -= TeslaRules.STANDBY;
        ticker = (ticker+1)%TeslaRules.INTERVAL;
        if (ticker == 0) {
            int damage = TeslaRules.damage(energy);
            if (damage > 0 && shock(server,damage)) energy -= TeslaRules.cost(damage);
        }
        setChanged();
    }
    private boolean shock(ServerLevel server, int damage) {
        DamageSource source = new DamageSource(server.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ELECTRICITY));
        for (LivingEntity entity : server.getEntitiesOfClass(LivingEntity.class,new AABB(worldPosition).inflate(TeslaRules.RANGE),LivingEntity::isAlive)) {
            if (HazmatSuit.hasCompleteSuit(entity) || !entity.hurt(source,damage)) continue;
            for (int i=0;i<damage;i++) server.sendParticles(DustParticleOptions.REDSTONE,
                    entity.getX()+server.random.nextDouble()-0.5,entity.getY()+server.random.nextDouble()*2-1,
                    entity.getZ()+server.random.nextDouble()-0.5,1,0,0,0,0);
            return true;
        }
        return false;
    }
    @Override public long getEuStored() { return energy; }
    @Override public long getEuCapacity() { return TeslaRules.CAPACITY; }
    @Override public int getSinkTier() { return TeslaRules.TIER; }
    @Override public int getSourceTier() { return 0; }
    @Override public boolean canInsert(Direction from) { return true; }
    @Override public boolean canExtract(Direction to) { return false; }
    @Override public long extractEu(long amount, Direction to, boolean simulate) { return 0; }
    @Override public long insertEu(long amount, Direction from, boolean simulate) {
        long accepted = EuStorageBounds.accept(energy,TeslaRules.CAPACITY,amount);
        if (!simulate && accepted > 0) { energy += accepted; setChanged(); }
        return accepted;
    }
    protected void saveTesla(CompoundTag tag) { tag.putLong("energy",energy); }
    protected void loadTesla(CompoundTag tag) {
        energy = EuStorageBounds.clamp(tag.getLong("energy"),TeslaRules.CAPACITY);
        ticker = -1; // The original chooses a fresh random phase when the tile is loaded.
        initialized = false;
    }
}
