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
    private static final int DASH_TICKS = 4;     // 0.2 сек плавного рывка камеры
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

        // Шлейф частиц Бездны по всей траектории пролёта
        int steps = Math.max(8, (int) (distance * 2.5));
        for (int i = 0; i <= steps; i++) {
            double t = (double) i / steps;
            double x = startPos.x + (targetPos.x - startPos.x) * t;
            double y = startPos.y + 1.0 + (targetPos.y - startPos.y) * t;
            double z = startPos.z + (targetPos.z - startPos.z) * t;

            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, x, y, z, 1, 0.12, 0.18, 0.12, 0.01);
            if (i % 2 == 0) {
                level.sendParticles(ParticleTypes.SQUID_INK, x, y, z, 2, 0.15, 0.25, 0.15, 0.02);
            }
        }

        // Эффекты старта и прибытия
        level.sendParticles(ParticleTypes.REVERSE_PORTAL, startPos.x, startPos.y + 1.0, startPos.z, 22, 0.3, 0.55, 0.3, 0.12);
        level.playSound(null, startPos.x, startPos.y, startPos.z, ModSounds.BLINK.get(), SoundSource.PLAYERS, 0.9F, 0.65F);

        level.sendParticles(ParticleTypes.REVERSE_PORTAL, targetPos.x, targetPos.y + 1.0, targetPos.z, 26, 0.35, 0.6, 0.35, 0.14);
        level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, targetPos.x, targetPos.y + 1.0, targetPos.z, 12, 0.3, 0.4, 0.3, 0.06);
        level.playSound(null, targetPos.x, targetPos.y, targetPos.z, ModSounds.BLINK.get(), SoundSource.PLAYERS, 0.95F, 0.72F);
        level.playSound(null, targetPos.x, targetPos.y, targetPos.z, SoundEvents.PHANTOM_FLAP, SoundSource.PLAYERS, 0.75F, 1.45F);

        // Запускаем плавный быстрый пролёт на сервере и клиенте
        int dashTicks = distance < 3.0 ? 2 : DASH_TICKS;
        CorvoData.startServerBlinkDash(player, startPos, targetPos, dashTicks);
        ModMessages.sendToPlayer(new BlinkEffectS2CPacket(startPos, targetPos, dashTicks, COOLDOWN_TICKS), player);

        COOLDOWNS.put(player.getUUID(), currentTime + COOLDOWN_TICKS);
    }
}
