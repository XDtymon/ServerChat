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

import java.util.UUID;
import java.util.regex.Pattern;

public class ChatMessageEvent implements Listener {

    private static final MiniMessage MM = MiniMessage.miniMessage();
    private static final PlainTextComponentSerializer PLAIN = PlainTextComponentSerializer.plainText();
    private static final TagResolver COLOR_TAGS = TagResolver.resolver(StandardTags.color(), StandardTags.decorations(), StandardTags.reset());

    // dozwolone: litery (Unicode), cyfry, spacje i znaki interpunkcyjne + kilka symboli
    private static final Pattern DISALLOWED =
            Pattern.compile("[^\\p{L}\\p{N}\\p{Zs}\\p{P}<>+=$^|~`]");

    // wariant tylko łacina + polskie znaki:
    // Pattern.compile("[^a-zA-ZąćęłńóśźżĄĆĘŁŃÓŚŹŻ0-9 \\p{P}<>+=$^|~`]");

    private final Messages messages;
    private final ChatHandler chatHandler;
    private final PluginConfiguration configuration;

    public ChatMessageEvent(ServerChatPlugin plugin) {
        this.messages = plugin.messages();
        this.chatHandler = plugin.chatHandler();
        this.configuration = plugin.configuration();
    }



    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onChat(AsyncChatEvent event) {
        Player player = event.getPlayer();
        UUID playerUUID = player.getUniqueId();
        String plain = PLAIN.serialize(event.message());

        // --- Removes ignored players
        event.viewers().removeIf(audience ->
                audience instanceof Player viewer
                        && !viewer.equals(player)
                        && chatHandler.chatIgnoreHandler().isIgnored(player, viewer));

        // --- Checks is sender has bypasses the char filter
        if (!player.hasPermission("serverchat.bypass-filter")) {
            String cleaned = DISALLOWED.matcher(plain).replaceAll("");
            if (cleaned.isBlank()) {
                event.setCancelled(true);
                messages.CHAT_MESSAGE_NOT_ALLOWED.message().send(player);
                return;
            }
            plain = cleaned;
        }

        // --- Sender's prefix
        Component prefix = chatHandler.prefixCacheHandler().prefix(playerUUID);

        // --- New message component
        Component newMessage = player.hasPermission("serverchat.color")
                ? MM.deserialize(plain, COLOR_TAGS)
                : Component.text(plain);

        // --- New message
        event.renderer(ChatRenderer.viewerUnaware((source, displayName, message) ->
            MM.deserialize(configuration.messageFormat(), TagResolver.resolver(
                    Placeholder.component("prefix", prefix),
                    Placeholder.unparsed("name", source.getName()),
                    Placeholder.component("message", newMessage)
            ))
        ));
    }
}
