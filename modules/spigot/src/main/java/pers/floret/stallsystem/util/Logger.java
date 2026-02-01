package pers.floret.stallsystem.util;

import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import pers.floret.shinycore.util.Strings;
import pers.floret.stallsystem.StallSystem;
import pers.floret.stallsystem.config.ConfigManager;


public final class Logger {

    public static void log(String message, Object... params) {
        String msg = Strings.replace(message, params);
        Bukkit.getConsoleSender().sendMessage(Strings.colors(msg));
    }

    public static void log(CommandSender sender, String message, Object... params) {
        if (Strings.isEmpty(message)) {
            return;
        }
        String msg = Strings.replace(message, params);
        final ConfigManager cm = StallSystem.getIns().getConfigManager();
        sender.sendMessage(Strings.colors(Strings.replace("§r{0} §6{1}", cm.getPrefix(), msg)));
    }

    private Logger() {
        throw new UnsupportedOperationException("the class cannot be instantiated.");
    }
}
