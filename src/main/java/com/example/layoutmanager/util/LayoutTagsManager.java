package com.example.layoutmanager.util;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import net.minecraft.client.MinecraftClient;

import java.io.*;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class LayoutTagsManager {
    private static final Gson GSON = new Gson();
    private static final File TAGS_FILE = new File(
        MinecraftClient.getInstance().runDirectory, "config/layoutmanager_tags.json");
    private static Map<String, String> tagsCache = null; // <путь к файлу, тег>

    private static Map<String, String> loadTags() {
        if (tagsCache != null) return tagsCache;
        if (!TAGS_FILE.exists()) {
            tagsCache = new HashMap<>();
            return tagsCache;
        }
        try (Reader reader = new InputStreamReader(new FileInputStream(TAGS_FILE), StandardCharsets.UTF_8)) {
            Type type = new TypeToken<Map<String, String>>(){}.getType();
            tagsCache = GSON.fromJson(reader, type);
        } catch (IOException e) {
            tagsCache = new HashMap<>();
        }
        if (tagsCache == null) tagsCache = new HashMap<>();
        return tagsCache;
    }

    private static void saveTags(Map<String, String> tags) {
        TAGS_FILE.getParentFile().mkdirs();
        try (Writer writer = new OutputStreamWriter(new FileOutputStream(TAGS_FILE), StandardCharsets.UTF_8)) {
            GSON.toJson(tags, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void setTag(File layoutFile, String tag) {
        Map<String, String> tags = loadTags();
        if (tag == null || tag.isEmpty()) {
            tags.remove(layoutFile.getAbsolutePath());
        } else {
            tags.put(layoutFile.getAbsolutePath(), tag);
        }
        saveTags(tags);
    }

    public static String getTag(File layoutFile) {
        return loadTags().getOrDefault(layoutFile.getAbsolutePath(), null);
    }

    public static List<LayoutParser.LayoutInfo> filterByTag(List<LayoutParser.LayoutInfo> infos, String tag) {
        List<LayoutParser.LayoutInfo> filtered = new ArrayList<>();
        for (LayoutParser.LayoutInfo info : infos) {
            String t = getTag(info.file);
            if (tag.equals(t)) {
                filtered.add(info);
            }
        }
        return filtered;
    }
          }
