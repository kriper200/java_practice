package practice.support;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public final class Ticket {
    private final long id;
    private final Player player;
    private final Category category;
    private final String description;
    private final Instant createdAt;
    private final List<TicketMessage> messages = new ArrayList<>();
    private SupportAgent agent;
    private TicketStatus status;
    private Instant statusChangedAt;
    private Instant updatedAt;
    private double priorityScore;

    public Ticket(long id, Player player, Category category, String description,
                  long firstMessageId, String firstMessageText, Instant createdAt) {
        this.id = id;
        this.player = player;
        this.category = category;
        this.description = description;
        this.createdAt = createdAt;
        this.status = TicketStatus.NEW;
        this.statusChangedAt = createdAt;
        this.updatedAt = createdAt;
        messages.add(new PlayerMessage(firstMessageId, id, player, firstMessageText, createdAt));
    }

    public long getId() {
        return id;
    }

    public Player getPlayer() {
        return player;
    }

    public Category getCategory() {
        return category;
    }

    public String getDescription() {
        return description;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public SupportAgent getAgent() {
        return agent;
    }

    public TicketStatus getStatus() {
        return status;
    }

    public Instant getStatusChangedAt() {
        return statusChangedAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public double getPriorityScore() {
        return priorityScore;
    }

    public List<TicketMessage> getMessages() {
        return List.copyOf(messages);
    }

    public void addPlayerMessage(long messageId, String text, Instant createdAt) {
        messages.add(new PlayerMessage(messageId, id, player, text, createdAt));
        updatedAt = createdAt;
    }

    public void addAgentMessage(long messageId, String text, Instant createdAt) {
        if (agent == null) {
            throw new IllegalStateException("У тикета ещё нет назначенного сотрудника");
        }
        messages.add(new AgentMessage(messageId, id, agent, text, createdAt));
        updatedAt = createdAt;
    }

    void setPriorityScore(double priorityScore) {
        this.priorityScore = priorityScore;
    }

    void setAgent(SupportAgent agent) {
        this.agent = agent;
    }

    void changeStatus(TicketStatus status, Instant changedAt) {
        this.status = status;
        this.statusChangedAt = changedAt;
        this.updatedAt = changedAt;
    }
}
