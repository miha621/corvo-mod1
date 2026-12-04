package com.corvo.abilities.client.armor;

import com.corvo.abilities.CorvoAbilitiesMod;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;

import java.util.Random;

/**
 * 256x256 высокодетализированный текстурный атлас полного комплекта брони Корво Аттано.
 * Разбит на 8 независимых зон по 64x64 пикселя (ткань, кожа, стёганый гамбезон,
 * бордовая подкладка, состаренная латунь/золото, воронёная сталь, сумки и эликсиры Пьеро).
 */
public class CorvoArmorTexture {
    public static final ResourceLocation TEXTURE_LOCATION =
            new ResourceLocation(CorvoAbilitiesMod.MOD_ID, "corvo_armor_dynamic");

    private static boolean registered = false;

    public static ResourceLocation getLocation() {
        ensureRegistered();
        return TEXTURE_LOCATION;
    }

    public static void ensureRegistered() {
        if (registered) return;
        registered = true;

        NativeImage img = new NativeImage(256, 256, true);
        Random rng = new Random(1837073L);

        // Зона 1 (0..63, 0..63): Тёмно-синее/угольное сукно пальто Лорда-защитника с диагональным переплетением
        for (int y = 0; y < 64; y++) {
            for (int x = 0; x < 64; x++) {
                int twill = ((x + y) % 4 == 0) ? 5 : (((x + y) % 4 == 2) ? -4 : 0);
                int fold = (int) (Math.sin(x * 0.22 + y * 0.06) * 5);
                int grain = rng.nextInt(7) - 3;
                int r = clamp(28 + twill + fold + grain, 14, 54);
                int g = clamp(32 + twill + fold + grain, 16, 60);
                int b = clamp(42 + twill + fold + grain, 22, 74);
                img.setPixelRGBA(x, y, abgr(r, g, b, 255));
            }
        }

        // Зона 2 (64..127, 0..63): Потёртая чёрно-графитовая кожа ассасина (наручи, ремни, сапоги, наплечники)
        for (int y = 0; y < 64; y++) {
            for (int x = 64; x < 128; x++) {
                int pebble = ((x * 7 + y * 13) % 11 == 0) ? 7 : -3;
                int scuff = (rng.nextInt(75) == 0) ? 18 : 0;
                int grain = rng.nextInt(9) - 4;
                int r = clamp(34 + pebble + scuff + grain, 16, 68);
                int g = clamp(31 + pebble + scuff + grain, 15, 62);
                int b = clamp(33 + pebble + scuff + grain, 16, 66);
                img.setPixelRGBA(x, y, abgr(r, g, b, 255));
            }
        }

        // Зона 3 (128..191, 0..63): Стёганый ромбами тактический поддоспешник/жилет (в духе Survival Instinct)
        for (int y = 0; y < 64; y++) {
            for (int x = 128; x < 192; x++) {
                int lx = x - 128;
                int ly = y;
                boolean stitch = ((lx + ly) % 8 == 0) || ((lx - ly + 64) % 8 == 0);
                int pad = stitch ? -14 : 6;
                int noise = rng.nextInt(7) - 3;
                int r = clamp(44 + pad + noise, 16, 72);
                int g = clamp(46 + pad + noise, 18, 76);
                int b = clamp(54 + pad + noise, 22, 86);
                img.setPixelRGBA(x, y, abgr(r, g, b, 255));
            }
        }

        // Зона 4 (192..255, 0..63): Имперский тёмно-бордовый бархат (подкладка воротника, полы плаща, кушак)
        for (int y = 0; y < 64; y++) {
            for (int x = 192; x < 256; x++) {
                int wave = (int) (Math.sin(x * 0.25 + y * 0.12) * 8);
                int noise = rng.nextInt(9) - 4;
                int r = clamp(98 + wave + noise, 56, 138);
                int g = clamp(24 + wave / 3 + noise / 2, 12, 42);
                int b = clamp(30 + wave / 3 + noise / 2, 15, 48);
                img.setPixelRGBA(x, y, abgr(r, g, b, 255));
            }
        }

        // Зона 5 (0..63, 64..127): Состаренное золото / латунь с филигранью (канты, пряжки, пуговицы, заклёпки)
        for (int y = 64; y < 128; y++) {
            for (int x = 0; x < 64; x++) {
                int sheen = (int) (Math.sin((x + y) * 0.28) * 18);
                int etch = (x % 6 == 0 && y % 6 == 0) ? -22 : 0;
                int noise = rng.nextInt(11) - 5;
                int r = clamp(194 + sheen + etch + noise, 115, 242);
                int g = clamp(154 + sheen + etch + noise, 88, 206);
                int b = clamp(72 + sheen / 2 + etch / 2 + noise, 38, 124);
                img.setPixelRGBA(x, y, abgr(r, g, b, 255));
            }
        }

        // Зона 6 (64..127, 64..127): Воронёная кованая сталь (наколенники, щитки голеней, мыски сапог, налокотники)
        for (int y = 64; y < 128; y++) {
            for (int x = 64; x < 128; x++) {
                int brush = (int) (Math.sin(x * 0.4 + y * 0.08) * 10);
                int scratch = (rng.nextInt(70) == 0) ? 26 : 0;
                int noise = rng.nextInt(11) - 5;
                int v = clamp(98 + brush + scratch + noise, 54, 165);
                img.setPixelRGBA(x, y, abgr(v, clamp(v + 3, 0, 255), clamp(v + 10, 0, 255), 255));
            }
        }

        // Зона 7 (128..191, 64..127): Тёмно-коричневая промасленная кожа (подсумки, перевязь, кобуры, ремни сапог)
        for (int y = 64; y < 128; y++) {
            for (int x = 128; x < 192; x++) {
                int lx = x - 128;
                int ly = y - 64;
                int seam = (lx % 8 == 0 || ly % 8 == 0) ? -9 : 3;
                int noise = rng.nextInt(11) - 5;
                int r = clamp(78 + seam + noise, 42, 112);
                int g = clamp(50 + seam + noise, 24, 78);
                int b = clamp(32 + seam / 2 + noise, 14, 54);
                img.setPixelRGBA(x, y, abgr(r, g, b, 255));
            }
        }

        // Зона 8 (192..255, 64..127): Светящиеся сине-бирюзовые флаконы духовного бальзама Пьеро
        for (int y = 64; y < 128; y++) {
            for (int x = 192; x < 256; x++) {
                int lx = (x - 192) % 8;
                int ly = (y - 64) % 8;
                boolean highlight = (lx == 2 && ly >= 1 && ly <= 5);
                if (highlight) {
                    img.setPixelRGBA(x, y, abgr(195, 245, 255, 255));
                } else {
                    int glow = (int) (Math.sin(ly * 0.6) * 20);
                    int r = clamp(30 + glow / 2, 15, 70);
                    int g = clamp(160 + glow, 100, 225);
                    int b = clamp(220 + glow, 165, 255);
                    img.setPixelRGBA(x, y, abgr(r, g, b, 255));
                }
            }
        }

        // Нижняя половина (128..255): запасная текстура тёмной рифлёной подошвы и серебряной вышивки
        for (int y = 128; y < 256; y++) {
            for (int x = 0; x < 128; x++) {
                int tread = ((x % 4 < 2) ^ (y % 4 < 2)) ? 8 : -6;
                int v = clamp(24 + tread + rng.nextInt(5) - 2, 10, 42);
                img.setPixelRGBA(x, y, abgr(v, v, v + 2, 255));
            }
            for (int x = 128; x < 256; x++) {
                int glint = (int) (Math.sin(x * 0.3 + y * 0.3) * 14);
                int v = clamp(188 + glint + rng.nextInt(9) - 4, 145, 238);
                img.setPixelRGBA(x, y, abgr(v, v, clamp(v + 8, 0, 255), 255));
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
