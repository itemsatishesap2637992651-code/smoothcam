package com.paralel.smoothcam;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class ModConfig {
    private static final File CONFIG_FILE = new File(FabricLoader.getInstance().getConfigDir().toFile(), "smoothcam.json");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static boolean antiJitterEnabled = true;
    public static double smoothingStrength = 0.45;
    public static double customSensitivity = 1.0;

    public static void load() {
        if (!CONFIG_FILE.exists()) {
            save();
            return;
        }
        try (FileReader reader = new FileReader(CONFIG_FILE)) {
            ConfigData data = GSON.fromJson(reader, ConfigData.class);
            if (data != null) {
                antiJitterEnabled = data.antiJitterEnabled;
                smoothingStrength = Math.max(0.05, Math.min(0.90, data.smoothingStrength));
                customSensitivity = Math.max(0.1, Math.min(3.0, data.customSensitivity));
            }
        } catch (Exception e) {
            save();
        }
    }

    public static void save() {
        ConfigData data = new ConfigData();
        data.antiJitterEnabled = antiJitterEnabled;
        data.smoothingStrength = smoothingStrength;
        data.customSensitivity = customSensitivity;
        try (FileWriter writer = new FileWriter(CONFIG_FILE)) {
            GSON.toJson(data, writer);
        } catch (IOException ignored) {
        }
    }

    private static class ConfigData {
        boolean antiJitterEnabled = true;
        double smoothingStrength = 0.45;
        double customSensitivity = 1.0;
    }
}
