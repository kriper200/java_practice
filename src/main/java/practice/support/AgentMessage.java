package practice.support;

import java.time.Instant;

public final class AgentMessage extends TicketMessage {
    public AgentMessage(long id, long ticketId, SupportAgent sender,
                        String text, Instant createdAt) {
        super(id, ticketId, sender, text, createdAt);
    }

    @Override
    public String getSenderType() {
        return "SUPPORT_AGENT";
    }
}
