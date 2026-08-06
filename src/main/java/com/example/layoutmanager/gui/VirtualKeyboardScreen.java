package com.example.layoutmanager.gui;

import com.example.layoutmanager.util.KeyBindProfiles;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.*;

public class VirtualKeyboardScreen extends Screen {
    private final Screen parent;
    private final KeyBinding selectedBind;
    private static final int KEY_SIZE = 32;
    private static final int MARGIN = 4;
    private final Map<Integer, int[]> keyLayout = new LinkedHashMap<>();

    private static final int[][] KEY_ROWS = {
        {GLFW.GLFW_KEY_GRAVE_ACCENT, GLFW.GLFW_KEY_1, GLFW.GLFW_KEY_2, GLFW.GLFW_KEY_3, GLFW.GLFW_KEY_4, GLFW.GLFW_KEY_5, GLFW.GLFW_KEY_6, GLFW.GLFW_KEY_7, GLFW.GLFW_KEY_8, GLFW.GLFW_KEY_9, GLFW.GLFW_KEY_0, GLFW.GLFW_KEY_MINUS, GLFW.GLFW_KEY_EQUAL, GLFW.GLFW_KEY_BACKSPACE},
        {GLFW.GLFW_KEY_TAB, GLFW.GLFW_KEY_Q, GLFW.GLFW_KEY_W, GLFW.GLFW_KEY_E, GLFW.GLFW_KEY_R, GLFW.GLFW_KEY_T, GLFW.GLFW_KEY_Y, GLFW.GLFW_KEY_U, GLFW.GLFW_KEY_I, GLFW.GLFW_KEY_O, GLFW.GLFW_KEY_P, GLFW.GLFW_KEY_LEFT_BRACKET, GLFW.GLFW_KEY_RIGHT_BRACKET, GLFW.GLFW_KEY_BACKSLASH},
        {GLFW.GLFW_KEY_CAPS_LOCK, GLFW.GLFW_KEY_A, GLFW.GLFW_KEY_S, GLFW.GLFW_KEY_D, GLFW.GLFW_KEY_F, GLFW.GLFW_KEY_G, GLFW.GLFW_KEY_H, GLFW.GLFW_KEY_J, GLFW.GLFW_KEY_K, GLFW.GLFW_KEY_L, GLFW.GLFW_KEY_SEMICOLON, GLFW.GLFW_KEY_APOSTROPHE, GLFW.GLFW_KEY_ENTER},
        {GLFW.GLFW_KEY_LEFT_SHIFT, GLFW.GLFW_KEY_Z, GLFW.GLFW_KEY_X, GLFW.GLFW_KEY_C, GLFW.GLFW_KEY_V, GLFW.GLFW_KEY_B, GLFW.GLFW_KEY_N, GLFW.GLFW_KEY_M, GLFW.GLFW_KEY_COMMA, GLFW.GLFW_KEY_PERIOD, GLFW.GLFW_KEY_SLASH, GLFW.GLFW_KEY_RIGHT_SHIFT},
        {GLFW.GLFW_KEY_LEFT_CONTROL, GLFW.GLFW_KEY_LEFT_ALT, GLFW.GLFW_KEY_SPACE, GLFW.GLFW_KEY_RIGHT_ALT, GLFW.GLFW_KEY_RIGHT_CONTROL}
    };

    public VirtualKeyboardScreen(Screen parent) {
        super(Text.literal("Клавиатура"));
        this.parent = parent;
        this.selectedBind = null;
    }

    public VirtualKeyboardScreen(Screen parent, KeyBinding bindToSet) {
        super(Text.literal("Назначить клавишу"));
        this.parent = parent;
        this.selectedBind = bindToSet;
    }

