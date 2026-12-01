package dev.pewienkot.serverChat.handler.chat;

import dev.pewienkot.serverChat.ServerChatPlugin;
import dev.pewienkot.serverChat.handler.chat.ignore.ChatIgnoreHandler;
import dev.pewienkot.serverChat.handler.chat.prefix.PrefixCacheHandler;
import dev.pewienkot.serverChat.handler.directMessage.DirectMessageHandler;

public class ChatHandler {

    private final ChatIgnoreHandler chatIgnoreHandler;
    private final PrefixCacheHandler prefixCacheHandler;
    private final DirectMessageHandler directMessageHandler;
    private final ChatFilter chatFilter;
    private final ChatCooldown chatCooldown;

    public ChatHandler(ServerChatPlugin plugin) {
        this.chatIgnoreHandler = new ChatIgnoreHandler(plugin);
        this.prefixCacheHandler = new PrefixCacheHandler(plugin);
        this.directMessageHandler = new DirectMessageHandler(plugin);
        this.chatFilter = new ChatFilter(plugin);
        this.chatCooldown = new ChatCooldown(plugin);
    }

    public PrefixCacheHandler prefixCacheHandler() {
        return prefixCacheHandler;
    }

    public ChatIgnoreHandler chatIgnoreHandler() {
        return chatIgnoreHandler;
    }

    public DirectMessageHandler directMessageHandler() {
        return directMessageHandler;
    }

    public ChatFilter chatFilter() {
        return chatFilter;
    }

    public ChatCooldown chatCooldown() {
        return chatCooldown;
    }
}
