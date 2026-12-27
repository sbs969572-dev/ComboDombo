package com.example.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundSwingPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class BackgroundBotManager {
    private static final List<BotSession> BOTS = new ArrayList<>();

    public static void detachCurrentSession(Minecraft client) {
        if (client.getConnection() == null || client.player == null) return;
        String nick = client.getUser().getName();
        AccountManager.AccountEntry entry = AccountManager.findByNick(nick);
        if (entry == null) {
            String ip = client.getCurrentServer() != null ? client.getCurrentServer().ip : "localhost";
            entry = new AccountManager.AccountEntry(nick, ip, client.player.getX(), client.player.getZ());
            AccountManager.ACCOUNTS.add(entry);
        }
        entry.isGoOrdered = false; // Buyruq berilmaguncha bormaydi

        BOTS.add(new BotSession(
                entry,
                client.getConnection().getConnection(),
                client.getConnection(),
                client.player.getX(),
                client.player.getY(),
                client.player.getZ()
        ));
        client.disconnect(new net.minecraft.client.gui.screens.TitleScreen(), false);
    }

    public static void startHeadlessBot(AccountManager.AccountEntry entry) {
        // Mavjud faol sessiya orqali ro'yxatga qo'shish uchun placeholder
        entry.isGoOrdered = false;
    }

    public static void stopBot(String nick) {
        BOTS.removeIf(b -> {
            if (b.entry.nick.equalsIgnoreCase(nick)) {
                b.connection.disconnect(Component.literal("Stopped"));
                return true;
            }
            return false;
        });
    }

    public static boolean isBotRunning(String nick) {
        return BOTS.stream().anyMatch(b -> b.entry.nick.equalsIgnoreCase(nick) && b.connection.isConnected());
    }

    public static int getActiveBotCount() {
        return BOTS.size();
    }

    public static void orderAllGo() {
        for (BotSession bot : BOTS) {
            bot.entry.isGoOrdered = true;
            bot.entry.hasDropped = false;
        }
    }

    // Chat buyruqlarini qayta ishlash: /comboafk <nik|all> <go|chat> [xabar]
    public static void handleChatCommand(String rawCommand) {
        String[] parts = rawCommand.split(" ", 4);
        Minecraft mc = Minecraft.getInstance();
        if (parts.length < 3 || mc.player == null) return;

        String target = parts[1];
        String action = parts[2].toLowerCase();

        if (action.equals("go")) {
            if (target.equalsIgnoreCase("all")) {
                orderAllGo();
                mc.player.displayClientMessage(Component.literal("§a[ComboAfk] Barcha botlar manzilga yo'naldi!"), false);
            } else {
                for (BotSession bot : BOTS) {
                    if (bot.entry.nick.equalsIgnoreCase(target)) {
                        bot.entry.isGoOrdered = true;
                        bot.entry.hasDropped = false;
                        mc.player.displayClientMessage(Component.literal("§a[ComboAfk] " + target + " manzilga yo'naldi!"), false);
                    }
                }
            }
        } else if (action.equals("chat") && parts.length == 4) {
            String text = parts[3];
            for (BotSession bot : BOTS) {
                if (target.equalsIgnoreCase("all") || bot.entry.nick.equalsIgnoreCase(target)) {
                    if (text.startsWith("/")) {
                        bot.listener.sendCommand(text.substring(1));
                    } else {
                        bot.listener.sendChat(text);
                    }
                }
            }
        }
    }

    public static void tickAll() {
        Iterator<BotSession> it = BOTS.iterator();
        while (it.hasNext()) {
            BotSession bot = it.next();
            if (!bot.connection.isConnected()) {
                it.remove();
                continue;
            }
            bot.tick();
        }
    }

    private static class BotSession {
        final AccountManager.AccountEntry entry;
        final Connection connection;
        final ClientPacketListener listener;
        double x, y, z;
        int swingTimer = 0;
        int chatTimer = 0;

        BotSession(AccountManager.AccountEntry entry, Connection connection, ClientPacketListener listener, double x, double y, double z) {
            this.entry = entry;
            this.connection = connection;
            this.listener = listener;
            this.x = x;
            this.y = y;
            this.z = z;
        }

        void tick() {
            connection.tick();

            // Faqat /comboafk <nik> go yoki Borish tugmasi bosilganda yuradi
            if (entry.isGoOrdered) {
                double dx = entry.targetX - x;
                double dz = entry.targetZ - z;
                double dist = Math.sqrt(dx * dx + dz * dz);

                if (dist > 0.5) {
                    double speed = Math.min(0.21, dist);
                    x += (dx / dist) * speed;
                    z += (dz / dist) * speed;
                    float yaw = (float) (Mth.atan2(dz, dx) * (180.0 / Math.PI)) - 90.0F;
                    connection.send(new ServerboundMovePlayerPacket.PosRot(x, y, z, yaw, 0.0F, true, false));
                } else if (!entry.hasDropped) {
                    // Boshni 38 gradus tepaga (-38.0F pitch) ko'tarish, shunda buyum uzoqqa uchadi va inventarga qaytmaydi
                    float yaw = (float) (Mth.atan2(dz, dx) * (180.0 / Math.PI)) - 90.0F;
                    connection.send(new ServerboundMovePlayerPacket.PosRot(x, y, z, yaw, -38.0F, true, false));

                    // Prismarine Shard tashlash
                    connection.send(new ServerboundPlayerActionPacket(
                            ServerboundPlayerActionPacket.Action.DROP_ALL_ITEMS,
                            BlockPos.ZERO,
                            Direction.DOWN
                    ));
                    entry.hasDropped = true;
                    entry.isGoOrdered = false;
                }
            }

            // Anti-AFK (doimiy ishlaydi)
            swingTimer++;
            if (swingTimer >= 100) {
                connection.send(new ServerboundSwingPacket(InteractionHand.MAIN_HAND));
                swingTimer = 0;
            }

            // Avto-Chat (Chat oynasidagi sozlama bo'yicha)
            if (AccountManager.chatEnabled && !AccountManager.chatMessage.isEmpty()) {
                chatTimer++;
                if (chatTimer >= AccountManager.chatIntervalSeconds * 20) {
                    String msg = AccountManager.chatMessage;
                    if (msg.startsWith("/")) {
                        listener.sendCommand(msg.substring(1));
                    } else {
                        listener.sendChat(msg);
                    }
                    chatTimer = 0;
                }
            }
        }
    }
}
