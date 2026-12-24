package io.github.amiralimollaei.mods.thesoundofwalking.world.compat.sable;

//? if 1.21.1 {
/*import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.companion.math.BoundingBox3d;
import dev.ryanhcode.sable.sublevel.SubLevel;
import io.github.amiralimollaei.mods.thesoundofwalking.api.SubLevelExtension;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Tuple;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Optional;
*///?}

/// See https://modsrc.dev/1/ZAhKrMSS/gmNrd01B/com/jdynamo/pfsable/SableFootstepResolver
public class SableSubLevelExtension /*? if 1.21.1 {*/ /*implements SubLevelExtension *//*?}*/ {
    //? if 1.21.1 {
    /*private static final ThreadLocal<SableFooting> sableFooting = new ThreadLocal<>();

    @Override
    public Optional<BlockState> getBlockStateAt(Entity entity, BlockPos pos) {
        BlockState sableState = getSableBlockStateAt(entity, pos);
        if (sableState != null && !sableState.isAir()) {
            return Optional.of(sableState);
        }
        // not included in Sable's SubLevel
        return Optional.empty();
    }

    private record SableFooting(BlockPos pos, BlockPos subLevelPos, BlockState state, SubLevel subLevel) {}

    private BlockState getSableBlockStateAt(Entity entity, BlockPos pos) {
        SableFooting footing = resolveSableState(entity, pos);
        if (footing == null) {
            return null;
        }
        sableFooting.set(footing);
        return footing.state.getAppearance(entity.level(), footing.subLevelPos, Direction.UP, footing.state, footing.subLevelPos);
    }

    private SableFooting resolveSableState(Entity entity, BlockPos pos) {
        SubLevel subLevel = Sable.HELPER.getTrackingOrVehicleSubLevel(entity);
        if (subLevel == null) {
            subLevel = Sable.HELPER.getContaining(entity);
        }
        if (subLevel == null) {
            // not included in Sable's SubLevel
            sableFooting.remove();
            return null;
        }
        BlockPos subLevelPos = BlockPos.containing(subLevel.logicalPose().transformPositionInverse(Vec3.atCenterOf(pos)));
        Tuple<BlockPos, BlockState> footPos = findLevelFootPos(entity.level(), subLevelPos);
        if (footPos == null) {
            // not included in Sable's SubLevel
            sableFooting.remove();
            return null;
        }
        return new SableFooting(pos, footPos.getA(), footPos.getB(), subLevel);
    }

    private Tuple<BlockPos, BlockState> findLevelFootPos(Level world, BlockPos subLevelPos) {
        BlockPos[] candidates = {
                subLevelPos,
                subLevelPos.offset(0, -1, 0),
                subLevelPos.offset(0, -2, 0),
                subLevelPos.offset(0, 0, -1),
                subLevelPos.offset(0, 0, 1),
                subLevelPos.offset(1, 0, 0),
                subLevelPos.offset(-1, 0, 0),
                subLevelPos.offset(0, -1, -1),
                subLevelPos.offset(0, -1, 1),
                subLevelPos.offset(1, -1, 0),
                subLevelPos.offset(-1, -1, 0),
        };
        for (BlockPos candidate : candidates) {
            BlockState state = world.getBlockState(candidate);
            if (!state.isAir()) {
                return new Tuple<>(candidate.immutable(), state);
            }
        }
        return null;
    }

    @Override
    public Optional<Boolean> checkCollision(Level world, BlockState state, BlockPos pos, AABB collider) {
        SableFooting footing = sableFooting.get();
        if (footing == null || !footing.pos.equals(pos)) {
            // not included in Sable's SubLevel
            sableFooting.remove();
            return Optional.empty();
        }
        BoundingBox3d localCollider = new BoundingBox3d(collider);
        localCollider.transformInverse(footing.subLevel.logicalPose());
        VoxelShape shape = footing.state.getCollisionShape(world, footing.subLevelPos);
        if (shape.isEmpty()) {
            shape = footing.state.getShape(world, footing.subLevelPos);
        }
        if (shape.isEmpty()) {
            return Optional.of(true);
        }
        return Optional.of(shape.bounds().move(footing.subLevelPos).intersects(localCollider.toMojang()));
    }
    *///?}
}
