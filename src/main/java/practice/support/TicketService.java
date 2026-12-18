package practice.support;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class TicketService {
    private static final Duration PLAYER_REPLY_TIMEOUT = Duration.ofHours(24);
    private final PriorityStrategy priorityStrategy;

    public TicketService(PriorityStrategy priorityStrategy) {
        this.priorityStrategy = priorityStrategy;
    }

    public List<Ticket> prioritizeTickets(List<Ticket> tickets, Instant now) {
        List<Ticket> result = new ArrayList<>(tickets);
        for (Ticket ticket : result) {
            ticket.setPriorityScore(priorityStrategy.calculate(
                    ticket.getCategory(), ticket.getCreatedAt(), now
            ));
        }
        result.sort(
                Comparator.comparingDouble(Ticket::getPriorityScore)
                        .reversed()
                        .thenComparing(Ticket::getCreatedAt)
        );
        return result;
    }

    public boolean assignTicket(Ticket ticket, List<SupportAgent> agents, Instant now) {
        if (ticket.getStatus() != TicketStatus.NEW
                && ticket.getStatus() != TicketStatus.QUEUED) {
            return false;
        }

        SupportAgent selectedAgent = null;
        for (SupportAgent agent : agents) {
            if (!agent.canAccept(ticket.getCategory().getId())) {
                continue;
            }
            if (selectedAgent == null
                    || agent.getActiveTickets() < selectedAgent.getActiveTickets()
                    || (agent.getActiveTickets() == selectedAgent.getActiveTickets()
                    && agent.getId() < selectedAgent.getId())) {
                selectedAgent = agent;
            }
        }

        if (selectedAgent == null) {
            ticket.setAgent(null);
            ticket.changeStatus(TicketStatus.QUEUED, now);
            return false;
        }

        ticket.setAgent(selectedAgent);
        selectedAgent.addActiveTicket();
        ticket.changeStatus(TicketStatus.IN_PROGRESS, now);
        return true;
    }

    public boolean applyEvent(Ticket ticket, TicketEvent event, Instant now) {
        TicketStatus nextStatus = getNextStatus(ticket.getStatus(), event);
        if (nextStatus == null) {
            return false;
        }
        releaseAgentIfClosed(ticket, nextStatus);
        ticket.changeStatus(nextStatus, now);
        return true;
    }

    public boolean closeAfterTimeout(Ticket ticket, Instant now) {
        if (ticket.getStatus() != TicketStatus.WAITING_PLAYER) {
            return false;
        }
        if (Duration.between(ticket.getStatusChangedAt(), now)
                .compareTo(PLAYER_REPLY_TIMEOUT) < 0) {
            return false;
        }
        releaseAgentIfClosed(ticket, TicketStatus.CLOSED);
        ticket.changeStatus(TicketStatus.CLOSED, now);
        return true;
    }

    public int closeExpiredTickets(List<Ticket> tickets, Instant now) {
        int closedCount = 0;
        for (Ticket ticket : tickets) {
            if (closeAfterTimeout(ticket, now)) {
                closedCount++;
            }
        }
        return closedCount;
    }

    private TicketStatus getNextStatus(TicketStatus current, TicketEvent event) {
        return switch (current) {
            case WAITING_PLAYER -> switch (event) {
                case PLAYER_REPLY -> TicketStatus.IN_PROGRESS;
                case PLAYER_CONFIRMED -> TicketStatus.CLOSED;
                default -> null;
            };
            case IN_PROGRESS -> switch (event) {
                case SUPPORT_RESOLVED -> TicketStatus.WAITING_PLAYER;
                case SUPPORT_ESCALATED -> TicketStatus.ESCALATED;
                default -> null;
            };
            case ESCALATED -> event == TicketEvent.SPECIALIST_RESOLVED
                    ? TicketStatus.WAITING_PLAYER : null;
            default -> null;
        };
    }

    private void releaseAgentIfClosed(Ticket ticket, TicketStatus nextStatus) {
        if (nextStatus == TicketStatus.CLOSED && ticket.getAgent() != null) {
            ticket.getAgent().removeActiveTicket();
        }
    }
}
