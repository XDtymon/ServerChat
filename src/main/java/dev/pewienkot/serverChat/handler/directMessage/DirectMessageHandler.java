package dev.pewienkot.serverChat.handler.directMessage;

import dev.pewienkot.serverChat.ServerChatPlugin;
import dev.pewienkot.serverChat.handler.chat.ignore.ChatIgnoreHandler;
import dev.pewienkot.serverChat.handler.directMessage.reply.ReplyHandler;
import dev.pewienkot.serverChat.messages.Message;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.UUID;

public class DirectMessageHandler {

    private final ServerChatPlugin plugin;
    private final ReplyHandler replyHandler;
    private final ChatIgnoreHandler chatIgnoreHandler;

    public DirectMessageHandler(ServerChatPlugin plugin) {
        this.plugin = plugin;
        this.replyHandler = new ReplyHandler();
        this.chatIgnoreHandler = plugin.chatHandler().chatIgnoreHandler();
    }

    /**
     * Sends a Direct Message, with known target
     * Used in /message and /reply
     *
     * @param target Target of the message
     * @param sender Direct Message Sender
     * @param message Message sent
     */
    public void sendMessage(
            Player target,
            Player sender,
            String message
    ) {
        String targetName = target.getName();
        String senderName = sender.getName();

        Message.Parsed parsedMessage = new Message(
                plugin.configuration().directMessageFormat(),
                plugin.configuration().prefix()
        ).message(
                Placeholder.unparsed("sender", senderName),
                Placeholder.unparsed("target", targetName),
                Placeholder.unparsed("message", message)
        );

        boolean ignored = chatIgnoreHandler.isIgnored(sender, target);

        if (!ignored) parsedMessage.send(target);
        parsedMessage.send(sender);

        if (!ignored) {
            replyHandler.update(
                    sender.getUniqueId(),
                    target.getUniqueId()
            );
        } else {
            replyHandler.updateSingle(
                    sender.getUniqueId(),
                    target.getUniqueId()
            );
        }

    }

    /**
     * Sends a Direct Message, without known target
     * Used in /message and /reply
     * REPLY TARGET MUST EXIST
     * @param sender Direct Message Sender
     * @param message Message sent
     */
    public void sendMessage(
            Player sender,
            String message
    ) {
        UUID senderUUID = sender.getUniqueId();
        Player target = Bukkit.getPlayer(replyHandler.replyTarget(senderUUID));

        if (target == null) return;

        sendMessage(
                target,
                sender,
                message
        );
    }

    public ReplyHandler replyHandler() {
        return replyHandler;
    }
}
