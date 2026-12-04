package com.corvo.abilities.util;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class BlinkHelper {
    public static final double MAX_DISTANCE = 50.0;

    public record BlinkTarget(Vec3 position, boolean isLedgeVault, boolean isSafe) {}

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

        Vec3 candidate;
        boolean ledgeVault = false;

        if (hit.getType() == HitResult.Type.BLOCK) {
            Vec3 hitLoc = hit.getLocation();
            Direction face = hit.getDirection();
            BlockPos hitBlockPos = hit.getBlockPos();

            // Авто-запрыгивание на край уступа
            if (face.getAxis().isHorizontal() && (hitLoc.y - hitBlockPos.getY()) > 0.50) {
                Vec3 vaultCandidate = new Vec3(
                        hitBlockPos.getX() + 0.5,
                        hitBlockPos.getY() + 1.02,
                        hitBlockPos.getZ() + 0.5
                );
                if (isPositionSafe(level, player, vaultCandidate)) {
                    return new BlinkTarget(vaultCandidate, true, true);
                }
            }

            if (face == Direction.UP) {
                candidate = hitLoc.add(0, 0.06, 0);
            } else if (face == Direction.DOWN) {
                candidate = hitLoc.add(0, -player.getBbHeight() - 0.12, 0);
            } else {
                double halfW = player.getBbWidth() * 0.5 + 0.18;
                candidate = hitLoc.add(face.getStepX() * halfW, 0.06, face.getStepZ() * halfW);
            }
        } else {
            candidate = endPos;
        }

        // Проверка анти-застревания в стенах и потолке
        Vec3 safePos = findNearestSafePosition(level, player, candidate, eyePos);
        if (safePos != null) {
            return new BlinkTarget(safePos, ledgeVault, true);
        }

        return new BlinkTarget(player.position(), false, false);
    }

    public static boolean isPositionSafe(Level level, Player player, Vec3 pos) {
        EntityDimensions dims = player.getDimensions(player.getPose());
        AABB box = dims.makeBoundingBox(pos).deflate(0.02);
        return level.noCollision(player, box);
    }

    private static Vec3 findNearestSafePosition(Level level, Player player, Vec3 candidate, Vec3 eyePos) {
        if (isPositionSafe(level, player, candidate)) {
            return candidate;
        }

        // 1. Проверяем небольшие смещения по вертикали (потолок / пол / ступенька)
        double[] yOffsets = {0.5, 1.0, -0.5, -1.0, -player.getBbHeight(), 1.5};
        for (double dy : yOffsets) {
            Vec3 test = candidate.add(0, dy, 0);
            if (isPositionSafe(level, player, test)) {
                return test;
            }
        }

        // 2. Отступаем назад по лучу взгляда, чтобы не врезаться в стену или угол
        Vec3 dirToEye = eyePos.subtract(candidate);
        double dist = dirToEye.length();
        if (dist > 0.2) {
            Vec3 unitBack = dirToEye.scale(1.0 / dist);
            for (double step = 0.4; step <= Math.min(dist, 4.0); step += 0.4) {
                Vec3 backPos = candidate.add(unitBack.scale(step));
                if (isPositionSafe(level, player, backPos)) {
                    return backPos;
                }
                Vec3 backDown = backPos.add(0, -0.8, 0);
                if (isPositionSafe(level, player, backDown)) {
                    return backDown;
                }
            }
        }

        return null;
    }
}
