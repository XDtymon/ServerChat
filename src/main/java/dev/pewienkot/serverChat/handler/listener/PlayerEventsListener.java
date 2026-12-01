package dev.pewienkot.serverChat.handler.listener;

import com.destroystokyo.paper.profile.PlayerProfile;
import dev.pewienkot.serverChat.ServerChatPlugin;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.Tag;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.sql.SQLException;
import java.util.UUID;

public class PlayerEventsListener implements Listener {

    private static final MiniMessage MM = MiniMessage.miniMessage();

    private final ServerChatPlugin plugin;

    public PlayerEventsListener(ServerChatPlugin plugin) {
        this.plugin = plugin;
    }

    // ====================================== ON LOGIN

    @EventHandler
    public void onPlayerLogin(AsyncPlayerPreLoginEvent event) {
        try {
            plugin.chatHandler().chatIgnoreHandler().load(event.getUniqueId());
        } catch (SQLException e) {

            PlayerProfile p = event.getPlayerProfile();
            String playerName = "Unknown";
            if (p.getName() != null) {
                playerName = p.getName();
            }

            plugin.messages().CHAT_IGNORE_LOAD_ERROR.message(
                    Placeholder.unparsed("player", playerName)
            );

        }
    }

    // ====================================== ON JOIN

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();

        plugin.chatHandler().prefixCacheHandler().join(player.getUniqueId());

        event.joinMessage(MM.deserialize(
                plugin.configuration().joinMessage(),
                Placeholder.unparsed("player", player.getName()))
        );
    }

    // ====================================== ON QUIT

    @EventHandler
    public void onPlayerLeave(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        String playerName = player.getName();
        UUID uuid = player.getUniqueId();

        try {
            plugin.chatHandler().chatIgnoreHandler().save(uuid);
        } catch (SQLException e) {

            plugin.messages().CHAT_IGNORE_SAVE_ERROR.message(
                    Placeholder.unparsed("player", playerName)
            );

        }

        plugin.chatHandler().prefixCacheHandler().quit(uuid);
        plugin.chatHandler().chatCooldown().clear(uuid);

        event.quitMessage(MM.deserialize(
                plugin.configuration().quitMessage(),
                Placeholder.unparsed("player", playerName))
        );
    }
}
