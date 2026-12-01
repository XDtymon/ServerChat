package dev.pewienkot.serverChat;

import dev.pewienkot.serverChat.command.MessageCommand;
import dev.pewienkot.serverChat.command.ReplyCommand;
import dev.pewienkot.serverChat.command.pluginTemplate.ServerChatCommandTree;
import dev.pewienkot.serverChat.configuration.PluginConfiguration;
import dev.pewienkot.serverChat.data.DBManager;
import dev.pewienkot.serverChat.handler.ListenerHandler;
import dev.pewienkot.serverChat.handler.chat.ChatFilter;
import dev.pewienkot.serverChat.handler.chat.ChatHandler;
import dev.pewienkot.serverChat.handler.directMessage.DirectMessageHandler;
import dev.pewienkot.serverChat.messages.Messages;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.luckperms.api.LuckPerms;
import org.bukkit.Bukkit;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

public final class ServerChatPlugin extends JavaPlugin {

    // ------------------------------------------------ FIELDS

    // ---------- PLUGIN MANAGER

    private PluginManager PM;

    // ---------- CONFIG & MESSAGES

    /** Plugin's configuration **/
    private PluginConfiguration configuration;
    /** Plugin's messages **/
    private Messages messages;

    // ---------- API HOOKS

    private LuckPerms luckPerms;

    // ---------- PLUGIN FEATURES

    /** Plugin's database connection **/
    private DBManager dbManager;

    private ChatHandler chatHandler;

    /** Plugin's listenerHandler **/
    private ListenerHandler listenerHandler;



    // ================================================= STARTUP


    // --------------------------- ENABLE
    @Override
    public void onEnable() {
        initialize();
    }

    // --------------------------- DISABLE
    @Override
    public void onDisable() {
        if (chatHandler != null) {
            if (chatHandler.chatIgnoreHandler() != null) {
                chatHandler.chatIgnoreHandler().saveAll();
            }

            if (chatHandler.prefixCacheHandler() != null) {
                chatHandler.prefixCacheHandler().shutdown();
            }
        }
    }

    // ================================================= INITIALIZATION

    public void initialize() {
        PM = getServer().getPluginManager();

        configuration = new PluginConfiguration(this);
        messages = new Messages(this);

        getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event -> {
            event.registrar().register(new ServerChatCommandTree(this).create());
            event.registrar().register("reply", List.of("r"),  new ReplyCommand(this));
            event.registrar().register("message", List.of("msg", "tell"), new MessageCommand(this));
        });

        loadAPI();

        dbManager = new DBManager(this);

        chatHandler = new ChatHandler(this);

        listenerHandler = new ListenerHandler(this);

        if (configuration.isDebug()) {
            getComponentLogger().info(Component.text("Plugin launched in debug mode!", NamedTextColor.GOLD));
        }


    }

    public void loadAPI() {
        // ------- LuckPerms
        if (PM.getPlugin("LuckPerms") != null) {
            RegisteredServiceProvider<LuckPerms> provider =
                    Bukkit.getServicesManager().getRegistration(LuckPerms.class);
            if (provider != null) {
                luckPerms = provider.getProvider();
            }
        }
    }

    // ================================================= RELOAD

    public void reload() {

    }

    // ================================================= UTILITY

    public void fatalErrorStop(Component component) {
        Bukkit.getConsoleSender().sendMessage(component);
        getServer().getPluginManager().disablePlugin(this);
    }

    // ================================================= ACCESS

    // ============================== API HOOKS

    public LuckPerms luckPerms() {
        return luckPerms;
    }

    // ============================== CONFIG & MESSAGES

    public PluginConfiguration configuration() {
        return configuration;
    }

    public Messages messages() {
        return messages;
    }

    // ============================== PLUGIN

    public DBManager dbManager() {
        return dbManager;
    }

    public ChatHandler chatHandler() {
        return chatHandler;
    }

    public ListenerHandler listenerHandler() {
        return listenerHandler;
    }
}
