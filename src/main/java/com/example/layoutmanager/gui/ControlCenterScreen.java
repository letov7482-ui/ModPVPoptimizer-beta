package com.example.layoutmanager.gui;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class ControlCenterScreen extends Screen {
    private final Screen parent;

    public ControlCenterScreen(Screen parent) {
        super(Text.literal("Центр управления"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        this.addDrawableChild(ButtonWidget.builder(Text.literal("🎮 Раскладки лаунчера"), btn -> {
            this.client.setScreen(new LayoutScreen(this));
        }).dimensions(this.width / 2 - 100, this.height / 2 - 30, 200, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("⌨️ Назначения клавиш"), btn -> {
            this.client.setScreen(new KeyBindScreen(this));
        }).dimensions(this.width / 2 - 100, this.height / 2, 200, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("← Назад"), btn -> {
            this.client.setScreen(parent);
        }).dimensions(10, 10, 50, 20).build());
    }
}
