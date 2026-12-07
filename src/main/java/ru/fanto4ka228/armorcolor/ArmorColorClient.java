package ru.fanto4ka228.armorcolor;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.ResourceType;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class ArmorColorClient implements ClientModInitializer {
    public static final String MOD_ID = "armorcolor";

    @Override
    public void onInitializeClient() {
        ModConfig.load();

        // Появляется в Настройки -> Управление, там же клавишу можно сменить
        KeyBinding openKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.armorcolor.open", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_K, "category.armorcolor"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new ArmorColorScreen());
                }
            }
        });

        // После смены ресурспака (в том числе серверного) текстуры пересоздаются
        ResourceManagerHelper.get(ResourceType.CLIENT_RESOURCES).registerReloadListener(
                new SimpleSynchronousResourceReloadListener() {
                    @Override
                    public Identifier getFabricId() {
                        return Identifier.of(MOD_ID, "textures");
                    }

                    @Override
                    public void reload(ResourceManager manager) {
                        TintTextures.clear();
                    }
                });
    }
}
