package ru.fanto4ka228.armorcolor;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class ModConfig {
    /** Какой цвет брать, если на предмете сразу и Починка, и Шипы. */
    public enum Priority { THORNS, MENDING, MIX }

    public boolean mendingEnabled = true;
    public int mendingColor = 0x55FF55;
    public boolean thornsEnabled = true;
    public int thornsColor = 0xFF5555;
    public boolean onlySelf = true;
    public Priority priority = Priority.THORNS;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static ModConfig instance = new ModConfig();

    public static ModConfig get() {
        return instance;
    }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("armorcolor.json");
    }

    public static void load() {
        if (!Files.exists(file())) return;
        try {
            ModConfig loaded = GSON.fromJson(Files.readString(file(), StandardCharsets.UTF_8), ModConfig.class);
            if (loaded != null) {
                if (loaded.priority == null) loaded.priority = Priority.THORNS;
                instance = loaded;
            }
        } catch (IOException | RuntimeException e) {
            System.err.println("[ArmorColor] Не удалось прочитать настройки: " + e);
        }
    }

    public static void save() {
        try {
            Files.writeString(file(), GSON.toJson(instance), StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.err.println("[ArmorColor] Не удалось сохранить настройки: " + e);
        }
    }
}
