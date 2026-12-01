package dev.pewienkot.serverChat.handler.chat;

import dev.pewienkot.serverChat.ServerChatPlugin;
import dev.pewienkot.serverChat.configuration.PluginConfiguration;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class ChatCooldown {

    private final ConcurrentHashMap<UUID, Long> cooldownByUUID;

    private final PluginConfiguration configuration;

    public ChatCooldown(ServerChatPlugin plugin) {
        this.cooldownByUUID = new ConcurrentHashMap<>();
        this.configuration = plugin.configuration();
    }


    // ========================================== COOLDOWN

    public boolean hasCooldown(UUID uuid) {
        if (!cooldownByUUID.containsKey(uuid)) return false;
        Long oldValue = cooldownByUUID.get(uuid);
        return oldValue >= System.currentTimeMillis();
    }

    public void applyCooldown(UUID uuid) {
        cooldownByUUID.put(uuid, (System.currentTimeMillis() + configuration.messageCooldown()));
    }

    public void clear(UUID uuid) {
        cooldownByUUID.remove(uuid);
    }

}
