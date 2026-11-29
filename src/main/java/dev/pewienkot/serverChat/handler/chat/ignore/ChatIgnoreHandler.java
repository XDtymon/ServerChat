package dev.pewienkot.serverChat.handler.chat.ignore;

import dev.pewienkot.serverChat.ServerChatPlugin;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class ChatIgnoreHandler {

    private final MiniMessage MM = MiniMessage.miniMessage();

    private final ServerChatPlugin plugin;
    private final ConcurrentHashMap<UUID, Set<UUID>> ignoredByPlayer;

    // ===================================================================================== INITIALIZATION

    public ChatIgnoreHandler(ServerChatPlugin plugin) {
        this.plugin = plugin;
        this.ignoredByPlayer = new ConcurrentHashMap<>();
    }

    public void save(UUID playerUUID) throws SQLException {
        Set<UUID> ignored = ignoredByPlayer.get(playerUUID);
        if (ignored == null) return;

        savePlayerData(playerUUID, ignored);
    }

    // ===================================================================================== LOAD & SAVE

    public void load(UUID playerUUID) throws SQLException {
        Set<UUID> data = loadPlayerData(playerUUID);
        ignoredByPlayer.put(playerUUID, data);
    }

    /**
     * Saves Player's ignored targets in the database
     * @param playerUUID Player's UUID
     * @param ignored Ignored list
     */
    public void savePlayerData(UUID playerUUID, Set<UUID> ignored) throws SQLException {
        Connection connection = plugin.dbManager().dbConnection().getConnection();

        boolean oldAutoCommit = connection.getAutoCommit();
        connection.setAutoCommit(false);

        try (PreparedStatement delete = connection.prepareStatement(
                "DELETE FROM ignores WHERE player = ?");
             PreparedStatement insert = connection.prepareStatement(
                     "INSERT INTO ignores (player, ignored) VALUES (?, ?)")) {

            delete.setString(1, playerUUID.toString());
            delete.executeUpdate();

            for (UUID uuid : ignored) {
                insert.setString(1, playerUUID.toString());
                insert.setString(2, uuid.toString());
                insert.addBatch();
            }
            insert.executeBatch();

            connection.commit();
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(oldAutoCommit);
        }
    }

    /**
     * Saves Player's ignored targets in the database
     * @param playerUUID Player's UUID
     * @return Set of ignored people
     */
    public Set<UUID> loadPlayerData(UUID playerUUID) throws SQLException {
        Connection connection = plugin.dbManager().dbConnection().getConnection();
        Set<UUID> ignored = ConcurrentHashMap.newKeySet();

        try (PreparedStatement select = connection.prepareStatement(
                "SELECT ignored FROM ignores WHERE player = ?")) {
            select.setString(1, playerUUID.toString());

            try (ResultSet rs = select.executeQuery()) {
                while (rs.next()) {
                    ignored.add(UUID.fromString(rs.getString("ignored")));
                }
            }
        }
        return ignored;
    }

    /**
     * Saves all player's ignore data
     * Should be called on reload and plugin disable
     */
    public void saveAll() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            try {
                save(player.getUniqueId());
            } catch (SQLException e) {
                plugin.messages().CHAT_IGNORE_SAVE_ERROR.message(
                        Placeholder.unparsed("player", player.getName())
                ).console();
            }
        }
    }

    // ===================================================================================== MODIFY

    /**
     * Marks the player as ignored
     * @param sender Sender of the ignore action
     * @param target Ignored player, CANNOT BE NULL
     */
    public void ignorePlayer(
            Player sender,
            OfflinePlayer target
    ) {
        if (target == null) return;
        ignoredByPlayer
                .computeIfAbsent(sender.getUniqueId(), _ -> ConcurrentHashMap.newKeySet())
                .add(target.getUniqueId());

        if (plugin.configuration().isDebug()) {
            String targetName = "Unknown";
            if (target.getName() != null) targetName = target.getName();
            plugin.getComponentLogger().info(MM.deserialize(
                    "<green>Target <white><target> <green>is being ignored by <white><player>",
                    TagResolver.resolver(
                            Placeholder.unparsed("target", targetName),
                            Placeholder.unparsed("player", sender.getName())
                    )
            ));
        }
    }

    /**
     * Un-ignores a player
     * @param sender Sender of the unignore action
     * @param target Player to unignore
     */
    public void unignorePlayer(
            Player sender,
            OfflinePlayer target
    ) throws ChatIgnoreException {
        UUID senderUUID = sender.getUniqueId();
        Set<UUID> ignored = ignoredByPlayer.get(senderUUID);
        if (ignored == null) throw new ChatIgnoreException(plugin.messages().CHAT_IGNORE_EMPTY);
        UUID targetUUID = target.getUniqueId();
        String targetName = "Unknown";
        if (target.getName() != null) targetName = target.getName();
        if (!ignored.contains(targetUUID)) throw new ChatIgnoreException(
                plugin.messages().CHAT_PLAYER_NOT_IGNORED,
                Placeholder.parsed("player", targetName)
        );

        ignored.remove(targetUUID);

        if (plugin.configuration().isDebug()) plugin.getComponentLogger().info(MM.deserialize(
                "<green>Target <white><target> <green>has been un-ignored by <white><player>",
                TagResolver.resolver(
                        Placeholder.unparsed("target", targetName),
                        Placeholder.unparsed("player", sender.getName())
                )
        ));
    }

    // ===================================================================================== UTILITY

    /**
     * @return If player is saved, returns true
     */
    public boolean isPlayerSaved(Connection connection, UUID player) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(
                "SELECT 1 FROM ignores WHERE player = ? LIMIT 1")) {
            ps.setString(1, player.toString());

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // ===================================================================================== ACCESS

    /**
     * @return True if <code>Target</code> is ignored by <code>Player</code>
     */
    public boolean isIgnored(OfflinePlayer target, Player player) {
        Set<UUID> ignored = ignoredByPlayer.get(player.getUniqueId());
        return ignored != null && ignored.contains(target.getUniqueId());
    }
}
