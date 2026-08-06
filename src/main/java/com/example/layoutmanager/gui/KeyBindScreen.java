package com.example.layoutmanager.gui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.text.Text;

import java.util.*;

public class KeyBindScreen extends Screen {
    private final Screen parent;
    private List<KeyBinding> allBinds;
    private int scrollY = 0;
    private static final int ITEM_HEIGHT = 20;

    public KeyBindScreen(Screen parent) {
        super(Text.literal("Назначения клавиш"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        allBinds = new ArrayList<>(List.of(MinecraftClient.getInstance().options.allKeys));
        allBinds.sort(Comparator.comparing(KeyBinding::getCategory).thenComparing(KeyBinding::getTranslationKey));
        rebuildButtons();
    }

    private void rebuildButtons() {
        this.clearChildren();
        int y = 20;
        int startIndex = scrollY / ITEM_HEIGHT;
        int maxVisible = (this.height - 40) / ITEM_HEIGHT;

        this.addDrawableChild(ButtonWidget.builder(Text.literal("← Назад"), btn -> {
            this.client.setScreen(parent);
        }).dimensions(10, 5, 50, 15).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("⌨️ Клавиатура"), btn -> {
            this.client.setScreen(new VirtualKeyboardScreen(this));
        }).dimensions(this.width - 120, 5, 110, 15).build());

        for (int i = startIndex; i < Math.min(allBinds.size(), startIndex + maxVisible); i++) {
            KeyBinding bind = allBinds.get(i);
            String keyName = bind.getBoundKeyLocalizedText().getString();
            String text = keyName + " - " + Text.translatable(bind.getTranslationKey()).getString();
            this.addDrawableChild(ButtonWidget.builder(Text.literal(text), btn -> {
                this.client.setScreen(new VirtualKeyboardScreen(this, bind));
            }).dimensions(20, y, this.width - 40, ITEM_HEIGHT).build());
            y += ITEM_HEIGHT + 2;
        }

        if (scrollY > 0) {
            this.addDrawableChild(ButtonWidget.builder(Text.literal("▲"), btn -> {
                scrollY = Math.max(0, scrollY - ITEM_HEIGHT);
                rebuildButtons();
            }).dimensions(this.width - 20, 20, 15, 15).build());
        }
        if (startIndex + maxVisible < allBinds.size()) {
            this.addDrawableChild(ButtonWidget.builder(Text.literal("▼"), btn -> {
                scrollY += ITEM_HEIGHT;
                rebuildButtons();
            }).dimensions(this.width - 20, 40, 15, 15).build());
        }
    }
}
