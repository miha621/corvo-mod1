package com.corvo.abilities.client;

import com.corvo.abilities.data.CorvoData;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

public class ClientAbilityState {
    public static final int MAX_BLINK_ANIM_TICKS = 10;
    public static final int MAX_MARK_REVEAL_TICKS = 50;

    public static boolean hasOutsiderMark = false;
    public static boolean darkVisionActive = false;
    public static boolean isAimingBlink = false;

    public static int blinkAnimTicks = 0;
    public static int markRevealTicks = 0;
    public static float aimProgress = 0.0F;

    public static void handleMarkSync(boolean hasMark, boolean playRevealAnim) {
        hasOutsiderMark = hasMark;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            mc.player.getPersistentData().putBoolean(CorvoData.MARK_KEY, hasMark);
        }
        if (!hasMark) {
            darkVisionActive = false;
            isAimingBlink = false;
        }
        if (playRevealAnim && hasMark) {
            markRevealTicks = MAX_MARK_REVEAL_TICKS;
        }
    }

    public static void handleInvisibilitySync(int playerId, boolean invisible) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        Entity entity = mc.level.getEntity(playerId);
        if (entity instanceof Player player) {
            player.getPersistentData().putBoolean(CorvoData.INVIS_KEY, invisible);
        }
    }

    public static void handleMorphSync(int playerId, String entityId) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        Entity entity = mc.level.getEntity(playerId);
        if (entity instanceof Player player) {
            player.getPersistentData().putString(CorvoData.MORPH_KEY, entityId == null ? "" : entityId);
            MorphAndInvisibilityRenderer.invalidateCache(player.getUUID());
            player.refreshDimensions();
        }
    }

    public static boolean isLocalPlayerInvisible() {
        Minecraft mc = Minecraft.getInstance();
        return mc.player != null && CorvoData.isInvisible(mc.player);
    }

    public static void triggerBlinkEffect() {
        blinkAnimTicks = MAX_BLINK_ANIM_TICKS;
    }

    public static void tick() {
        if (blinkAnimTicks > 0) {
            blinkAnimTicks--;
        }
        if (markRevealTicks > 0) {
            markRevealTicks--;
        }
        if (isAimingBlink) {
            aimProgress = Math.min(1.0F, aimProgress + 0.25F);
        } else {
            aimProgress = Math.max(0.0F, aimProgress - 0.25F);
        }
    }

    public static void reset() {
        hasOutsiderMark = false;
        darkVisionActive = false;
        isAimingBlink = false;
        blinkAnimTicks = 0;
        markRevealTicks = 0;
        aimProgress = 0.0F;
        MorphAndInvisibilityRenderer.clearAllCache();
    }
}
