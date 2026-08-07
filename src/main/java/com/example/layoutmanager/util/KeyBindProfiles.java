package com.example.layoutmanager.util;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;

import java.io.*;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class KeyBindProfiles {
    private static final File PROFILES_DIR = new File(
        MinecraftClient.getInstance().runDirectory, "config/layoutmanager/keybind_profiles");
    private static final Gson GSON = new Gson();

    public static void saveProfile(String profileName) {
        PROFILES_DIR.mkdirs();
        Map<String, Integer> bindings = new HashMap<>();
        for (KeyBinding bind : MinecraftClient.getInstance().options.allKeys) {
            InputUtil.Key key = InputUtil.fromTranslationKey(bind.getBoundKeyTranslationKey());
            if (key.getCategory() == InputUtil.Type.KEYSYM) {
                bindings.put(bind.getTranslationKey(), key.getCode());
            }
        }
        File file = new File(PROFILES_DIR, profileName + ".json");
        try (Writer writer = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8)) {
            GSON.toJson(bindings, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void saveCurrentProfile() {
        saveProfile("current_backup");
    }

    public static boolean loadProfile(String profileName) {
        File file = new File(PROFILES_DIR, profileName + ".json");
        if (!file.exists()) return false;
        try (Reader reader = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8)) {
            Type type = new TypeToken<Map<String, Integer>>(){}.getType();
            Map<String, Integer> bindings = GSON.fromJson(reader, type);
            for (var entry : bindings.entrySet()) {
                for (KeyBinding bind : MinecraftClient.getInstance().options.allKeys) {
                    if (bind.getTranslationKey().equals(entry.getKey())) {
                        bind.setBoundKey(InputUtil.Type.KEYSYM.createFromCode(entry.getValue()));
                        break;
                    }
                }
            }
            MinecraftClient.getInstance().options.write();
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static List<String> listProfiles() {
        if (!PROFILES_DIR.exists()) return List.of();
        String[] files = PROFILES_DIR.list((dir, name) -> name.endsWith(".json"));
        if (files == null) return List.of();
        List<String> names = new ArrayList<>();
        for (String f : files) {
            names.add(f.substring(0, f.length() - 5));
        }
        return names;
    }

    // ---------- Новые методы для обмена кодами ----------

    public static String encodeCurrentProfile() {
        Map<String, Integer> bindings = new HashMap<>();
        for (KeyBinding bind : MinecraftClient.getInstance().options.allKeys) {
            InputUtil.Key key = InputUtil.fromTranslationKey(bind.getBoundKeyTranslationKey());
            if (key.getCategory() == InputUtil.Type.KEYSYM) {
                bindings.put(bind.getTranslationKey(), key.getCode());
            }
        }
        String json = GSON.toJson(bindings);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(json.getBytes(StandardCharsets.UTF_8));
    }

    public static boolean applyEncodedProfile(String code) {
        try {
            byte[] bytes = Base64.getUrlDecoder().decode(code);
            String json = new String(bytes, StandardCharsets.UTF_8);
            Type type = new TypeToken<Map<String, Integer>>(){}.getType();
            Map<String, Integer> bindings = GSON.fromJson(json, type);
            for (var entry : bindings.entrySet()) {
                for (KeyBinding bind : MinecraftClient.getInstance().options.allKeys) {
                    if (bind.getTranslationKey().equals(entry.getKey())) {
                        bind.setBoundKey(InputUtil.Type.KEYSYM.createFromCode(entry.getValue()));
                        break;
                    }
                }
            }
            MinecraftClient.getInstance().options.write();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
                }
