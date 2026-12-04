package com.corvo.abilities.client.mask;

import com.corvo.abilities.CorvoAbilitiesMod;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;

import java.util.Random;

public class CorvoMaskTexture {
    public static final ResourceLocation TEXTURE_LOCATION =
            new ResourceLocation(CorvoAbilitiesMod.MOD_ID, "corvo_mask_dynamic");

    private static boolean registered = false;

    public static ResourceLocation getLocation() {
        ensureRegistered();
        return TEXTURE_LOCATION;
    }

    public static void ensureRegistered() {
        if (registered) return;
        registered = true;

        NativeImage img = new NativeImage(128, 128, true);
        Random rng = new Random(73074L);

        // Зона 1 (0..63, 0..47): Кованая шлифованная сталь
        for (int y = 0; y < 48; y++) {
            for (int x = 0; x < 64; x++) {
                int streak = (int) (Math.sin(x * 0.35 + y * 0.08) * 9);
                int grain = rng.nextInt(15) - 7;
                int scratch = (rng.nextInt(90) == 0) ? 28 : 0;
                int base = clamp(128 + streak + grain + scratch, 72, 185);
                img.setPixelRGBA(x, y, abgr(base, clamp(base + 3, 0, 255), clamp(base + 8, 0, 255), 255));
            }
        }

        // Зона 2 (64..127, 0..47): Тёмная кожа и капюшон
        for (int y = 0; y < 48; y++) {
            for (int x = 64; x < 128; x++) {
                int weave = ((x + y) % 3 == 0) ? -5 : 4;
                int noise = rng.nextInt(11) - 5;
                int r = clamp(34 + weave + noise, 18, 56);
                int g = clamp(31 + weave + noise, 16, 52);
                int b = clamp(35 + weave + noise, 20, 58);
                img.setPixelRGBA(x, y, abgr(r, g, b, 255));
            }
        }

        // Зона 3 (0..63, 48..95): Состаренная латунь (окуляр, заклёпки)
        for (int y = 48; y < 96; y++) {
            for (int x = 0; x < 64; x++) {
                int sheen = (int) (Math.sin((x + y) * 0.25) * 16);
                int noise = rng.nextInt(13) - 6;
                int r = clamp(182 + sheen + noise, 110, 232);
                int g = clamp(142 + sheen + noise, 82, 192);
                int b = clamp(66 + sheen / 2 + noise, 36, 115);
                img.setPixelRGBA(x, y, abgr(r, g, b, 255));
            }
        }

        // Зона 4 (64..95, 48..95): Воронёное железо (глазницы, рот)
        for (int y = 48; y < 96; y++) {
            for (int x = 64; x < 96; x++) {
                int rib = (x % 2 == 0) ? 10 : -8;
                int noise = rng.nextInt(7) - 3;
                int v = clamp(24 + rib + noise, 10, 48);
                img.setPixelRGBA(x, y, abgr(v, v, clamp(v + 4, 0, 255), 255));
            }
        }

        // Зона 5 (96..127, 48..95): Оптическое стекло линзы с бликом
        for (int y = 48; y < 96; y++) {
            for (int x = 96; x < 128; x++) {
                int lx = (x - 96) % 8;
                int ly = (y - 48) % 8;
                boolean glint = (lx + ly == 4) || (lx == 2 && ly == 2);
                if (glint) {
                    img.setPixelRGBA(x, y, abgr(215, 245, 255, 255));
                } else {
                    int depth = ((lx - 4) * (lx - 4) + (ly - 4) * (ly - 4)) * 2;
                    int r = clamp(22 + depth, 14, 70);
                    int g = clamp(105 + depth, 65, 165);
                    int b = clamp(145 + depth, 95, 215);
                    img.setPixelRGBA(x, y, abgr(r, g, b, 255));
                }
            }
        }

        // Зона 6 (0..127, 96..127): Полированное серебро (швы, решётка)
        for (int y = 96; y < 128; y++) {
            for (int x = 0; x < 128; x++) {
                int stripe = (x % 3 == 0) ? 14 : -6;
                int noise = rng.nextInt(9) - 4;
                int v = clamp(192 + stripe + noise, 150, 238);
                img.setPixelRGBA(x, y, abgr(v, v, clamp(v + 6, 0, 255), 255));
            }
        }

        DynamicTexture texture = new DynamicTexture(img);
        Minecraft.getInstance().getTextureManager().register(TEXTURE_LOCATION, texture);
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private static int abgr(int r, int g, int b, int a) {
        return ((a & 0xFF) << 24) | ((b & 0xFF) << 16) | ((g & 0xFF) << 8) | (r & 0xFF);
    }
}
