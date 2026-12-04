package com.corvo.abilities.data;

import com.corvo.abilities.CorvoAbilitiesMod;
import com.corvo.abilities.network.ModMessages;
import com.corvo.abilities.network.SyncInvisibilityS2CPacket;
import com.corvo.abilities.network.SyncMarkS2CPacket;
import com.corvo.abilities.network.SyncMorphS2CPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber(modid = CorvoAbilitiesMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class CorvoData {
    public static final String MARK_KEY = "corvo_has_outsider_mark";
    public static final String INVIS_KEY = "corvo_invisibility_active";
    public static final String MORPH_KEY = "corvo_morph_entity";

    public static boolean hasMark(Player player) {
        return player.getPersistentData().getBoolean(MARK_KEY);
    }

    public static boolean isInvisible(Player player) {
        return player.getPersistentData().getBoolean(INVIS_KEY);
    }

    public static String getMorphId(Player player) {
        return player.getPersistentData().getString(MORPH_KEY);
    }

    public static void grantMark(ServerPlayer player, boolean playRevealAnim) {
        player.getPersistentData().putBoolean(MARK_KEY, true);
        ModMessages.sendToPlayer(new SyncMarkS2CPacket(true, playRevealAnim), player);
    }

    public static void setInvisible(ServerPlayer player, boolean invisible) {
        player.getPersistentData().putBoolean(INVIS_KEY, invisible);
        ModMessages.sendToTrackingAndSelf(new SyncInvisibilityS2CPacket(player.getId(), invisible), player);
    }

    public static void setMorph(ServerPlayer player, String entityId) {
        String safeId = entityId == null ? "" : entityId;
        player.getPersistentData().putString(MORPH_KEY, safeId);
        player.refreshDimensions();
        ModMessages.sendToTrackingAndSelf(new SyncMorphS2CPacket(player.getId(), safeId), player);
    }

    public static void syncAllForSelf(ServerPlayer player) {
        ModMessages.sendToPlayer(new SyncMarkS2CPacket(hasMark(player), false), player);
        ModMessages.sendToTrackingAndSelf(new SyncInvisibilityS2CPacket(player.getId(), isInvisible(player)), player);
        ModMessages.sendToTrackingAndSelf(new SyncMorphS2CPacket(player.getId(), getMorphId(player)), player);
    }

    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        boolean hadMark = event.getOriginal().getPersistentData().getBoolean(MARK_KEY);
        event.getEntity().getPersistentData().putBoolean(MARK_KEY, hadMark);
        event.getEntity().getPersistentData().putBoolean(INVIS_KEY, false);
        event.getEntity().getPersistentData().putString(MORPH_KEY, "");
    }

    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) {
            syncAllForSelf(sp);
            sp.refreshDimensions();
        }
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) {
            syncAllForSelf(sp);
            sp.refreshDimensions();
        }
    }

    @SubscribeEvent
    public static void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) {
            syncAllForSelf(sp);
            sp.refreshDimensions();
        }
    }

    @SubscribeEvent
    public static void onStartTracking(PlayerEvent.StartTracking event) {
        if (event.getTarget() instanceof ServerPlayer tracked && event.getEntity() instanceof ServerPlayer viewer) {
            ModMessages.sendToPlayer(new SyncInvisibilityS2CPacket(tracked.getId(), isInvisible(tracked)), viewer);
            ModMessages.sendToPlayer(new SyncMorphS2CPacket(tracked.getId(), getMorphId(tracked)), viewer);
        }
    }

    // Изменение хитбокса и высоты камеры под превращённое животное (работает и на клиенте, и на сервере)
    @SubscribeEvent
    public static void onEntitySize(EntityEvent.Size event) {
        if (!(event.getEntity() instanceof Player player)) return;

        String morphId = getMorphId(player);
        if (morphId == null || morphId.isEmpty()) return;

        ResourceLocation rl = ResourceLocation.tryParse(morphId);
        if (rl == null) return;

        EntityType<?> type = ForgeRegistries.ENTITY_TYPES.getValue(rl);
        if (type == null) return;

        EntityDimensions dims = type.getDimensions();
        if (dims != null && dims.width > 0.05F && dims.height > 0.05F) {
            event.setNewSize(dims);
            event.setNewEyeHeight(Math.max(0.2F, dims.height * 0.85F));
        }
    }

    // Мобы не выбирают невидимого игрока в качестве цели
    @SubscribeEvent
    public static void onLivingChangeTarget(LivingChangeTargetEvent event) {
        if (event.getNewTarget() instanceof Player player && isInvisible(player)) {
            event.setCanceled(true);
        }
    }
}
