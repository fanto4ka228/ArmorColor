package ru.fanto4ka228.armorcolor;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.PressableWidget;
import net.minecraft.text.Text;

public class ArmorColorScreen extends Screen {
    private static final int[] COLORS = {
            0xFF5555, 0xAA0000, 0xFF8800, 0xFFDD33,
            0x55FF55, 0x00AA00, 0x55FFFF, 0x00AAAA,
            0x5599FF, 0x2233CC, 0xAA55FF, 0xFF55FF,
            0xFF99CC, 0xFFFFFF, 0x999999, 0x222222
    };

    private static boolean thornsTab = false;

    public ArmorColorScreen() {
        super(Text.translatable("screen.armorcolor.title"));
    }

    @Override
    protected void init() {
        ModConfig config = ModConfig.get();
        int cx = width / 2;

        ButtonWidget mendingButton = ButtonWidget.builder(Text.translatable("screen.armorcolor.mending"),
                b -> switchTab(false)).dimensions(cx - 102, 26, 100, 20).build();
        ButtonWidget thornsButton = ButtonWidget.builder(Text.translatable("screen.armorcolor.thorns"),
                b -> switchTab(true)).dimensions(cx + 2, 26, 100, 20).build();
        mendingButton.active = thornsTab;
        thornsButton.active = !thornsTab;
        addDrawableChild(mendingButton);
        addDrawableChild(thornsButton);

        boolean enabled = thornsTab ? config.thornsEnabled : config.mendingEnabled;
        addDrawableChild(ButtonWidget.builder(onOff("screen.armorcolor.highlight", enabled), b -> {
            if (thornsTab) config.thornsEnabled = !config.thornsEnabled;
            else config.mendingEnabled = !config.mendingEnabled;
            refresh();
        }).dimensions(cx - 102, 52, 204, 20).build());

        for (int i = 0; i < COLORS.length; i++) {
            addDrawableChild(new Swatch(cx - 86 + (i % 8) * 22, 90 + (i / 8) * 22, COLORS[i]));
        }

        addDrawableChild(ButtonWidget.builder(onOff("screen.armorcolor.only_self", config.onlySelf), b -> {
            config.onlySelf = !config.onlySelf;
            refresh();
        }).dimensions(cx - 102, 140, 204, 20).build());

        Text priority = Text.translatable("screen.armorcolor.priority",
                Text.translatable("screen.armorcolor.priority." + config.priority.name().toLowerCase(java.util.Locale.ROOT)));
        addDrawableChild(ButtonWidget.builder(priority, b -> {
            ModConfig.Priority[] values = ModConfig.Priority.values();
            config.priority = values[(config.priority.ordinal() + 1) % values.length];
            refresh();
        }).dimensions(cx - 102, 164, 204, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.translatable("gui.done"), b -> close())
                .dimensions(cx - 102, 194, 204, 20).build());
    }

    private static Text onOff(String key, boolean value) {
        return Text.translatable(key, Text.translatable(value ? "options.on" : "options.off"));
    }

    private void switchTab(boolean thorns) {
        thornsTab = thorns;
        clearAndInit();
    }

    private void refresh() {
        ModConfig.save();
        clearAndInit();
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 10, 0xFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer,
                Text.translatable("screen.armorcolor.choose"), width / 2, 77, 0xAAAAAA);

        // Предпросмотр своего персонажа, если хватает места
        if (client != null && client.player != null && width / 2 - 110 >= 80) {
            int right = width / 2 - 112;
            InventoryScreen.drawEntity(context, right - 80, 40, right, 190, 55, 0.0625f,
                    mouseX, mouseY, client.player);
        }
    }

    @Override
    public void close() {
        ModConfig.save();
        super.close();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    private class Swatch extends PressableWidget {
        private final int color;

        Swatch(int x, int y, int color) {
            super(x, y, 18, 18, Text.literal(String.format("#%06X", color)));
            this.color = color;
        }

        @Override
        public void onPress() {
            ModConfig config = ModConfig.get();
            if (thornsTab) config.thornsColor = color;
            else config.mendingColor = color;
            ModConfig.save();
        }

        @Override
        protected void renderWidget(DrawContext context, int mouseX, int mouseY, float delta) {
            ModConfig config = ModConfig.get();
            boolean selected = color == (thornsTab ? config.thornsColor : config.mendingColor);
            int border = selected ? 0xFFFFFFFF : isHovered() ? 0xFFAAAAAA : 0xFF000000;
            context.fill(getX(), getY(), getX() + width, getY() + height, border);
            context.fill(getX() + 2, getY() + 2, getX() + width - 2, getY() + height - 2, 0xFF000000 | color);
        }

        @Override
        protected void appendClickableNarrations(NarrationMessageBuilder builder) {
            appendDefaultNarrations(builder);
        }
    }
}
