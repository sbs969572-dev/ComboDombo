package com.example.client;

import com.example.mixin.client.MinecraftAccessor;
import net.minecraft.client.User;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.network.chat.Component;

import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.UUID;

public class ComboAfkScreen extends Screen {
    private final Screen parent;
    private boolean showAddForm = false;
    private EditBox nickInput, ipInput, xInput, zInput;

    public ComboAfkScreen(Screen parent) {
        super(Component.literal("ComboAfk Boshqaruv"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int cx = this.width / 2;

        // Yuqori tugmalar: Add Account | Go AFK | Borish | Chat | Close
        this.addRenderableWidget(Button.builder(Component.literal("Add Account"), b -> {
            showAddForm = !showAddForm;
            this.rebuildWidgets();
        }).bounds(cx - 195, 28, 80, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("§aGo AFK"), b -> {
            if (this.minecraft != null && this.minecraft.getConnection() != null) {
                BackgroundBotManager.detachCurrentSession(this.minecraft);
                this.minecraft.setScreen(new JoinMultiplayerScreen(new TitleScreen()));
            }
        }).bounds(cx - 110, 28, 65, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("§bBorish"), b -> {
            BackgroundBotManager.orderAllGo();
        }).bounds(cx - 40, 28, 65, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("Chat"), b -> {
            if (this.minecraft != null) this.minecraft.setScreen(new ChatSettingsScreen(this));
        }).bounds(cx + 30, 28, 55, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("§cClose"), b -> {
            if (this.minecraft != null) this.minecraft.setScreen(parent);
        }).bounds(cx + 90, 28, 55, 20).build());

        int listStartY = 58;

        // Add Account formasi
        if (showAddForm) {
            nickInput = new EditBox(this.font, cx - 195, 55, 95, 20, Component.literal("Nick"));
            nickInput.setHint(Component.literal("Nick..."));
            this.addRenderableWidget(nickInput);

            ipInput = new EditBox(this.font, cx - 95, 55, 110, 20, Component.literal("IP"));
            ipInput.setHint(Component.literal("Server IP..."));
            this.addRenderableWidget(ipInput);

            xInput = new EditBox(this.font, cx + 20, 55, 45, 20, Component.literal("X"));
            xInput.setHint(Component.literal("X"));
            this.addRenderableWidget(xInput);

            zInput = new EditBox(this.font, cx + 70, 55, 45, 20, Component.literal("Z"));
            zInput.setHint(Component.literal("Z"));
            this.addRenderableWidget(zInput);

            this.addRenderableWidget(Button.builder(Component.literal("§a+"), b -> {
                String n = nickInput.getValue().trim();
                String ip = ipInput.getValue().trim();
                double x = parseDoubleSafe(xInput.getValue());
                double z = parseDoubleSafe(zInput.getValue());
                if (!n.isEmpty() && !ip.isEmpty()) {
                    AccountManager.ACCOUNTS.add(new AccountManager.AccountEntry(n, ip, x, z));
                    showAddForm = false;
                    this.rebuildWidgets();
                }
            }).bounds(cx + 120, 55, 25, 20).build());

            listStartY = 85;
        }

        // Akkauntlar ro'yxati: [Nick] [Play] [Start] [Edit] [X]
        for (int i = 0; i < AccountManager.ACCOUNTS.size(); i++) {
            final int index = i;
            AccountManager.AccountEntry acc = AccountManager.ACCOUNTS.get(i);
            int rowY = listStartY + (i * 24);

            // Play (Asosiy oynaga o'tib kirish)
            this.addRenderableWidget(Button.builder(Component.literal("§aPlay"), b -> {
                switchAndConnect(acc);
            }).bounds(cx - 10, rowY, 45, 20).build());

            // Start (Orqa fonda bot sifatida serverga ulash)
            boolean isRunning = BackgroundBotManager.isBotRunning(acc.nick);
            String startLabel = isRunning ? "§eRunning" : "§bStart";
            this.addRenderableWidget(Button.builder(Component.literal(startLabel), b -> {
                BackgroundBotManager.startHeadlessBot(acc);
                this.rebuildWidgets();
            }).bounds(cx + 40, rowY, 55, 20).build());

            // Edit
            this.addRenderableWidget(Button.builder(Component.literal("Edit"), b -> {
                if (this.minecraft != null) {
                    this.minecraft.setScreen(new EditAccountScreen(this, acc));
                }
            }).bounds(cx + 100, rowY, 40, 20).build());

            // X (O'chirish)
            this.addRenderableWidget(Button.builder(Component.literal("§cX"), b -> {
                BackgroundBotManager.stopBot(acc.nick);
                AccountManager.ACCOUNTS.remove(index);
                this.rebuildWidgets();
            }).bounds(cx + 145, rowY, 22, 20).build());
        }
    }

    private void switchAndConnect(AccountManager.AccountEntry acc) {
        if (this.minecraft == null) return;
        UUID uuid = UUID.nameUUIDFromBytes(("OfflinePlayer:" + acc.nick).getBytes(StandardCharsets.UTF_8));
        User user = new User(acc.nick, uuid, "", Optional.empty(), Optional.empty());
        ((MinecraftAccessor) this.minecraft).setUser(user);

        ServerAddress address = ServerAddress.parseString(acc.serverIp);
        ServerData data = new ServerData("ComboAfk", acc.serverIp, ServerData.Type.OTHER);
        ConnectScreen.startConnecting(this, this.minecraft, address, data, false, null);
    }

    private double parseDoubleSafe(String s) {
        try { return Double.parseDouble(s.trim()); } catch (Exception e) { return 0.0; }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        super.render(graphics, mouseX, mouseY, delta);
        graphics.drawCenteredString(this.font, "ComboAfk Manager | Fon botlar: §a" + BackgroundBotManager.getActiveBotCount(), this.width / 2, 10, 0xFFFFFF);

        int listStartY = showAddForm ? 85 : 58;
        for (int i = 0; i < AccountManager.ACCOUNTS.size(); i++) {
            AccountManager.AccountEntry acc = AccountManager.ACCOUNTS.get(i);
            int rowY = listStartY + (i * 24) + 6;
            graphics.drawString(this.font, "§f" + acc.nick + " §7(" + (int)acc.targetX + ", " + (int)acc.targetZ + ")", this.width / 2 - 195, rowY, 0xFFFFFF);
        }
    }
}
