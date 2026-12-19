package com.shipovskijkorp.ic2modernadapter.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.world.phys.Vec3;

final class WrenchGridLine {
    private WrenchGridLine() {}

    static void draw(PoseStack pose, VertexConsumer vertices, Vec3 start, Vec3 end) {
        Vec3 direction = end.subtract(start).normalize();
        add(pose.last(), vertices, start, direction);
        add(pose.last(), vertices, end, direction);
    }

    private static void add(PoseStack.Pose pose, VertexConsumer vertices, Vec3 point, Vec3 direction) {
        vertices.vertex(pose.pose(), (float)point.x, (float)point.y, (float)point.z)
                .color(0, 0, 0, 160)
                .normal(pose.normal(), (float)direction.x, (float)direction.y, (float)direction.z).endVertex();
    }
}
