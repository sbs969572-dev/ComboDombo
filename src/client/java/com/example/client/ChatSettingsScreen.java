package com.example.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class ChatSettingsScreen extends Screen {
    private final Screen parent;
    private EditBox secondsField, messageField;

    public ChatSettingsScreen(Screen parent) {
        super(Component.literal("Chat Sozlamalari"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int cx = this.width / 2;

        // Yoqish / O'chirish
        String toggleTxt = AccountManager.chatEnabled ? "§aAvto-Chat: YOQILGAN" : "§cAvto-Chat: O'CHIRILGAN";
        this.addRenderableWidget(Button.builder(Component.literal(toggleTxt), b -> {
            AccountManager.chatEnabled = !AccountManager.chatEnabled;
            this.rebuildWidgets();
        }).bounds(cx - 100, 40, 200, 20).build());

        // Soniya maydoni
        secondsField = new EditBox(this.font, cx - 100, 75, 200, 20, Component.literal("Soniya"));
        secondsField.setValue(String.valueOf(AccountManager.chatIntervalSeconds));
        this.addRenderableWidget(secondsField);

        // Xabar yoki /buyruq maydoni
        messageField = new EditBox(this.font, cx - 100, 110, 200, 20, Component.literal("Xabar"));
        messageField.setValue(AccountManager.chatMessage);
        this.addRenderableWidget(messageField);

        // Back
        this.addRenderableWidget(Button.builder(Component.literal("§aSaqlash & Back"), b -> {
            try {
                AccountManager.chatIntervalSeconds = Math.max(1, Integer.parseInt(secondsField.getValue().trim()));
            } catch (NumberFormatException ignored) {}
            AccountManager.chatMessage = messageField.getValue();
            if (this.minecraft != null) this.minecraft.setScreen(parent);
        }).bounds(cx - 100, 145, 125, 20).build());

        // Close
        this.addRenderableWidget(Button.builder(Component.literal("§cClose"), b -> {
            if (this.minecraft != null) this.minecraft.setScreen(null);
        }).bounds(cx + 30, 145, 70, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        super.render(graphics, mouseX, mouseY, delta);
        graphics.drawCenteredString(this.font, "Chat va Buyruq Sozlamalari", this.width / 2, 18, 0xFFFFFF);
        graphics.drawString(this.font, "Har necha soniyada:", this.width / 2 - 100, 64, 0xAAAAAA);
        graphics.drawString(this.font, "Xabar yoki /komanda:", this.width / 2 - 100, 99, 0xAAAAAA);
    }
}
