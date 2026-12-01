package dev.pewienkot.serverChat.handler.chat;

import dev.pewienkot.serverChat.ServerChatPlugin;
import dev.pewienkot.serverChat.messages.Messages;
import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import net.kyori.adventure.text.minimessage.tag.standard.StandardTags;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.entity.Player;

import java.util.Set;
import java.util.stream.Collectors;

public class ChatFilter {


    /** All tags, should be used in 100% save scenarios **/
    private static final MiniMessage MM = MiniMessage.miniMessage();

    /**
     * Tags for players with ranks
     * Includes colors, decorations (ex. bold) and reset
     * */
    private static final MiniMessage MM_PLAYER = MiniMessage.builder()
            .tags(TagResolver.resolver(
                    StandardTags.color(),
                    StandardTags.decorations(),
                    StandardTags.reset()
            ))
            .build();

    private final String BASE_CHARS;

    /** For normal players **/
    private final Set<Character> ALLOWED;

    /** For players with ranks [colors] **/
    private final Set<Character> ALLOWED_COLOR;

    public ChatFilter(ServerChatPlugin plugin) {
        BASE_CHARS = plugin.configuration().baseChars();
        ALLOWED = toSet(BASE_CHARS);
        ALLOWED_COLOR = toSet(BASE_CHARS + "<>");
    }


    public Component message(
            Player player,
            String plain
    ) {

        boolean canColor = player.hasPermission("serverchat.color");
        boolean bypassFilter = player.hasPermission("serverchat.bypass-filter");

        // --- Checks is sender has bypasses the char filter
        if (!bypassFilter) {
            String cleaned = filter(plain, canColor ? ALLOWED_COLOR : ALLOWED);
            if (cleaned.isBlank()) {
                return null;
            }
            plain = cleaned;
        }

        // --- New message component
        return canColor ? MM_PLAYER.deserialize(plain) : Component.text(plain);
    }


    // ========================================== UTILITY

    private static String filter(String input, Set<Character> allowed) {
        StringBuilder sb = new StringBuilder(input.length());
        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            if (allowed.contains(c)) sb.append(c);
        }
        return sb.toString();
    }

    private static Set<Character> toSet(String chars) {
        return chars.chars()
                .mapToObj(c -> (char) c)
                .collect(Collectors.toUnmodifiableSet());
    }

}
