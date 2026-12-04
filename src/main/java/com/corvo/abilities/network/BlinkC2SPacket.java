package com.corvo.abilities.network;

import com.corvo.abilities.data.CorvoData;
import com.corvo.abilities.sound.ModSounds;
import com.corvo.abilities.util.BlinkHelper;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;

public class BlinkC2SPacket {
    public static final int COOLDOWN_TICKS = 60; // 3 секунды
    private static final Map<UUID, Long> COOLDOWNS = new HashMap<>();

    public BlinkC2SPacket() {}

    public BlinkC2SPacket(FriendlyByteBuf buf) {}

    public void toBytes(FriendlyByteBuf buf) {}

    public void handle(Supplier<NetworkEvent.Context> supplier) {
        ServerPlayer player = supplier.get().getSender();
        if (player == null || !CorvoData.hasMark(player)) return;

        ServerLevel level = player.serverLevel();
        long currentTime = level.getGameTime();
        long readyTime = COOLDOWNS.getOrDefault(player.getUUID(), 0L);

        if (currentTime < readyTime) {
            return;
        }

        Vec3 startPos = player.position();
        BlinkHelper.BlinkTarget target = BlinkHelper.findTarget(level, player);
        if (!target.isSafe()) {
            player.displayClientMessage(Component.literal("§cНедостаточно места для Переноса!"), true);
            return;
        }

        Vec3 targetPos = target.position();
        double distance = startPos.distanceTo(targetPos);
        if (distance < 0.35) return;

        // Шлейф чёрной тени вдоль траектории до 50 блоков (ограничиваем кол-во точек, чтобы не лагало)
        int steps = Math.max(10, Math.min(48, (int) (distance * 1.4)));
        for (int i = 0; i <= steps; i++) {
            double t = (double) i / steps;
            double x = startPos.x + (targetPos.x - startPos.x) * t;
            double y = startPos.y + 1.0 + (targetPos.y - startPos.y) * t;
            double z = startPos.z + (targetPos.z - startPos.z) * t;

            level.sendParticles(ParticleTypes.SQUID_INK, x, y, z, 2, 0.16, 0.28, 0.16, 0.02);
            if (i % 2 == 0) {
                level.sendParticles(ParticleTypes.SMOKE, x, y, z, 2, 0.14, 0.24, 0.14, 0.01);
            }
            if (i % 3 == 0) {
                level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, x, y, z, 1, 0.10, 0.16, 0.10, 0.01);
            }
        }

        // Резкий звук рассечения воздуха и тени (без звука эндермена/зелья)
        level.sendParticles(ParticleTypes.LARGE_SMOKE, startPos.x, startPos.y + 1.0, startPos.z, 18, 0.32, 0.6, 0.32, 0.04);
        level.sendParticles(ParticleTypes.SQUID_INK, startPos.x, startPos.y + 1.0, startPos.z, 22, 0.35, 0.6, 0.35, 0.06);
        level.playSound(null, startPos.x, startPos.y, startPos.z, ModSounds.BLINK.get(), SoundSource.PLAYERS, 0.85F, 0.55F);
        level.playSound(null, startPos.x, startPos.y, startPos.z, SoundEvents.PHANTOM_FLAP, SoundSource.PLAYERS, 0.85F, 0.68F);

        level.sendParticles(ParticleTypes.LARGE_SMOKE, targetPos.x, targetPos.y + 1.0, targetPos.z, 18, 0.35, 0.6, 0.35, 0.04);
        level.sendParticles(ParticleTypes.SQUID_INK, targetPos.x, targetPos.y + 1.0, targetPos.z, 24, 0.35, 0.6, 0.35, 0.06);
        level.playSound(null, targetPos.x, targetPos.y, targetPos.z, ModSounds.BLINK.get(), SoundSource.PLAYERS, 0.90F, 0.68F);
        level.playSound(null, targetPos.x, targetPos.y, targetPos.z, SoundEvents.PHANTOM_FLAP, SoundSource.PLAYERS, 0.80F, 0.82F);

        // Длительность теневого рывка (4-8 тиков в зависимости от дистанции до 50 блоков)
        int dashTicks = Math.max(4, Math.min(8, (int) (distance / 7.0) + 3));
        CorvoData.startServerBlinkDash(player, startPos, targetPos, dashTicks);

        // Превращаем персонажа в тень на время телепортации для всех игроков вокруг и самого игрока
        ModMessages.sendToTrackingAndSelf(new SyncBlinkShadowS2CPacket(player.getId(), dashTicks + 1), player);
        ModMessages.sendToPlayer(new BlinkEffectS2CPacket(startPos, targetPos, dashTicks, COOLDOWN_TICKS), player);

        COOLDOWNS.put(player.getUUID(), currentTime + COOLDOWN_TICKS);
    }
}
