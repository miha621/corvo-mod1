package com.corvo.abilities.command;

import com.corvo.abilities.CorvoAbilitiesMod;
import com.corvo.abilities.data.CorvoData;
import com.corvo.abilities.item.ModItems;
import com.corvo.abilities.sound.ModSounds;
import net.minecraft.commands.Commands;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.ServerChatEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = CorvoAbilitiesMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ModCommands {

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("GR74_ghost")
                        .executes(context -> {
                            ServerPlayer player = context.getSource().getPlayerOrException();
                            activateOutsiderMark(player);
                            return 1;
                        })
        );

        event.getDispatcher().register(
                Commands.literal("GR73-ghost")
                        .executes(context -> {
                            ServerPlayer player = context.getSource().getPlayerOrException();
                            giveCorvoArmorSet(player);
                            return 1;
                        })
        );
    }

    @SubscribeEvent
    public static void onServerChat(ServerChatEvent event) {
        String text = event.getRawText().trim();
        if (text.equals("GR74_ghost")) {
            event.setCanceled(true);
            activateOutsiderMark(event.getPlayer());
        } else if (text.equals("GR73-ghost")) {
            event.setCanceled(true);
            giveCorvoArmorSet(event.getPlayer());
        }
    }

    private static void giveCorvoArmorSet(ServerPlayer player) {
        equipOrGive(player, EquipmentSlot.HEAD, new ItemStack(ModItems.CORVO_MASK.get()));
        equipOrGive(player, EquipmentSlot.CHEST, new ItemStack(ModItems.CORVO_CHESTPLATE.get()));
        equipOrGive(player, EquipmentSlot.LEGS, new ItemStack(ModItems.CORVO_LEGGINGS.get()));
        equipOrGive(player, EquipmentSlot.FEET, new ItemStack(ModItems.CORVO_BOOTS.get()));

        ServerLevel level = player.serverLevel();
        level.sendParticles(ParticleTypes.SMOKE, player.getX(), player.getY() + 1.1, player.getZ(), 28, 0.45, 0.7, 0.45, 0.03);
        level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, player.getX(), player.getY() + 1.1, player.getZ(), 16, 0.4, 0.65, 0.4, 0.02);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ARMOR_EQUIP_NETHERITE, SoundSource.PLAYERS, 1.0F, 0.85F);

        player.displayClientMessage(Component.literal("§6Вы получили полный комплект брони Корво Аттано."), true);
    }

    private static void equipOrGive(ServerPlayer player, EquipmentSlot slot, ItemStack stack) {
        if (player.getItemBySlot(slot).isEmpty()) {
            player.setItemSlot(slot, stack);
        } else if (!player.getInventory().add(stack)) {
            player.drop(stack, false);
        }
    }

    private static void activateOutsiderMark(ServerPlayer player) {
        boolean alreadyHad = CorvoData.hasMark(player);
        CorvoData.grantMark(player, true);

        ServerLevel level = player.serverLevel();
        double px = player.getX();
        double py = player.getY();
        double pz = player.getZ();

        for (int i = 0; i < 40; i++) {
            double angle = i * 0.45;
            double radius = 1.2 - (i / 40.0) * 0.8;
            double yOffset = (i / 40.0) * 2.2;
            double x = px + Math.cos(angle) * radius;
            double z = pz + Math.sin(angle) * radius;

            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, x, py + yOffset, z, 1, 0, 0, 0, 0.01);
            level.sendParticles(ParticleTypes.ENCHANT, x, py + yOffset, z, 2, 0.1, 0.1, 0.1, 0.2);
        }
        level.sendParticles(ParticleTypes.END_ROD, px, py + 1.1, pz, 25, 0.4, 0.6, 0.4, 0.08);

        level.playSound(null, px, py, pz, ModSounds.MARK_RECEIVE.get(), SoundSource.PLAYERS, 1.0F, 0.75F);
        level.playSound(null, px, py, pz, SoundEvents.WITHER_SPAWN, SoundSource.PLAYERS, 0.25F, 1.8F);

        if (alreadyHad) {
            player.displayClientMessage(Component.literal("§6Метка Чужого ярко вспыхнула на вашей правой руке."), true);
        } else {
            player.displayClientMessage(Component.literal("§6Чужой коснулся вас. Метка появилась на правой руке."), true);
        }
    }
}
