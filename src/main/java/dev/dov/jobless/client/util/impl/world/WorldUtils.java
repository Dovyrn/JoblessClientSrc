package dev.dov.jobless.client.util.impl.world;

import com.oracle.truffle.regex.charset.CompressedCodePointSet;
import dev.dov.jobless.client.util.Globals;
import lombok.experimental.UtilityClass;
import net.minecraft.block.*;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.EmptyBlockView;

@UtilityClass
public class WorldUtils implements Globals {

    public boolean isInWeb(LivingEntity entity) {
        Box boundingBox = entity.getBoundingBox();
        return BlockPos.stream(boundingBox)
                .anyMatch(blockPos -> entity.getWorld().getBlockState(blockPos).getBlock() == Blocks.COBWEB);
    }

    public boolean collides(Box box) {
        return mc.world.getBlockCollisions(null, box).iterator().hasNext();
    }

    public boolean collides(double x, double y, double z) {
        return collides(mc.player.getBoundingBox().offset(x, y, z));
    }
    public static boolean isReplaceable(BlockPos blockPos) {
        return isReplaceable(mc.world.getBlockState(blockPos),blockPos);
    }

    public static boolean isReplaceable(BlockState block,BlockPos pos) {
        if (!block.isReplaceable()) return false;
        if (!(block.getBlock() instanceof SnowBlock)) return true;
        VoxelShape shape = block.getCollisionShape(EmptyBlockView.INSTANCE, pos);
        return shape.getMax(Direction.Axis.Y) <= 0.125;
    }


    public Vec3d getCenterPos(BlockPos pos, Direction side) {
        Vec3d center = new Vec3d(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
        return center.add(
                0.5 * side.getOffsetX(),
                0.5 * side.getOffsetY(),
                0.5 * side.getOffsetZ()
        );

    }

}