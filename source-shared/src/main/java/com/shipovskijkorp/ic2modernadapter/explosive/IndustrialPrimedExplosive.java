package com.shipovskijkorp.ic2modernadapter.explosive;

import com.shipovskijkorp.ic2modernadapter.config.GeneralConfig;
import com.shipovskijkorp.ic2modernadapter.content.item.LegacyCraftingToolItem;
import com.shipovskijkorp.ic2modernadapter.content.item.tool.ClassicWrenchItem;
import com.shipovskijkorp.ic2modernadapter.content.item.tool.ElectricWrenchItem;
import com.shipovskijkorp.ic2modernadapter.energy.item.EuItemManager;
import com.shipovskijkorp.ic2modernadapter.reactor.ReactorMeltdown;
import com.shipovskijkorp.ic2modernadapter.registry.IC2ContentRegistries;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** Uses native TNT motion, replicated fuse and persistence, with the shared IC2 game-world blast. */
public final class IndustrialPrimedExplosive extends PrimedTnt {
    private final ExplosiveKind kind;
    private float power;
    private int radiation;
    private UUID igniter;
    public IndustrialPrimedExplosive(EntityType<? extends PrimedTnt> type,Level level,ExplosiveKind kind) {
        super(type,level);this.kind=kind;this.power=kind==ExplosiveKind.ITNT?5.5F:0;
        setFuse(kind.fuse);
    }
    public ExplosiveKind kind() { return kind; }
    public BlockState renderState() { return IC2ContentRegistries.block(kind.id).get().defaultBlockState(); }
    public void arm(NukeRules.Charge charge,LivingEntity owner,boolean shortFuse) {
        power=charge.power(); radiation=charge.radiation(); igniter=owner==null?null:owner.getUUID();
        int fuse=kind.fuse;
        setFuse(shortFuse?level().random.nextInt(Math.max(1,fuse/4))+fuse/8:fuse);
        double angle=level().random.nextDouble()*2*Math.PI;
        setDeltaMovement(-Math.sin(angle)*.02,.2,-Math.cos(angle)*.02);
    }
    @Override public LivingEntity getOwner() {
        return igniter!=null && level() instanceof ServerLevel server && server.getEntity(igniter) instanceof LivingEntity living?living:null;
    }
    @Override public void tick() {
        if(getFuse()<=1 && level() instanceof ServerLevel server) {
            LivingEntity owner=getOwner();
            discard();
            if(kind==ExplosiveKind.NUKE && !GeneralConfig.bool("protection/enableNuke",true)) return;
            float limit=kind==ExplosiveKind.NUKE?(float)GeneralConfig.number("protection/nukeExplosionPowerLimit",60,0,NukeRules.MAX_BLAST):5.5F;
            float effective=Math.min(limit,power);
            if(effective>0) ReactorMeltdown.explosiveBurst(server,position(),effective,kind.dropRate,radiation,this,owner instanceof ServerPlayer player?player:null);
            return;
        }
        super.tick();
    }
    @Override public InteractionResult interact(Player player,InteractionHand hand) {
        var held=player.getItemInHand(hand);
        if (kind != ExplosiveKind.NUKE || !isAlive() || !player.mayBuild() || player.isSpectator()
                || !level().mayInteract(player, blockPosition())) return InteractionResult.PASS;
        boolean electric = held.getItem() instanceof ElectricWrenchItem;
        if (!(held.getItem() instanceof ClassicWrenchItem) && !electric) return InteractionResult.PASS;
        // IC2's electric wrench is also a wrench, but must have the energy for one use.
        if (electric && !EuItemManager.canUse(held, 100)) return InteractionResult.PASS;
        if (!level().isClientSide()) {
            if (electric) {
                if (!EuItemManager.use(held, 100, player)) return InteractionResult.FAIL;
            } else LegacyCraftingToolItem.damageHeldTool(held, 1, player);
            discard();
            player.getInventory().setChanged();
        }
        return InteractionResult.sidedSuccess(level().isClientSide());
    }
    @Override protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);tag.putFloat("Ic2Power",power);tag.putInt("Ic2Radiation",radiation);
        if(igniter!=null) tag.putUUID("Ic2Igniter",igniter);
    }
    @Override protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        float stored=tag.contains("Ic2Power")?tag.getFloat("Ic2Power"):kind==ExplosiveKind.ITNT?5.5F:0;
        power=Float.isFinite(stored)?Math.max(0,Math.min(NukeRules.MAX_BLAST,stored)):0;
        radiation=Math.max(0,Math.min(384,tag.getInt("Ic2Radiation")));
        igniter=tag.hasUUID("Ic2Igniter")?tag.getUUID("Ic2Igniter"):null;
    }
}
