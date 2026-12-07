package ru.fanto4ka228.armorcolor;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.entry.RegistryEntry;

public final class Highlight {
    private Highlight() {}

    /** Возвращает цвет ARGB или 0, если подсвечивать не нужно. */
    public static int colorFor(ItemStack stack) {
        if (!stack.isOf(Items.NETHERITE_HELMET) && !stack.isOf(Items.NETHERITE_CHESTPLATE)
                && !stack.isOf(Items.NETHERITE_LEGGINGS) && !stack.isOf(Items.NETHERITE_BOOTS)) {
            return 0;
        }

        ModConfig config = ModConfig.get();
        boolean mending = false;
        boolean thorns = false;
        for (RegistryEntry<Enchantment> entry : stack.getEnchantments().getEnchantments()) {
            if (entry.matchesKey(Enchantments.MENDING)) mending = true;
            if (entry.matchesKey(Enchantments.THORNS)) thorns = true;
        }
        mending &= config.mendingEnabled;
        thorns &= config.thornsEnabled;

        int rgb;
        if (mending && thorns) {
            rgb = switch (config.priority) {
                case THORNS -> config.thornsColor;
                case MENDING -> config.mendingColor;
                case MIX -> mix(config.mendingColor, config.thornsColor);
            };
        } else if (mending) {
            rgb = config.mendingColor;
        } else if (thorns) {
            rgb = config.thornsColor;
        } else {
            return 0;
        }
        return 0xFF000000 | rgb;
    }

    private static int mix(int a, int b) {
        int r = (((a >> 16) & 0xFF) + ((b >> 16) & 0xFF)) / 2;
        int g = (((a >> 8) & 0xFF) + ((b >> 8) & 0xFF)) / 2;
        int bl = ((a & 0xFF) + (b & 0xFF)) / 2;
        return (r << 16) | (g << 8) | bl;
    }
}
