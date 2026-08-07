package com.example.layoutmanager.gui;

import com.example.layoutmanager.util.KeyBindProfiles;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public class ImportBindScreen extends Screen {
    private final Screen parent;
    private TextFieldWidget codeField;
    private String status = "";

    public ImportBindScreen(Screen parent) {
        super(Text.literal("Импорт биндов по коду"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        codeField = new TextFieldWidget(this.textRenderer, 10, 40, this.width - 20, 20, Text.literal("Вставьте код биндов"));
        codeField.setMaxLength(32767);
        this.addSelectableChild(codeField);
        this.setInitialFocus(codeField);

        this.addDrawableChild(ButtonWidget.builder(Text.literal("📥 Импортировать бинды"), btn -> {
            String code = codeField.getText().trim();
            if (code.isEmpty()) {
                status = "Введите код!";
                return;
            }
            if (KeyBindProfiles.applyEncodedProfile(code)) {
                status = "Бинды успешно применены!";
            } else {
                status = "Ошибка: неверный код.";
            }
        }).dimensions(10, 70, 150, 20).build());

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
