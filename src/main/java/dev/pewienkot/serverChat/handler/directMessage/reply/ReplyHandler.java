package dev.pewienkot.serverChat.handler.directMessage.reply;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Simple class for handling
 * /reply and /message
 */
public class ReplyHandler {

    private final ConcurrentHashMap<UUID, UUID> replyTargets;

    public ReplyHandler() {
        this.replyTargets = new ConcurrentHashMap<>();
    }

    /**
     * Updates the <code>/reply</code> target
     */
    public void update(
            UUID sender,
            UUID target
    ) {
        replyTargets.put(sender, target);
        replyTargets.put(target, sender);
    }

    public void updateSingle(
            UUID sender,
            UUID target
    ) {
        replyTargets.put(sender, target);
    }

    public UUID replyTarget(UUID sender) {
        return replyTargets.get(sender);
    }

    public boolean hasReplyTarget(UUID sender) {
        return replyTargets.contains(sender);
    }

    public void clearReplyTarget(UUID sender) {
        replyTargets.remove(sender);
    }
}
