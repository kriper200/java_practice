package practice.support;

import java.time.Instant;

public final class PlayerMessage extends TicketMessage {
    public PlayerMessage(long id, long ticketId, Player sender,
                         String text, Instant createdAt) {
        super(id, ticketId, sender, text, createdAt);
    }

    @Override
    public String getSenderType() {
        return "PLAYER";
    }
}
