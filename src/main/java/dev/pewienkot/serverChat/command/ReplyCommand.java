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
import org.jspecify.annotations.Nullable;

import java.util.*;

public class ReplyCommand implements BasicCommand {

    private final ServerChatPlugin plugin;

    public ReplyCommand(ServerChatPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public void execute(CommandSourceStack commandSourceStack, String[] args) throws CommandSyntaxException {
        CommandSender sender = commandSourceStack.getSender();

        if (args.length == 0) {
            plugin.messages().MESSAGE_ILLEGAL_ARGS.message().send(sender);
            return;
        }

        Player player = PlayerUtility.convertToPlayer(sender);
        if (player == null) return;
        UUID senderUUID = player.getUniqueId();

        var replyHandler = plugin.chatHandler().directMessageHandler().replyHandler();

        if (!replyHandler.hasReplyTarget(senderUUID)) {
            plugin.messages().REPLY_NO_TARGET.message().send(sender);
            return;
        }

        UUID targetUUID = replyHandler.replyTarget(senderUUID);
        OfflinePlayer offlineTarget = Bukkit.getOfflinePlayer(targetUUID);
        String targetName = "Unknown";
        if (offlineTarget.getName() != null) targetName = offlineTarget.getName();

        Player target = offlineTarget.getPlayer();
        if (target == null) {
            plugin.messages().PLAYER_OFFLINE.message(
                    Placeholder.unparsed("player", targetName)
            ).send(sender);
            return;
        }

        String message = String.join(" ", args);

        plugin.chatHandler()
                .directMessageHandler()
                .sendMessage(
                        target,
                        player,
                        message
                );
    }

    @Override
    public @Nullable String permission() {
        return "serverchat.message.reply";
    }
}
