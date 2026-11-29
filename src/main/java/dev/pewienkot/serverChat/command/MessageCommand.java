package dev.pewienkot.serverChat.command;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.pewienkot.serverChat.ServerChatPlugin;
import dev.pewienkot.serverChat.util.PlayerUtility;
import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Locale;

public class MessageCommand implements BasicCommand {

    private final ServerChatPlugin plugin;

    public MessageCommand(ServerChatPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public void execute(CommandSourceStack commandSourceStack, String[] args) throws CommandSyntaxException {
        CommandSender sender = commandSourceStack.getSender();

        if (args.length == 0) {
            plugin.messages().MESSAGE_ILLEGAL_ARGS.message().send(sender);
            return;
        }

        String targetName = args[0];
        OfflinePlayer offlineTarget = Bukkit.getOfflinePlayerIfCached(targetName);
        if (offlineTarget == null) {
            plugin.messages().PLAYER_NEVER_PLAYED.message(
                    Placeholder.unparsed("player", targetName)
            ).send(sender);
            return;
        }

        Player target = offlineTarget.getPlayer();
        if (target == null) {
            plugin.messages().PLAYER_OFFLINE.message(
                    Placeholder.unparsed("player", targetName)
            ).send(sender);
            return;
        }

        String message = String.join(" ", Arrays.copyOfRange(args, 1, args.length));
        Player player = PlayerUtility.convertToPlayer(sender);
        if (player == null) return;

        if (player.getUniqueId().equals(target.getUniqueId())) {
            plugin.messages().MESSAGE_SELF.message().send(player);
            return;
        }

        plugin.chatHandler()
                .directMessageHandler()
                .sendMessage(
                        target,
                        player,
                        message
                );
    }

    @Override
    public @NonNull Collection<String> suggest(@NonNull CommandSourceStack commandSourceStack, String[] args) {
        if (args.length > 1) {
            return List.of();
        }

        CommandSender sender = commandSourceStack.getSender();
        String input = args.length == 0 ? "" : args[0].toLowerCase(Locale.ROOT);

        return Bukkit.getOnlinePlayers().stream()
                .filter(p -> !p.equals(sender))
                .filter(p -> !(sender instanceof Player viewer) || viewer.canSee(p))
                .map(Player::getName)
                .filter(name -> name.toLowerCase(Locale.ROOT).startsWith(input))
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .toList();
    }

    @Override
    public @Nullable String permission() {
        return "serverchat.message.use";
    }
}
