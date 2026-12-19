package com.shipovskijkorp.ic2modernadapter.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.shipovskijkorp.ic2modernadapter.content.item.tool.NewWrenchItem;
import com.shipovskijkorp.ic2modernadapter.content.item.tool.WrenchHitGrid;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class WrenchGridRenderer {
    private static final double OFFSET = 0.002;

    private WrenchGridRenderer() {}

    public static void draw(PoseStack pose, VertexConsumer lines, Entity viewer,
            double cameraX, double cameraY, double cameraZ, BlockPos pos, BlockState state) {
        if (!(viewer instanceof Player player) || player.isSpectator()
                || !(player.getMainHandItem().getItem() instanceof NewWrenchItem
                    || player.getOffhandItem().getItem() instanceof NewWrenchItem)
                || !NewWrenchItem.showsGrid(state)
                || !(Minecraft.getInstance().hitResult instanceof BlockHitResult hit)
                || hit.getType() != HitResult.Type.BLOCK || !pos.equals(hit.getBlockPos())) return;

        Direction face = hit.getDirection();
        var shape = state.getShape(player.level(), pos);
        if (shape.isEmpty()) return;
        var bounds = shape.bounds();
        double depth = switch (face) {
            case DOWN -> bounds.minY - OFFSET;
            case UP -> bounds.maxY + OFFSET;
            case NORTH -> bounds.minZ - OFFSET;
            case SOUTH -> bounds.maxZ + OFFSET;
            case WEST -> bounds.minX - OFFSET;
            case EAST -> bounds.maxX + OFFSET;
        };
        Vec3 origin = new Vec3(pos.getX() - cameraX, pos.getY() - cameraY, pos.getZ() - cameraZ);
        double minU = face.getAxis() == Direction.Axis.X ? bounds.minZ : bounds.minX;
        double maxU = face.getAxis() == Direction.Axis.X ? bounds.maxZ : bounds.maxX;
        double minV = face.getAxis() == Direction.Axis.Y ? bounds.minZ : bounds.minY;
        double maxV = face.getAxis() == Direction.Axis.Y ? bounds.maxZ : bounds.maxY;
        gridLine(pose, lines, origin, face, depth, minU, maxU, minV, maxV, WrenchHitGrid.LOW);
        gridLine(pose, lines, origin, face, depth, minU, maxU, minV, maxV, WrenchHitGrid.HIGH);
    }

    private static void gridLine(PoseStack pose, VertexConsumer lines, Vec3 origin, Direction face,
            double depth, double minU, double maxU, double minV, double maxV, double cut) {
        if (cut > minU && cut < maxU) {
            WrenchGridLine.draw(pose, lines, point(origin, face, depth, cut, minV),
                    point(origin, face, depth, cut, maxV));
        }
        if (cut > minV && cut < maxV) {
            WrenchGridLine.draw(pose, lines, point(origin, face, depth, minU, cut),
                    point(origin, face, depth, maxU, cut));
        }
    }

    private static Vec3 point(Vec3 origin, Direction face, double depth, double u, double v) {
        return switch (face.getAxis()) {
            case X -> origin.add(depth, v, u);
            case Y -> origin.add(u, depth, v);
            case Z -> origin.add(u, v, depth);
        };
    }
}
