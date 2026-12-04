package com.corvo.abilities.util;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class BlinkHelper {
    public static final double MAX_DISTANCE = 20.0;

    public record BlinkTarget(Vec3 position, boolean isLedgeVault) {}

    public static BlinkTarget findTarget(Level level, Player player) {
        Vec3 eyePos = player.getEyePosition();
        Vec3 lookVec = player.getLookAngle();
        Vec3 endPos = eyePos.add(lookVec.scale(MAX_DISTANCE));

        ClipContext clipContext = new ClipContext(
                eyePos,
                endPos,
                ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE,
                player
        );
        BlockHitResult hit = level.clip(clipContext);

        if (hit.getType() == HitResult.Type.BLOCK) {
            Vec3 hitLoc = hit.getLocation();
            Direction face = hit.getDirection();
            BlockPos hitBlockPos = hit.getBlockPos();

            if (face.getAxis().isHorizontal()
                    && (hitLoc.y - hitBlockPos.getY()) > 0.55
                    && level.getBlockState(hitBlockPos.above()).isAir()
                    && level.getBlockState(hitBlockPos.above(2)).isAir()) {
                Vec3 vaultPos = new Vec3(
                        hitBlockPos.getX() + 0.5,
                        hitBlockPos.getY() + 1.05,
                        hitBlockPos.getZ() + 0.5
                );
                return new BlinkTarget(vaultPos, true);
            } else if (face == Direction.UP) {
                return new BlinkTarget(hitLoc.add(0, 0.1, 0), false);
            } else if (face == Direction.DOWN) {
                return new BlinkTarget(hitLoc.add(0, -player.getBbHeight() - 0.1, 0), false);
            } else {
                Vec3 safePos = hitLoc.add(face.getStepX() * 0.65, 0.1, face.getStepZ() * 0.65);
                return new BlinkTarget(safePos, false);
            }
        }

        return new BlinkTarget(endPos, false);
    }
}
