package com.example.mixin.client;

import com.example.client.ComboAfkScreen;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PauseScreen.class)
public abstract class PauseScreenMixin extends Screen {
    @Unique
    private Button comboAfkHoverBtn;

    protected PauseScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "init", at = @At("RETURN"))
    private void initPauseHover(CallbackInfo ci) {
        comboAfkHoverBtn = Button.builder(Component.literal("§eComboAfk"), btn -> {
            if (this.minecraft != null) {
                this.minecraft.setScreen(new ComboAfkScreen(this));
            }
        }).bounds(6, 6, 85, 20).build();
        comboAfkHoverBtn.visible = false;
        this.addRenderableWidget(comboAfkHoverBtn);
    }

    @Inject(method = "render", at = @At("HEAD"))
    private void checkPauseHover(GuiGraphics graphics, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (comboAfkHoverBtn != null) {
            comboAfkHoverBtn.visible = (mouseX >= 0 && mouseX <= 105 && mouseY >= 0 && mouseY <= 35);
        }
    }
}

