package com.corvo.abilities.client;

import com.corvo.abilities.CorvoAbilitiesMod;
import com.corvo.abilities.network.BlinkC2SPacket;
import com.corvo.abilities.network.DoubleJumpC2SPacket;
import com.corvo.abilities.network.ModMessages;
import com.corvo.abilities.network.ToggleDarkVisionC2SPacket;
import com.corvo.abilities.network.ToggleInvisibilityC2SPacket;
import com.corvo.abilities.sound.ModSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = CorvoAbilitiesMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class ClientEvents {
    private static boolean canDoubleJump = false;
    private static boolean wasJumpKeyDown = false;
    private static boolean wasBlinkKeyDown = false;
    private static boolean wasMaskZooming = false;

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null) return;

        ClientAbilityState.tick(player);

        // 0. Механический звук выдвижения и складывания окуляра маски Корво (Z)
        boolean maskZoomingNow = OutsiderMarkRenderer.isUsingMaskZoom();
        if (maskZoomingNow && !wasMaskZooming) {
            player.playSound(ModSounds.MASK_LENS_OPEN.get(), 0.35F, 1.85F);
            player.playSound(SoundEvents.SPYGLASS_USE, 0.85F, 1.0F);
        } else if (!maskZoomingNow && wasMaskZooming) {
            player.playSound(ModSounds.MASK_LENS_CLOSE.get(), 0.35F, 1.75F);
            player.playSound(SoundEvents.SPYGLASS_STOP_USING, 0.85F, 1.0F);
        }
        wasMaskZooming = maskZoomingNow;

        // 1. Перенос (удержание R — прицел + звук зарядки, отпускание — плавный рывок)
        boolean blinkKeyDown = ModKeyBindings.BLINK_KEY.isDown();
        if (mc.screen == null) {
            if (blinkKeyDown && !wasBlinkKeyDown) {
                if (!ClientAbilityState.hasOutsiderMark) {
                    player.displayClientMessage(Component.literal("§7У вас нет Метки Чужого. Введите /GR74_ghost"), true);
                } else if (ClientAbilityState.blinkCooldownTicks > 0) {
                    double sec = ClientAbilityState.blinkCooldownTicks / 20.0;
                    player.displayClientMessage(Component.literal(String.format("§7Перенос перезаряжается: %.1f сек.", sec)), true);
                } else {
                    ClientAbilityState.isAimingBlink = true;
                    player.playSound(ModSounds.BLINK_CHARGE.get(), 0.45F, 1.45F);
                }
            } else if (!blinkKeyDown && wasBlinkKeyDown && ClientAbilityState.isAimingBlink) {
                ClientAbilityState.isAimingBlink = false;
                if (ClientAbilityState.hasOutsiderMark && ClientAbilityState.blinkCooldownTicks <= 0) {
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
                    && !player.getAbilities().mayfly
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

    // Колёсико мыши переключает 3 ступени зума линзы маски Корво
    @SubscribeEvent
    public static void onMouseScroll(InputEvent.MouseScrollingEvent event) {
        if (!OutsiderMarkRenderer.isUsingMaskZoom()) return;

        double delta = event.getScrollDelta();
        if (delta == 0.0) return;

        event.setCanceled(true);
        int oldStep = ClientAbilityState.maskZoomStep;
        int newStep = Mth.clamp(oldStep + (delta > 0 ? 1 : -1), 0, ClientAbilityState.MASK_ZOOM_FOVS.length - 1);
        if (newStep != oldStep) {
            ClientAbilityState.maskZoomStep = newStep;
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null) {
                mc.player.playSound(ModSounds.MASK_LENS_CLICK.get(), 0.45F, 1.35F + newStep * 0.2F);
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        ClientAbilityState.reset();
        wasBlinkKeyDown = false;
        wasJumpKeyDown = false;
        wasMaskZooming = false;
    }
}
