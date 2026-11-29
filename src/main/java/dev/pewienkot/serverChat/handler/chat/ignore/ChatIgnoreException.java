package dev.pewienkot.serverChat.handler.chat.ignore;

import dev.pewienkot.serverChat.messages.Message;
import dev.pewienkot.serverChat.util.ColorfulException;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;

public class ChatIgnoreException extends ColorfulException {

    public ChatIgnoreException(Message message, TagResolver... r) {
        super(message, r);
    }

}