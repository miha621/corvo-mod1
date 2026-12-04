package com.corvo.abilities.client;

import com.corvo.abilities.CorvoAbilitiesMod;
import com.corvo.abilities.network.BlinkC2SPacket;
import com.corvo.abilities.network.DoubleJumpC2SPacket;
import com.corvo.abilities.network.ModMessages;
import com.corvo.abilities.network.ToggleDarkVisionC2SPacket;
import com.corvo.abilities.network.ToggleInvisibilityC2SPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = CorvoAbilitiesMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class ClientEvents {
    private static boolean canDoubleJump = false;
    private static boolean wasJumpKeyDown = false;
    private static boolean wasBlinkKeyDown = false;

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null) return;

        ClientAbilityState.tick();

        // 1. Перенос (удержание R — прицел, отпускание — телепорт)
        boolean blinkKeyDown = ModKeyBindings.BLINK_KEY.isDown();
        if (mc.screen == null) {
            if (blinkKeyDown && !wasBlinkKeyDown) {
                if (ClientAbilityState.hasOutsiderMark) {
                    ClientAbilityState.isAimingBlink = true;
                } else {
                    player.displayClientMessage(Component.literal("§7У вас нет Метки Чужого. Введите /GR74_ghost"), true);
                }
            } else if (!blinkKeyDown && wasBlinkKeyDown && ClientAbilityState.isAimingBlink) {
                ClientAbilityState.isAimingBlink = false;
                if (ClientAbilityState.hasOutsiderMark) {
                    ModMessages.sendToServer(new BlinkC2SPacket());
                }
            }
        } else {
            ClientAbilityState.isAimingBlink = false;
        }
        wasBlinkKeyDown = blinkKeyDown;

        // 2. Тёмное зрение (V)
        while (ModKeyBindings.DARK_VISION_KEY.consumeClick()) {
            if (!ClientAbilityState.hasOutsiderMark) {
                player.displayClientMessage(Component.literal("§7У вас нет Метки Чужого. Введите /GR74_ghost"), true);
                continue;
            }
            ClientAbilityState.darkVisionActive = !ClientAbilityState.darkVisionActive;
            ModMessages.sendToServer(new ToggleDarkVisionC2SPacket(ClientAbilityState.darkVisionActive));
            player.displayClientMessage(
                    Component.literal(ClientAbilityState.darkVisionActive ? "§6Тёмное зрение: ВКЛ" : "§7Тёмное зрение: ВЫКЛ"),
                    true
            );
        }

        // 3. Невидимость (C)
        while (ModKeyBindings.INVISIBILITY_KEY.consumeClick()) {
            if (!ClientAbilityState.hasOutsiderMark) {
                player.displayClientMessage(Component.literal("§7У вас нет Метки Чужого. Введите /GR74_ghost"), true);
                continue;
            }
            ModMessages.sendToServer(new ToggleInvisibilityC2SPacket());
        }

        // 4. Меню превращения в мирных животных (M)
        while (ModKeyBindings.MORPH_MENU_KEY.consumeClick()) {
            if (!ClientAbilityState.hasOutsiderMark) {
                player.displayClientMessage(Component.literal("§7У вас нет Метки Чужого. Введите /GR74_ghost"), true);
                continue;
            }
            if (mc.screen == null) {
                mc.setScreen(new MorphSelectionScreen());
            }
        }

        // 5. Двойной прыжок (Проворство)
        if (!ClientAbilityState.hasOutsiderMark) {
            wasJumpKeyDown = mc.options.keyJump.isDown();
            return;
        }

        if (player.onGround() || player.isInWater() || player.onClimbable()) {
            canDoubleJump = true;
        }

        boolean isJumpKeyDown = mc.options.keyJump.isDown();
        if (isJumpKeyDown && !wasJumpKeyDown && mc.screen == null) {
            if (canDoubleJump
                    && !player.onGround()
                    && !player.getAbilities().flying
                    && !player.isInWater()
                    && !player.isFallFlying()
                    && !player.onClimbable()
                    && !player.isPassenger()) {

                canDoubleJump = false;
                Vec3 motion = player.getDeltaMovement();
                player.setDeltaMovement(motion.x * 1.15, 0.58, motion.z * 1.15);
                player.hasImpulse = true;

                ModMessages.sendToServer(new DoubleJumpC2SPacket());
            }
        }
        wasJumpKeyDown = isJumpKeyDown;
    }

    @SubscribeEvent
    public static void onPlayerLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        ClientAbilityState.reset();
        wasBlinkKeyDown = false;
        wasJumpKeyDown = false;
    }
}
