package com.shipovskijkorp.ic2modernadapter.content.block;

import com.shipovskijkorp.ic2modernadapter.content.ContentIdentity;
import com.shipovskijkorp.ic2modernadapter.content.item.armor.QuantumMotion;
import com.shipovskijkorp.ic2modernadapter.magnetizer.AbstractMagnetizerBlockEntity;
import com.shipovskijkorp.ic2modernadapter.magnetizer.MagnetizerRules;
import com.shipovskijkorp.ic2modernadapter.magnetizer.MagnetizerContact;
import com.shipovskijkorp.ic2modernadapter.mixin.QuantumFlightConnectionAccessor;
import java.util.ArrayList;
import java.util.List;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Iron pole: horizontal fence links disable the magnetic lift. */
public final class IronFenceBlock extends FenceBlock {
    private static final Direction[] SIDES = {Direction.NORTH,Direction.EAST,Direction.SOUTH,Direction.WEST};
    private static final BooleanProperty[] LINKS = {NORTH,EAST,SOUTH,WEST};
    private static final VoxelShape[] OUTLINE = shapes(16), COLLISION = shapes(24);
    private static final WeakHashMap<Player,MagnetizerContact> CLIENT_CONTACT = new WeakHashMap<>(), SERVER_CONTACT = new WeakHashMap<>();
    public IronFenceBlock(Properties properties) { super(properties); }
    private static VoxelShape[] shapes(int height) {
        VoxelShape[] result = new VoxelShape[16];
        VoxelShape[] arms = {Block.box(6,0,0,10,height,6), Block.box(10,0,6,16,height,10),
                Block.box(6,0,10,10,height,16),Block.box(0,0,6,6,height,10)};
        for (int i=0;i<16;i++) {
            VoxelShape shape = Block.box(6,0,6,10,height,10);
            for (int j=0;j<4;j++) if ((i & (1<<j)) != 0) shape = Shapes.or(shape,arms[j]);
            result[i] = shape;
        }
        return result;
    }
    private static int mask(BlockState state) {
        int result = 0;
        for (int i=0;i<4;i++) if (state.getValue(LINKS[i])) result |= 1<<i;
        return result;
    }
    @Override public VoxelShape getShape(BlockState state,BlockGetter level,BlockPos pos,CollisionContext context) { return OUTLINE[mask(state)]; }
    @Override public VoxelShape getCollisionShape(BlockState state,BlockGetter level,BlockPos pos,CollisionContext context) { return COLLISION[mask(state)]; }
    private static boolean facesPole(BlockState state,Direction side) {
        return AbstractMagnetizerBlockEntity.isMagnetizer(state) && state.getValue(MachineFacingBlock.FACING) == side.getOpposite();
    }
    private static BlockState links(BlockState state,BlockGetter level,BlockPos pos) {
        boolean fence = false;
        for (Direction side:SIDES) fence |= level.getBlockState(pos.relative(side)).getBlock() instanceof FenceBlock;
        for (int i=0;i<4;i++) {
            BlockState adjacent = level.getBlockState(pos.relative(SIDES[i]));
            state = state.setValue(LINKS[i], adjacent.getBlock() instanceof FenceBlock || (!fence && facesPole(adjacent,SIDES[i])));
        }
        return state;
    }
    @Override public BlockState getStateForPlacement(BlockPlaceContext context) {
        return links(super.getStateForPlacement(context),context.getLevel(),context.getClickedPos());
    }
    @Override public BlockState updateShape(BlockState state,Direction direction,BlockState neighbor,LevelAccessor level,BlockPos pos,BlockPos neighborPos) {
        return links(super.updateShape(state,direction,neighbor,level,pos,neighborPos),level,pos);
    }
    private static boolean loaded(Level level,BlockPos pos) { return !level.isOutsideBuildHeight(pos) && level.hasChunkAt(pos); }
    private static boolean isolated(Level level,BlockPos pos) {
        if (!loaded(level,pos) || !(level.getBlockState(pos).getBlock() instanceof IronFenceBlock)) return false;
        for (Direction side:SIDES) {
            BlockPos neighbor = pos.relative(side);
            if (!loaded(level,neighbor) || level.getBlockState(neighbor).getBlock() instanceof FenceBlock) return false;
        }
        return true;
    }
    private static void collect(Level level,BlockPos pos,List<BlockPos> result) {
        for (Direction side:SIDES) {
            BlockPos adjacent = pos.relative(side);
            BlockState state = level.getBlockState(adjacent);
            if (!facesPole(state,side)) continue;
            boolean powered = level.isClientSide() ? state.getValue(MachineFacingBlock.ACTIVE)
                    : level.getBlockEntity(adjacent) instanceof AbstractMagnetizerBlockEntity machine && machine.canBoost();
            if (powered) result.add(adjacent);
        }
    }
    private static List<BlockPos> providers(Level level,BlockPos pos) {
        List<BlockPos> result = new ArrayList<>();
        if (!isolated(level,pos)) return result;
        collect(level,pos,result);
        boolean down = true, up = true;
        for (int distance=1;result.isEmpty() && distance<=MagnetizerRules.RANGE && (down || up);distance++) {
            BlockPos below = pos.below(distance), above = pos.above(distance);
            if (down && (down = isolated(level,below))) collect(level,below,result);
            if (up && (up = isolated(level,above))) collect(level,above,result);
        }
        return result;
    }
    public static boolean metalBoots(Player player) {
        var stack = player.getItemBySlot(EquipmentSlot.FEET);
        return stack.is(Items.IRON_BOOTS) || stack.is(Items.GOLDEN_BOOTS) || stack.is(Items.CHAINMAIL_BOOTS)
                || switch (ContentIdentity.itemPath(stack)) { case "bronze_boots","nano_boots","quantum_boots","static_boots" -> true; default -> false; };
    }
    private static WeakHashMap<Player,MagnetizerContact> contacts(Level level) {
        return level.isClientSide() ? CLIENT_CONTACT : SERVER_CONTACT;
    }
    /** Reuse recent collision callbacks; no per-player world scan when not using a pole. */
    public static boolean nearPole(Player player) {
        Level level = player.level();
        MagnetizerContact contact = contacts(level).get(player);
        return contact != null && contact.recent(level, level.getGameTime());
    }
    @Override public void entityInside(BlockState state,Level level,BlockPos pos,Entity entity) {
        if (!(entity instanceof Player player) || !player.isAlive() || player.isSpectator()
                || player.getAbilities().flying || player.isPassenger() || player.isFallFlying() || player.isSleeping()) return;
        // Only the local client predicts its own motion. The logical server owns EU consumption.
        if (level.isClientSide() && !player.isLocalPlayer()) return;
        // IC2 applies one boost for each pole cell intersecting the player. A single boost
        // for the entire player tick cannot overcome normal gravity from rest in modern MC.
        // Suppress repeated callbacks for the SAME cell (e.g. multiple movement packets),
        // but keep the second/third distinct cell's impulse and matching energy debit.
        MagnetizerContact contact = contacts(level).computeIfAbsent(player, ignored -> new MagnetizerContact());
        boolean first = contact.visit(level, level.getGameTime(), pos.asLong());
        player.fallDistance = 0;
        if (!first) return;
        List<BlockPos> powered = providers(level,pos);
        if (powered.isEmpty()) return;
        if (!level.isClientSide()) {
            for (BlockPos source:powered) if (level.getBlockEntity(source) instanceof AbstractMagnetizerBlockEntity machine)
                machine.boost(powered.size());
        }
        var motion = player.getDeltaMovement();
        boolean descending = player.isShiftKeyDown();
        double vertical = MagnetizerRules.vertical(motion.y,true,descending,metalBoots(player),QuantumMotion.slowLift(player));
        player.setDeltaMovement(motion.x,vertical,motion.z);
        if (player instanceof ServerPlayer server && !descending)
            ((QuantumFlightConnectionAccessor)server.connection).ic2ma$setAboveGroundTickCount(0);
    }
}
