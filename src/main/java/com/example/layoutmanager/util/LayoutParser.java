package com.example.layoutmanager.util;

import com.example.layoutmanager.LayoutManagerMod;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class LayoutParser {

    // Базовые корневые пути для поиска (без подпапок controlmap)
    private static final String[] LAUNCHER_ROOTS = {
        "/storage/emulated/0/Android/data/io.github.fold.launcher/files",
        "/sdcard/Android/data/io.github.fold.launcher/files",
        "/storage/emulated/0/Android/data/net.kdt.pojavlaunch/files",
        "/sdcard/Android/data/net.kdt.pojavlaunch/files",
        "/storage/emulated/0/Android/data/com.movtery.zalithlauncher/files",
        "/sdcard/Android/data/com.movtery.zalithlauncher/files"
    };

    // Дополнительно можно попытаться прочитать переменную окружения POJAV_LAUNCHER_DIR
    private static String getEnvLauncherDir() {
        String dir = System.getenv("POJAV_LAUNCHER_DIR");
        if (dir != null) return dir;
        // Иногда Zalith/Pojav устанавливают другие переменные
        dir = System.getenv("ZALITH_LAUNCHER_DIR");
        return dir;
    }

    /**
     * Рекурсивно ищет папку с именем "controlmap" внутри указанной директории (максимум 3 уровня).
     */
    private static File findControlMapDir(File baseDir, int maxDepth) {
        if (baseDir == null || !baseDir.isDirectory()) return null;
        if (baseDir.getName().equals("controlmap") && baseDir.isDirectory()) {
            return baseDir;
        }
        if (maxDepth <= 0) return null;
        File[] children = baseDir.listFiles(File::isDirectory);
        if (children == null) return null;
        for (File child : children) {
            File found = findControlMapDir(child, maxDepth - 1);
            if (found != null) return found;
        }
        return null;
    }

    public static Map<String, File> findAllLauncherFolders() {
        Map<String, File> found = new LinkedHashMap<>();
        
        LayoutManagerMod.LOGGER.info("[LayoutParser] Начинаем поиск папок раскладок...");

        // Проверяем все известные корневые пути
        for (String rootPath : LAUNCHER_ROOTS) {
            File root = new File(rootPath);
            if (!root.exists()) {
                LayoutManagerMod.LOGGER.info("[LayoutParser] Путь не существует: {}", rootPath);
                continue;
            }
            // Ищем controlmap в глубине до 3 уровней
            File controlMap = findControlMapDir(root, 3);
            if (controlMap != null) {
                // Определяем "имя лаунчера" по корневой папке
                String launcherName = rootPath.contains("fold.launcher") ? "FCL" :
                        rootPath.contains("pojavlaunch") ? "Pojav" :
                        rootPath.contains("zalithlauncher") ? "Zalith" : "Unknown";
                if (!found.containsKey(launcherName)) {
                    found.put(launcherName, controlMap);
                    LayoutManagerMod.LOGGER.info("[LayoutParser] Найдена папка controlmap для {}: {}", launcherName, controlMap.getAbsolutePath());
                }
            } else {
                LayoutManagerMod.LOGGER.info("[LayoutParser] В {} папка controlmap не найдена", rootPath);
            }
        }

        // Проверяем переменные окружения
        String envDir = getEnvLauncherDir();
        if (envDir != null) {
            File envBase = new File(envDir);
            File controlMap = new File(envBase, "controlmap");
            if (controlMap.exists() && controlMap.isDirectory()) {
                if (!found.containsKey("Pojav (env)")) {
                    found.put("Pojav (env)", controlMap);
                    LayoutManagerMod.LOGGER.info("[LayoutParser] Найдена папка controlmap через переменную окружения: {}", controlMap.getAbsolutePath());
                }
            }
        }

        if (found.isEmpty()) {
            LayoutManagerMod.LOGGER.warn("[LayoutParser] Не найдено ни одной папки controlmap.");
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