    @Override
    protected void init() {
        keyLayout.clear();
        int startX = (this.width - (KEY_SIZE + MARGIN) * 14) / 2;
        int y = 30;
        for (int[] row : KEY_ROWS) {
            int x = startX;
            for (int code : row) {
                int w = KEY_SIZE;
                if (code == GLFW.GLFW_KEY_BACKSPACE || code == GLFW.GLFW_KEY_TAB || code == GLFW.GLFW_KEY_CAPS_LOCK ||
                    code == GLFW.GLFW_KEY_ENTER || code == GLFW.GLFW_KEY_LEFT_SHIFT || code == GLFW.GLFW_KEY_RIGHT_SHIFT) {
                    w = (int)(KEY_SIZE * 1.8);
                } else if (code == GLFW.GLFW_KEY_SPACE) {
                    w = KEY_SIZE * 5;
                }
                keyLayout.put(code, new int[]{x, y, w, KEY_SIZE});
                x += w + MARGIN;
            }
            y += KEY_SIZE + MARGIN;
        }

        this.addDrawableChild(ButtonWidget.builder(Text.literal("← Назад"), btn -> {
            this.client.setScreen(parent);
        }).dimensions(10, 5, 50, 15).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("💾 Сохранить профиль"), btn -> {
            KeyBindProfiles.saveCurrentProfile();
        }).dimensions(this.width - 120, 5, 110, 15).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("📂 Загрузить"), btn -> {
            // Позже добавим загрузку
        }).dimensions(this.width - 235, 5, 110, 15).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, 0xFF000000);
        super.render(context, mouseX, mouseY, delta);

        Map<Integer, KeyBinding> codeToBind = new HashMap<>();
        for (KeyBinding bind : MinecraftClient.getInstance().options.allKeys) {
            InputUtil.Key key = InputUtil.fromTranslationKey(bind.getBoundKeyTranslationKey());
            if (key.getCategory() == InputUtil.Type.KEYSYM) {
                codeToBind.put(key.getCode(), bind);
            }
        }

        for (var entry : keyLayout.entrySet()) {
            int code = entry.getKey();
            int[] r = entry.getValue();
            int color = 0xFFAAAAAA;
            KeyBinding existing = codeToBind.get(code);
            if (existing != null) {
                color = 0xFFFF0000;
            }
            context.fill(r[0], r[1], r[0] + r[2], r[1] + r[3], color);
            String label = getKeyName(code);
            context.drawTextWithShadow(textRenderer, label, r[0] + 3, r[1] + (r[3] - 8) / 2, 0xFFFFFFFF);
        }

        if (selectedBind != null) {
            String msg = "Нажмите клавишу для '" + Text.translatable(selectedBind.getTranslationKey()).getString() + "'";
            context.drawTextWithShadow(textRenderer, msg, 10, 25, 0xFFFFFFFF);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            for (var entry : keyLayout.entrySet()) {
                int[] r = entry.getValue();
                if (mouseX >= r[0] && mouseX <= r[0] + r[2] && mouseY >= r[1] && mouseY <= r[1] + r[3]) {
                    int code = entry.getKey();
                    if (selectedBind != null) {
                        selectedBind.setBoundKey(InputUtil.Type.KEYSYM.createFromCode(code));
                        MinecraftClient.getInstance().options.write();
                        this.client.setScreen(parent);
                    } else {
                        for (KeyBinding b : MinecraftClient.getInstance().options.allKeys) {
                            InputUtil.Key key = InputUtil.fromTranslationKey(b.getBoundKeyTranslationKey());
                            if (key.getCode() == code && key.getCategory() == InputUtil.Type.KEYSYM) {
                                this.client.setScreen(new KeyBindScreen(this));
                                break;
                            }
                        }
                    }
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private String getKeyName(int code) {
        String name = GLFW.glfwGetKeyName(code, 0);
        if (name == null) {
            switch (code) {
                case GLFW.GLFW_KEY_SPACE: return "Space";
                case GLFW.GLFW_KEY_ENTER: return "Enter";
                case GLFW.GLFW_KEY_BACKSPACE: return "Bksp";
                case GLFW.GLFW_KEY_TAB: return "Tab";
                case GLFW.GLFW_KEY_LEFT_SHIFT: case GLFW.GLFW_KEY_RIGHT_SHIFT: return "Shift";
                case GLFW.GLFW_KEY_LEFT_CONTROL: case GLFW.GLFW_KEY_RIGHT_CONTROL: return "Ctrl";
                case GLFW.GLFW_KEY_LEFT_ALT: case GLFW.GLFW_KEY_RIGHT_ALT: return "Alt";
                case GLFW.GLFW_KEY_CAPS_LOCK: return "Caps";
                default: return "";
            }
        }
        return name.toUpperCase();
    }
}
