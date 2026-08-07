package com.example.layoutmanager.gui;

import com.example.layoutmanager.util.LayoutParser;
import com.example.layoutmanager.util.ShareCodec;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;

public class ImportLayoutScreen extends Screen {
    private final Screen parent;
    private TextFieldWidget codeField;
    private String status = "";

    public ImportLayoutScreen(Screen parent) {
        super(Text.literal("Импорт раскладки по коду"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        codeField = new TextFieldWidget(this.textRenderer, 10, 40, this.width - 20, 20, Text.literal("Вставьте код"));
        codeField.setMaxLength(32767); // практически без ограничения
        this.addSelectableChild(codeField);
        this.setInitialFocus(codeField);

        this.addDrawableChild(ButtonWidget.builder(Text.literal("📥 Импортировать и применить"), btn -> {
            String code = codeField.getText().trim();
            if (code.isEmpty()) {
                status = "Введите код!";
                return;
            }
            try {
                String json = ShareCodec.decode(code);
                // Найти папку лаунчера для сохранения
                var folders = LayoutParser.findAllLauncherFolders();
                if (folders.isEmpty()) {
                    status = "Не найдена папка лаунчера!";
                    return;
                }
                File controlDir = folders.values().iterator().next();
                // Сохраняем под временным именем, потом пользователь сможет переименовать
                String filename = "imported_" + System.currentTimeMillis() + ".json";
                File dest = new File(controlDir, filename);
                try (FileOutputStream fos = new FileOutputStream(dest)) {
                    fos.write(json.getBytes(StandardCharsets.UTF_8));
                }
                // Применить
                if (LayoutParser.applyLayout(dest)) {
                    status = "Раскладка импортирована и применена!";
                } else {
                    status = "Ошибка применения.";
                }
            } catch (Exception e) {
                status = "Неверный код или ошибка: " + e.getMessage();
            }
        }).dimensions(10, 70, 200, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("← Назад"), btn -> {
            this.client.setScreen(parent);
        }).dimensions(10, 10, 50, 15).build());
    }

    @Override
    public void render(net.minecraft.client.gui.DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawTextWithShadow(this.textRenderer, status, 10, 100, 0xFFFF55);
    }
}
