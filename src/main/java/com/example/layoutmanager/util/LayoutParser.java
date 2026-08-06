package com.example.layoutmanager.util;

import com.example.layoutmanager.LayoutManagerMod;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class LayoutParser {

    private static final Map<String, String[]> LAUNCHER_PATHS = new LinkedHashMap<>();
    static {
        LAUNCHER_PATHS.put("FCL", new String[]{
            "/storage/emulated/0/Android/data/io.github.fold.launcher/files/controlmap",
            "/sdcard/Android/data/io.github.fold.launcher/files/controlmap"
        });
        LAUNCHER_PATHS.put("Pojav", new String[]{
            "/storage/emulated/0/Android/data/net.kdt.pojavlaunch/files/controlmap",
            "/sdcard/Android/data/net.kdt.pojavlaunch/files/controlmap"
        });
        LAUNCHER_PATHS.put("Zalith", new String[]{
            "/storage/emulated/0/Android/data/com.zalith.launcher/files/controlmap",
            "/sdcard/Android/data/com.zalith.launcher/files/controlmap"
        });
    }

    public static Map<String, File> findAllLauncherFolders() {
        Map<String, File> found = new LinkedHashMap<>();
        for (var entry : LAUNCHER_PATHS.entrySet()) {
            for (String path : entry.getValue()) {
                File dir = new File(path);
                if (dir.exists() && dir.isDirectory()) {
                    found.put(entry.getKey(), dir);
                    LayoutManagerMod.LOGGER.info("Найдены раскладки {}: {}", entry.getKey(), dir);
                    break;
                }
            }
        }
        String envPath = System.getenv("POJAV_LAUNCHER_DIR");
        if (envPath != null) {
            File envDir = new File(envPath, "controlmap");
            if (envDir.exists() && !found.containsValue(envDir)) {
                found.put("Pojav (из окружения)", envDir);
            }
        }
        return found;
    }

    public static List<File> listLayouts(File directory) {
        File[] files = directory.listFiles((dir, name) -> name.endsWith(".json"));
        if (files == null) return List.of();
        return Arrays.asList(files);
    }

    public static LayoutInfo parseLayoutInfo(File file) {
        try (Reader reader = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8)) {
            JsonObject root = new Gson().fromJson(reader, JsonObject.class);
            String name = root.has("name") ? root.get("name").getAsString() : file.getName();
            JsonArray buttons = root.getAsJsonArray("mControls");
            if (buttons == null) buttons = root.getAsJsonArray("buttons");
            return new LayoutInfo(file, name, buttons);
        } catch (Exception e) {
            return new LayoutInfo(file, file.getName(), null);
        }
    }

    public static boolean applyLayout(File layoutFile) {
        File parentDir = layoutFile.getParentFile();
        File activeFile = new File(parentDir, "current.json");
        try {
            copyFile(layoutFile, activeFile);
            LayoutManagerMod.LOGGER.info("Раскладка активирована: {}", layoutFile.getName());
            return true;
        } catch (IOException e) {
            LayoutManagerMod.LOGGER.error("Не удалось применить раскладку", e);
            return false;
        }
    }

    private static void copyFile(File source, File dest) throws IOException {
        try (InputStream in = new FileInputStream(source);
             OutputStream out = new FileOutputStream(dest)) {
            byte[] buffer = new byte[1024];
            int length;
            while ((length = in.read(buffer)) > 0) {
                out.write(buffer, 0, length);
            }
        }
    }

    public static String getActiveLayoutName(File controlDir) {
        File current = new File(controlDir, "current.json");
        if (current.exists()) {
            return "Текущая (current.json)";
        }
        return "нет";
    }

    public static class LayoutInfo {
        public final File file;
        public final String name;
        public final JsonArray buttons;

        public LayoutInfo(File file, String name, JsonArray buttons) {
            this.file = file;
            this.name = name;
            this.buttons = buttons;
        }
    }
}
