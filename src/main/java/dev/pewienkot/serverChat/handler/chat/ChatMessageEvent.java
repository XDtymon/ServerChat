package dev.pewienkot.serverChat.handler.chat;

import dev.pewienkot.serverChat.ServerChatPlugin;
import dev.pewienkot.serverChat.configuration.PluginConfiguration;
import dev.pewienkot.serverChat.messages.Messages;
import io.papermc.paper.chat.ChatRenderer;
import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import net.kyori.adventure.text.minimessage.tag.standard.StandardTags;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.checkerframework.checker.units.qual.A;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class ChatMessageEvent implements Listener {

    // ========================================== FIELDS

    private static final String BYPASS_COOLDOWN = "serverchat.bypass-cooldown";

    private static final MiniMessage MM = MiniMessage.miniMessage();
    private static final PlainTextComponentSerializer PLAIN = PlainTextComponentSerializer.plainText();

    private final Messages messages;
    private final ChatHandler chatHandler;
    private final PluginConfiguration configuration;

    // ========================================== INITIALIZATION

    public ChatMessageEvent(ServerChatPlugin plugin) {
        this.messages = plugin.messages();
        this.chatHandler = plugin.chatHandler();
        this.configuration = plugin.configuration();
    }

    // ========================================== MESSAGE

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onChat(AsyncChatEvent event) {
        Player player = event.getPlayer();
        UUID playerUUID = player.getUniqueId();

        if (chatHandler.chatCooldown().hasCooldown(playerUUID)) {
            messages.CHAT_MESSAGE_COOLDOWN.message().send(player);
            event.setCancelled(true);
            return;
        }

        String plain = PLAIN.serialize(event.message());


        // --- Formated message
        Component newMessage = chatHandler.chatFilter().message(player, plain);

        if (newMessage == null) {
            messages.CHAT_MESSAGE_NOT_ALLOWED.message().send(player);
            event.setCancelled(true);
            return;
        }

        // --- Removes ignored players
        event.viewers().removeIf(audience ->
                audience instanceof Player viewer
                        && !viewer.equals(player)
                        && chatHandler.chatIgnoreHandler().isIgnored(player, viewer));

        // --- Sender's prefix
        Component prefix = chatHandler.prefixCacheHandler().prefix(playerUUID);

        // --- New message
        event.renderer(ChatRenderer.viewerUnaware((source, displayName, message) ->
                MM.deserialize(configuration.messageFormat(), TagResolver.resolver(
                        Placeholder.component("prefix", prefix),
                        Placeholder.unparsed("name", source.getName()),
                        Placeholder.component("message", newMessage)
                ))
        ));

        if (!player.hasPermission(BYPASS_COOLDOWN)) chatHandler.chatCooldown().applyCooldown(playerUUID);
    }

}
