package com.example.layoutmanager.gui;

import com.example.layoutmanager.LayoutManagerMod;
import com.example.layoutmanager.util.LayoutParser;
import com.example.layoutmanager.util.LayoutTagsManager;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.io.File;
import java.util.*;

public class LayoutScreen extends Screen {
    private final Screen parent;
    private Map<String, List<LayoutParser.LayoutInfo>> allLayouts;
    private String currentTag = null;
    private List<String> availableTags = new ArrayList<>();

    public LayoutScreen(Screen parent) {
        super(Text.literal("Раскладки (все лаунчеры)"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        allLayouts = new LinkedHashMap<>();
        availableTags.clear();
        Set<String> tagsSet = new HashSet<>();

        // Отладка: выведем в лог все проверяемые папки
        LayoutManagerMod.LOGGER.info("[LayoutScreen] Начинаем поиск папок раскладок...");
        Map<String, File> folders = LayoutParser.findAllLauncherFolders();
        for (var entry : folders.entrySet()) {
            LayoutManagerMod.LOGGER.info("[LayoutScreen] Найдена папка '{}': {}", entry.getKey(), entry.getValue().getAbsolutePath());
        }
        if (folders.isEmpty()) {
            LayoutManagerMod.LOGGER.warn("[LayoutScreen] Не найдено ни одной папки с раскладками!");
        }

        for (var entry : folders.entrySet()) {
            List<File> files = LayoutParser.listLayouts(entry.getValue());
            List<LayoutParser.LayoutInfo> infos = new ArrayList<>();
            for (File f : files) {
                infos.add(LayoutParser.parseLayoutInfo(f));
            }
            allLayouts.put(entry.getKey(), infos);
            for (LayoutParser.LayoutInfo info : infos) {
                String t = LayoutTagsManager.getTag(info.file);
                if (t != null) tagsSet.add(t);
            }
        }
        availableTags.addAll(tagsSet);
        Collections.sort(availableTags);

        rebuildButtons();
    }

    private void rebuildButtons() {
        this.clearChildren();
        int y = 10;

        // Кнопка "Назад"
        this.addDrawableChild(ButtonWidget.builder(Text.literal("← Назад"), btn -> {
            this.client.setScreen(parent);
        }).dimensions(10, y, 50, 20).build());
        y += 25;

        // Если ничего не найдено – покажем сообщение
        if (allLayouts.isEmpty()) {
            this.addDrawableChild(ButtonWidget.builder(Text.literal("Папки с раскладками не найдены!"), btn -> {})
                .dimensions(10, y, 200, 20).build());
            return;
        }

        // Фильтр "Все"
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Все"), btn -> {
            currentTag = null;
            rebuildButtons();
        }).dimensions(65, y - 25, 40, 20).build());

        int tagX = 110;
        for (String tag : availableTags) {
            ButtonWidget tagBtn = ButtonWidget.builder(Text.literal(tag), btn -> {
                currentTag = currentTag == null || !currentTag.equals(tag) ? tag : null;
                rebuildButtons();
            }).dimensions(tagX, y - 25, tag.length() * 12 + 20, 20).build();
            this.addDrawableChild(tagBtn);
            tagX += tagBtn.getWidth() + 5;
        }

        y += 10;

        for (var entry : allLayouts.entrySet()) {
            List<LayoutParser.LayoutInfo> list = entry.getValue();
            if (currentTag != null) {
                list = LayoutTagsManager.filterByTag(list, currentTag);
            }
            if (list.isEmpty()) continue;

            this.addDrawableChild(ButtonWidget.builder(Text.literal("=== " + entry.getKey() + " ==="), btn -> {})
                .dimensions(10, y, 200, 20).build());
            y += 24;

            for (LayoutParser.LayoutInfo info : list) {
                this.addDrawableChild(ButtonWidget.builder(
                    Text.literal(info.name + (LayoutTagsManager.getTag(info.file) != null ? " [" + LayoutTagsManager.getTag(info.file) + "]" : "")),
                    btn -> {
                        this.client.setScreen(new LayoutPreviewScreen(this, info));
                    }).dimensions(10, y, width - 20, 20).build());
                y += 24;
            }
            y += 4;
        }
    }
}
