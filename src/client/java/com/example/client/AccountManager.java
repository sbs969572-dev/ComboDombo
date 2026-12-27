package com.example.client;

import java.util.ArrayList;
import java.util.List;

public class AccountManager {
    public static class AccountEntry {
        public String nick;
        public String serverIp;
        public double targetX;
        public double targetZ;
        public boolean isGoOrdered = false;
        public boolean hasDropped = false;

        public AccountEntry(String nick, String serverIp, double targetX, double targetZ) {
            this.nick = nick;
            this.serverIp = serverIp;
            this.targetX = targetX;
            this.targetZ = targetZ;
        }
    }

    public static final List<AccountEntry> ACCOUNTS = new ArrayList<>();
    public static boolean chatEnabled = true;
    public static int chatIntervalSeconds = 60;
    public static String chatMessage = "Salom hammaga!";

    public static AccountEntry findByNick(String nick) {
        for (AccountEntry acc : ACCOUNTS) {
            if (acc.nick.equalsIgnoreCase(nick)) return acc;
        }
        return null;
    }
}
