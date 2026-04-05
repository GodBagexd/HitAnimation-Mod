package com.hitanimation;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.*;
import java.util.HashMap;
import java.util.Map;

public class HitAnimationConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private final File settingsFile;

    private boolean enabled = true;
    private long displayDuration = 400;
    private float colorR = 1.0f;
    private float colorG = 0.4f;
    private float colorB = 0.7f;
    private float colorA = 0.5f;

    public HitAnimationConfig(File configDir) {
        this.settingsFile = new File(configDir, "hitanimation.json");
        load();
    }

    public void load() {
        if (!settingsFile.exists()) return;
        try (Reader reader = new FileReader(settingsFile)) {
            Map<String, Object> data = GSON.fromJson(reader, Map.class);
            if (data == null) return;
            enabled = getBool(data, "enabled", true);
            displayDuration = getLong(data, "displayDuration", 400);
            colorR = getFloat(data, "colorR", 1.0f);
            colorG = getFloat(data, "colorG", 0.4f);
            colorB = getFloat(data, "colorB", 0.7f);
            colorA = getFloat(data, "colorA", 0.5f);
        } catch (Exception e) {
            HitAnimationMod.LOGGER.error("Failed to load config", e);
        }
    }

    public void save() {
        try {
            settingsFile.getParentFile().mkdirs();
            try (Writer writer = new FileWriter(settingsFile)) {
                Map<String, Object> data = new HashMap<>();
                data.put("enabled", enabled);
                data.put("displayDuration", displayDuration);
                data.put("colorR", colorR);
                data.put("colorG", colorG);
                data.put("colorB", colorB);
                data.put("colorA", colorA);
                GSON.toJson(data, writer);
            }
        } catch (Exception e) {
            HitAnimationMod.LOGGER.error("Failed to save config", e);
        }
    }

    private boolean getBool(Map<String, Object> data, String key, boolean def) {
        Object val = data.get(key);
        return val instanceof Boolean ? (Boolean) val : def;
    }

    private long getLong(Map<String, Object> data, String key, long def) {
        Object val = data.get(key);
        return val instanceof Number ? ((Number) val).longValue() : def;
    }

    private float getFloat(Map<String, Object> data, String key, float def) {
        Object val = data.get(key);
        return val instanceof Number ? ((Number) val).floatValue() : def;
    }

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean v) { enabled = v; save(); }

    public long getDisplayDuration() { return displayDuration; }
    public void setDisplayDuration(long v) { displayDuration = v; save(); }

    public float getColorR() { return colorR; }
    public float getColorG() { return colorG; }
    public float getColorB() { return colorB; }
    public float getColorA() { return colorA; }

    public void setColor(float r, float g, float b, float a) {
        colorR = r; colorG = g; colorB = b; colorA = a;
        save();
    }
}
