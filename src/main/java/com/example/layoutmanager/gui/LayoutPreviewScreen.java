package com.example.layoutmanager.gui;

import com.example.layoutmanager.util.LayoutParser;
import com.example.layoutmanager.util.LayoutTagsManager;
import com.example.layoutmanager.util.ShareCodec;
import com.google.gson.JsonObject;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

public class LayoutPreviewScreen extends Screen {
    private final Screen parent;
    private final LayoutParser.LayoutInfo layoutInfo;
    private final List<ControlButton> controlButtons = new ArrayList<>();
    private TextFieldWidget tagField;
    private String shareCode = null;

    private static final float REFERENCE_WIDTH = 1920f;
    private static final float REFERENCE_HEIGHT = 1080f;

    private static class ControlButton {
        float x, y, w, h;
        String name;
        ControlButton(float x, float y, float w, float h, String name) {
            this.x = x; this.y = y; this.w = w; this.h = h; this.name = name;
        }
    }

    public LayoutPreviewScreen(Screen parent, LayoutParser.LayoutInfo info) {
        super(Text.literal(info.name));
        this.parent = parent;
        this.layoutInfo = info;
    }

    @Override
    protected void init() {
        controlButtons.clear();
        if (layoutInfo.buttons != null) {
            for (int i = 0; i < layoutInfo.buttons.size(); i++) {
                JsonObject btnJson = layoutInfo.buttons.get(i).getAsJsonObject();
                float x = btnJson.get("x").getAsFloat();
                float y = btnJson.get("y").getAsFloat();
                float w = btnJson.has("w") ? btnJson.get("w").getAsFloat() : 100;
                float h = btnJson.has("h") ? btnJson.get("h").getAsFloat() : 100;
                String name = btnJson.has("name") ? btnJson.get("name").getAsString() : "btn" + i;
                controlButtons.add(new ControlButton(x, y, w, h, name));
            }
        }

        // Поле тега
        String currentTag = LayoutTagsManager.getTag(layoutInfo.file);
        tagField = new TextFieldWidget(this.textRenderer, 10, this.height - 60, 200, 20, Text.literal("Тег"));
        tagField.setMaxLength(20);
        if (currentTag != null) tagField.setText(currentTag);
        this.addSelectableChild(tagField);
        this.setInitialFocus(tagField);

        // Кнопка "Применить"
        this.addDrawableChild(ButtonWidget.builder(Text.literal("✅ Применить"), btn -> {
            if (LayoutParser.applyLayout(layoutInfo.file)) {
                this.client.setScreen(parent);
            }
        }).dimensions(this.width - 110, this.height - 30, 100, 20).build());

        // Кнопка "Сохранить тег"
        this.addDrawableChild(ButtonWidget.builder(Text.literal("💾 Сохранить тег"), btn -> {
            String tag = tagField.getText().trim();
            LayoutTagsManager.setTag(layoutInfo.file, tag);
        }).dimensions(this.width - 110, this.height - 60, 100, 20).build());

        // Кнопка "Поделиться" + "Копировать код"
        this.addDrawableChild(ButtonWidget.builder(Text.literal("📤 Поделиться"), btn -> {
            try {
                shareCode = ShareCodec.encode(layoutInfo.file);
                // Копирование в буфер
                MinecraftClient.getInstance().keyboard.setClipboard(shareCode);
            } catch (Exception e) {
                shareCode = "Ошибка кодирования";
            }
        }).dimensions(10, this.height - 30, 100, 20).build());

        // Отдельная кнопка "Копировать код", если надо повторно скопировать
        this.addDrawableChild(ButtonWidget.builder(Text.literal("📋 Копировать"), btn -> {
            if (shareCode != null) {
                MinecraftClient.getInstance().keyboard.setClipboard(shareCode);
            }
        }).dimensions(115, this.height - 30, 80, 20).build());

        // Назад
        this.addDrawableChild(ButtonWidget.builder(Text.literal("← Назад"), btn -> {
            this.client.setScreen(parent);
        }).dimensions(10, 10, 50, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);
        super.render(context, mouseX, mouseY, delta);

        float scaleX = this.width / REFERENCE_WIDTH;
        float scaleY = this.height / REFERENCE_HEIGHT;

        for (ControlButton cb : controlButtons) {
            int x = (int) (cb.x * scaleX);
            int y = (int) (cb.y * scaleY);
            int w = (int) (cb.w * scaleX);
            int h = (int) (cb.h * scaleY);
            context.fill(x, y, x + w, y + h, 0x80FFFFFF);
            context.drawBorder(x, y, w, h, 0xFFFFFFFF);
            String label = cb.name.length() > 4 ? cb.name.substring(0, 4) : cb.name;
            int textWidth = this.textRenderer.getWidth(label);
            context.drawText(this.textRenderer, label,
                x + w / 2 - textWidth / 2,
                y + h / 2 - this.textRenderer.fontHeight / 2,
                0xFFFFFFFF, true);
        }

        if (shareCode != null) {
            String displayCode = shareCode.length() > 50 ? shareCode.substring(0, 47) + "..." : shareCode;
            context.drawTextWithShadow(this.textRenderer, "Код: " + displayCode, 10, this.height - 45, 0xFFFF55);
            context.drawTextWithShadow(this.textRenderer, "Код скопирован в буфер!", 10, this.height - 35, 0xFF55FF);
        }
    }
                    }
