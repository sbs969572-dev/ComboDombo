package com.example.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class EditAccountScreen extends Screen {
    private final Screen parent;
    private final AccountManager.AccountEntry account;
    private EditBox ipField, xField, zField;

    public EditAccountScreen(Screen parent, AccountManager.AccountEntry account) {
        super(Component.literal("Edit Account"));
        this.parent = parent;
        this.account = account;
    }

    @Override
    protected void init() {
        int cx = this.width / 2;

        // Nick (faqat ko'rish uchun, o'zgartirib bo'lmaydi)
        EditBox nickLocked = new EditBox(this.font, cx - 100, 45, 200, 20, Component.literal("Nick"));
        nickLocked.setValue(account.nick);
        nickLocked.setEditable(false);
        this.addRenderableWidget(nickLocked);

        // Server IP
        ipField = new EditBox(this.font, cx - 100, 75, 200, 20, Component.literal("Server IP"));
        ipField.setValue(account.serverIp);
        this.addRenderableWidget(ipField);

        // Koordinatalar
        xField = new EditBox(this.font, cx - 100, 105, 95, 20, Component.literal("X"));
        xField.setValue(String.valueOf(account.targetX));
        this.addRenderableWidget(xField);

        zField = new EditBox(this.font, cx + 5, 105, 95, 20, Component.literal("Z"));
        zField.setValue(String.valueOf(account.targetZ));
        this.addRenderableWidget(zField);

        // Saqlash va Back
        this.addRenderableWidget(Button.builder(Component.literal("§aSaqlash & Back"), b -> {
            account.serverIp = ipField.getValue().trim();
            try {
                account.targetX = Double.parseDouble(xField.getValue().trim());
                account.targetZ = Double.parseDouble(zField.getValue().trim());
            } catch (NumberFormatException ignored) {}
            if (this.minecraft != null) this.minecraft.setScreen(parent);
        }).bounds(cx - 100, 138, 125, 20).build());

        // Close
        this.addRenderableWidget(Button.builder(Component.literal("§cClose"), b -> {
            if (this.minecraft != null) this.minecraft.setScreen(null);
        }).bounds(cx + 30, 138, 70, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        super.render(graphics, mouseX, mouseY, delta);
        graphics.drawCenteredString(this.font, "Akkauntni tahrirlash: §e" + account.nick, this.width / 2, 20, 0xFFFFFF);
    }
}
