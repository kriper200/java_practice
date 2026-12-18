package practice.support;

import java.util.Set;

public final class SupportAgent extends User {
    private final boolean online;
    private final Set<Long> categoryIds;
    private final int maxTickets;
    private int activeTickets;

    public SupportAgent(long id, String fullName, boolean online,
                        Set<Long> categoryIds, int activeTickets, int maxTickets) {
        super(id, fullName);
        this.online = online;
        this.categoryIds = Set.copyOf(categoryIds);
        this.activeTickets = activeTickets;
        this.maxTickets = maxTickets;
    }

    public int getActiveTickets() {
        return activeTickets;
    }

    public int getMaxTickets() {
        return maxTickets;
    }

    public boolean canAccept(long categoryId) {
        return online && categoryIds.contains(categoryId) && activeTickets < maxTickets;
    }

    void addActiveTicket() {
        activeTickets++;
    }

    void removeActiveTicket() {
        if (activeTickets > 0) {
            activeTickets--;
        }
    }
}
