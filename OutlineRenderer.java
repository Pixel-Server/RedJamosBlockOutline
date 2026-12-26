package dev.blockoutline;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class OutlineRenderer {
    /** Keeps the lines just outside the block so they do not flicker. */
    private static final double OFFSET = 0.002;

    private OutlineRenderer() {}

    public static void tick(Minecraft client) {
        Config config = Config.get();
        if (!config.enabled || client.level == null || client.player == null || client.options.hideGui) return;
        if (!(client.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) return;

        BlockPos pos = hit.getBlockPos();
        BlockState state = client.level.getBlockState(pos);
        if (state.isAir()) return;
        VoxelShape shape = state.getShape(client.level, pos, CollisionContext.of(client.player));
        if (shape.isEmpty()) return;

        AABB box = shape.bounds();
        Vec3 center = box.getCenter();
        try (var ignored = client.collectPerTickGizmos()) {
            if (config.topOnly) {
                double y = box.maxY;
                Vec3 a = point(pos, center, box.minX, y, box.minZ);
                Vec3 b = point(pos, center, box.maxX, y, box.minZ);
                Vec3 c = point(pos, center, box.maxX, y, box.maxZ);
                Vec3 d = point(pos, center, box.minX, y, box.maxZ);
                line(config, a, b);
                line(config, b, c);
                line(config, c, d);
                line(config, d, a);
            } else {
                shape.forAllEdges((x1, y1, z1, x2, y2, z2) ->
                        line(config, point(pos, center, x1, y1, z1), point(pos, center, x2, y2, z2)));
            }
        }
    }

    private static Vec3 point(BlockPos pos, Vec3 center, double x, double y, double z) {
        return new Vec3(
                pos.getX() + x + (x < center.x ? -OFFSET : OFFSET),
                pos.getY() + y + (y < center.y ? -OFFSET : OFFSET),
                pos.getZ() + z + (z < center.z ? -OFFSET : OFFSET));
    }

    private static void line(Config config, Vec3 from, Vec3 to) {
        var properties = Gizmos.line(from, to, 0xFF000000 | config.color, config.width);
        if (config.seeThrough) properties.setAlwaysOnTop();
    }
}
