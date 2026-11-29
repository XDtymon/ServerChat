package dev.pewienkot.serverChat.util;

import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.command.RemoteConsoleCommandSender;
import org.bukkit.entity.Player;

import java.util.UUID;

public class PlayerUtility {
    public static Player convertToPlayer(CommandSender sender) {
        if (sender instanceof Player player) return player;
        if (sender instanceof ConsoleCommandSender || sender instanceof RemoteConsoleCommandSender) {
            return Bukkit.getPlayer(UUID.fromString("0000-0000-0000-0000"));
        }

        return null;
    }

    public static UUID convertToUUID(CommandSender sender) {
        if (sender instanceof Player player) return player.getUniqueId();
        if (sender instanceof ConsoleCommandSender || sender instanceof RemoteConsoleCommandSender) {
            return UUID.fromString("0000-0000-0000-0000");
        }

        return null;
    }
}
