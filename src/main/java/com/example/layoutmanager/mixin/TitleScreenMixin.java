package com.example.layoutmanager.mixin;

import com.example.layoutmanager.gui.LayoutScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin extends Screen {
    protected TitleScreenMixin(Text title) { super(title); }

    @Inject(at = @At("RETURN"), method = "init")
    private void onInit(CallbackInfo ci) {
        // Добавляем кнопку прямо в init, который точно есть в 1.21.4
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Раскладки"), button -> {
            if (this.client != null) {
                this.client.setScreen(new LayoutScreen(this));
            }
        }).dimensions(10, 10, 100, 20).build());
    }
}
