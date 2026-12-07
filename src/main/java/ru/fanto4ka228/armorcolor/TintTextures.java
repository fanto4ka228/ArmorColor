package ru.fanto4ka228.armorcolor;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * Незерит очень тёмный, и простое умножение на цвет почти не видно.
 * Поэтому из его текстуры делается осветлённая серая копия, которая потом красится.
 */
public final class TintTextures {
    private static final Map<String, Identifier> CACHE = new HashMap<>();

    private TintTextures() {}

    public static void clear() {
        CACHE.clear();
    }

    /** layer: "humanoid" или "humanoid_leggings". Возвращает null, если текстуру прочитать не удалось. */
    public static Identifier get(String layer) {
        if (!CACHE.containsKey(layer)) {
            CACHE.put(layer, create(layer));
        }
        return CACHE.get(layer);
    }

    private static Identifier create(String layer) {
        MinecraftClient client = MinecraftClient.getInstance();
        Identifier source = Identifier.ofVanilla("textures/entity/equipment/" + layer + "/netherite.png");
        try (InputStream stream = client.getResourceManager().getResourceOrThrow(source).getInputStream()) {
            NativeImage image = NativeImage.read(stream);

            int min = 255;
            int max = 0;
            for (int x = 0; x < image.getWidth(); x++) {
                for (int y = 0; y < image.getHeight(); y++) {
                    int argb = image.getColorArgb(x, y);
                    if ((argb >>> 24) == 0) continue;
                    int light = brightness(argb);
                    min = Math.min(min, light);
                    max = Math.max(max, light);
                }
            }

            int range = Math.max(1, max - min);
            for (int x = 0; x < image.getWidth(); x++) {
                for (int y = 0; y < image.getHeight(); y++) {
                    int argb = image.getColorArgb(x, y);
                    if ((argb >>> 24) == 0) continue;
                    int gray = 110 + (brightness(argb) - min) * 145 / range;
                    image.setColorArgb(x, y, (argb & 0xFF000000) | (gray << 16) | (gray << 8) | gray);
                }
            }

            Identifier id = Identifier.of(ArmorColorClient.MOD_ID, "tint/" + layer);
            client.getTextureManager().registerTexture(id, new NativeImageBackedTexture(image));
            return id;
        } catch (IOException e) {
            System.err.println("[ArmorColor] Нет текстуры " + source + ": " + e);
            return null;
        }
    }

    private static int brightness(int argb) {
        return (((argb >> 16) & 0xFF) * 30 + ((argb >> 8) & 0xFF) * 59 + (argb & 0xFF) * 11) / 100;
    }
}
