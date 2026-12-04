package com.corvo.abilities.client;

import com.corvo.abilities.CorvoAbilitiesMod;
import com.corvo.abilities.data.CorvoData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = CorvoAbilitiesMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class MorphAndInvisibilityRenderer {
    private static final Map<UUID, LivingEntity> MORPH_CACHE = new HashMap<>();
    private static final Map<UUID, String> MORPH_ID_CACHE = new HashMap<>();

    public static void invalidateCache(UUID playerUuid) {
        MORPH_CACHE.remove(playerUuid);
        MORPH_ID_CACHE.remove(playerUuid);
    }

    public static void clearAllCache() {
        MORPH_CACHE.clear();
        MORPH_ID_CACHE.clear();
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;

        for (Player player : mc.level.players()) {
            String morphId = CorvoData.getMorphId(player);
            if (morphId == null || morphId.isEmpty()) continue;

            LivingEntity dummy = getOrCreateMorphEntity(player, morphId);
            if (dummy != null) {
                dummy.tickCount = player.tickCount;
                dummy.xo = player.xo;
                dummy.yo = player.yo;
                dummy.zo = player.zo;
                dummy.setPosRaw(player.getX(), player.getY(), player.getZ());
                float horizontalSpeed = (float) Math.hypot(player.getX() - player.xo, player.getZ() - player.zo) * 4.0F;
                dummy.walkAnimation.update(Math.min(horizontalSpeed, 1.0F), 0.4F);
            }
        }
    }

    @SubscribeEvent
    public static void onRenderPlayerPre(RenderPlayerEvent.Pre event) {
        Player player = event.getEntity();

        // 1. Полная невидимость (скрывает тело, броню и предметы в руках)
        if (CorvoData.isInvisible(player)) {
            event.setCanceled(true);
            return;
        }

        // 2. Превращение в выбранное мирное животное
        String morphId = CorvoData.getMorphId(player);
        if (morphId == null || morphId.isEmpty()) return;

        LivingEntity dummy = getOrCreateMorphEntity(player, morphId);
        if (dummy == null) return;

        event.setCanceled(true);

        // Синхронизируем повороты тела, головы и состояния анимации
        dummy.yBodyRot = player.yBodyRot;
        dummy.yBodyRotO = player.yBodyRotO;
        dummy.yHeadRot = player.yHeadRot;
        dummy.yHeadRotO = player.yHeadRotO;
        dummy.setYRot(player.getYRot());
        dummy.yRotO = player.yRotO;
        dummy.setXRot(player.getXRot());
        dummy.xRotO = player.xRotO;
        dummy.hurtTime = player.hurtTime;
        dummy.deathTime = player.deathTime;
        dummy.setOnGround(player.onGround());
        dummy.setShiftKeyDown(player.isShiftKeyDown());

        EntityRenderDispatcher dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
        dispatcher.render(
                dummy,
                0.0D, 0.0D, 0.0D,
                player.getYRot(),
                event.getPartialTick(),
                event.getPoseStack(),
                event.getMultiBufferSource(),
                event.getPackedLight()
        );
    }

    private static LivingEntity getOrCreateMorphEntity(Player player, String morphId) {
        UUID uuid = player.getUUID();
        String cachedId = MORPH_ID_CACHE.get(uuid);
        LivingEntity cached = MORPH_CACHE.get(uuid);

        if (cached != null && morphId.equals(cachedId) && cached.level() == player.level()) {
            return cached;
        }

        ResourceLocation rl = ResourceLocation.tryParse(morphId);
        if (rl == null) return null;

        EntityType<?> type = ForgeRegistries.ENTITY_TYPES.getValue(rl);
        if (type == null) return null;

        try {
            Entity created = type.create(player.level());
            if (created instanceof LivingEntity living) {
                MORPH_CACHE.put(uuid, living);
                MORPH_ID_CACHE.put(uuid, morphId);
                return living;
            }
        } catch (Exception ignored) {
        }
        return null;
    }
}
