package practice.support;

import java.time.Instant;

public abstract class TicketMessage {
    private final long id;
    private final long ticketId;
    private final User sender;
    private final String text;
    private final Instant createdAt;

    protected TicketMessage(long id, long ticketId, User sender,
                            String text, Instant createdAt) {
        this.id = id;
        this.ticketId = ticketId;
        this.sender = sender;
        this.text = text;
        this.createdAt = createdAt;
    }

    public long getId() {
        return id;
    }

    public long getTicketId() {
        return ticketId;
    }

    public User getSender() {
        return sender;
    }

    public String getText() {
        return text;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public abstract String getSenderType();
}
