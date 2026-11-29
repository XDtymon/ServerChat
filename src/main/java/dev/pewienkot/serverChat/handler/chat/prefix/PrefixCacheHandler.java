package dev.pewienkot.serverChat.handler.chat.prefix;

import dev.pewienkot.serverChat.ServerChatPlugin;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.luckperms.api.LuckPerms;
import net.luckperms.api.cacheddata.CachedMetaData;
import net.luckperms.api.event.EventSubscription;
import net.luckperms.api.event.user.UserDataRecalculateEvent;
import net.luckperms.api.model.user.User;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class PrefixCacheHandler {

    private static final LegacyComponentSerializer LEGACY =
            LegacyComponentSerializer.legacyAmpersand();

    private final LuckPerms luckPerms;
    private final ConcurrentHashMap<UUID, Component> prefixes = new ConcurrentHashMap<>();
    private EventSubscription<UserDataRecalculateEvent> subscription;

    public PrefixCacheHandler(ServerChatPlugin plugin) {
        this.luckPerms = plugin.luckPerms();
        if (luckPerms == null) return;

        this.subscription = luckPerms.getEventBus().subscribe(
                plugin,
                UserDataRecalculateEvent.class,
                this::onRecalculate
        );

        for (Player player : Bukkit.getOnlinePlayers()) {
            refresh(player.getUniqueId());
        }
    }

    public void shutdown() {
        if (subscription != null) subscription.close();
        prefixes.clear();
    }

    public Component prefix(UUID uuid) {
        return prefixes.getOrDefault(uuid, Component.empty());
    }

    // ===================================================================================== EVENTS

    /**
     * Called on Player joining the server
     */
    public void join(UUID playerUUID) {
        refresh(playerUUID);
    }

    /**
     * Called on Player quiting the server
     */
    public void quit(UUID playerUUID) {
        prefixes.remove(playerUUID);
    }

    private void onRecalculate(UserDataRecalculateEvent event) {
        UUID uuid = event.getUser().getUniqueId();
        if (Bukkit.getPlayer(uuid) == null) return;

        update(uuid, event.getData().getMetaData());
    }

    // ===================================================================================== UTILITY

    private void refresh(UUID uuid) {
        if (luckPerms == null) {
            prefixes.put(uuid, Component.empty());
            return;
        }

        User user = luckPerms.getUserManager().getUser(uuid);
        if (user == null) return;

        update(uuid, user.getCachedData().getMetaData());
    }

    private void update(UUID uuid, CachedMetaData meta) {
        String raw = meta.getPrefix();
        prefixes.put(uuid, raw == null ? Component.empty() : LEGACY.deserialize(raw));
    }
}