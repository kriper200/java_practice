package practice.support;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TicketServiceTest {
    private final Instant now = Instant.parse("2026-12-10T12:00:00Z");
    private Player player;
    private Category category;
    private TicketService service;

    @BeforeEach
    void setUp() {
        player = new Player(1, "PlayerOne", "player@example.com", "ACTIVE",
                now.minus(Duration.ofDays(10)));
        category = new Category(2, "Покупки", 2.0);
        service = new TicketService(new CategoryWaitPriorityStrategy());
    }

    @Test
    void ticketStartsWithPlayersFirstMessage() {
        Ticket ticket = ticket(100, now.minus(Duration.ofMinutes(30)));

        assertEquals(1, ticket.getMessages().size());
        assertEquals("PLAYER", ticket.getMessages().get(0).getSenderType());
        assertSame(player, ticket.getMessages().get(0).getSender());
    }

    @Test
    void priorityUsesCategoryWeightAndCapsWaitingFactor() {
        Ticket ticket = ticket(100, now.minus(Duration.ofMinutes(60)));
        Ticket olderTicket = ticket(101, now.minus(Duration.ofMinutes(300)));

        List<Ticket> ordered = service.prioritizeTickets(List.of(ticket, olderTicket), now);

        assertSame(olderTicket, ordered.get(0));
        assertEquals(4.0, ticket.getPriorityScore(), 0.000001);
        assertEquals(20.0, olderTicket.getPriorityScore(), 0.000001);
    }

    @Test
    void futureCreationTimeDoesNotCreateNegativePriority() {
        Ticket ticket = ticket(100, now.plus(Duration.ofMinutes(30)));

        service.prioritizeTickets(List.of(ticket), now);

        assertEquals(0.0, ticket.getPriorityScore(), 0.000001);
    }

    @Test
    void assignmentChoosesEligibleAgentWithSmallestLoad() {
        Ticket ticket = ticket(100, now);
        SupportAgent busy = agent(20, 3, 5, true, Set.of(category.getId()));
        SupportAgent available = agent(10, 1, 5, true, Set.of(category.getId()));

        assertTrue(service.assignTicket(ticket, List.of(busy, available), now));
        assertSame(available, ticket.getAgent());
        assertEquals(TicketStatus.IN_PROGRESS, ticket.getStatus());
        assertEquals(2, available.getActiveTickets());
    }

    @Test
    void ticketStaysQueuedWhenNoAgentCanAcceptIt() {
        Ticket ticket = ticket(100, now);
        SupportAgent offline = agent(20, 0, 5, false, Set.of(category.getId()));
        SupportAgent full = agent(21, 5, 5, true, Set.of(category.getId()));
        SupportAgent wrongCategory = agent(22, 0, 5, true, Set.of(99L));

        assertFalse(service.assignTicket(ticket, List.of(offline, full, wrongCategory), now));
        assertEquals(TicketStatus.QUEUED, ticket.getStatus());
        assertNull(ticket.getAgent());
    }

    @Test
    void alreadyAssignedTicketCannotBeAssignedTwice() {
        Ticket ticket = ticket(100, now);
        SupportAgent agent = agent(20, 0, 5, true, Set.of(category.getId()));
        List<SupportAgent> agents = List.of(agent);

        assertTrue(service.assignTicket(ticket, agents, now));
        assertFalse(service.assignTicket(ticket, agents, now.plusSeconds(1)));

        assertEquals(1, agent.getActiveTickets());
        assertSame(agent, ticket.getAgent());
    }

    @Test
    void timeoutClosesAtTwentyFourHoursAndReleasesAgent() {
        Ticket ticket = ticket(100, now);
        SupportAgent agent = agent(20, 0, 5, true, Set.of(category.getId()));
        assertTrue(service.assignTicket(ticket, List.of(agent), now));
        assertTrue(service.applyEvent(ticket, TicketEvent.SUPPORT_RESOLVED, now));
        assertEquals(TicketStatus.WAITING_PLAYER, ticket.getStatus());

        assertFalse(service.closeAfterTimeout(ticket, now.plus(Duration.ofHours(24))
                .minusNanos(1)));
        assertTrue(service.closeAfterTimeout(ticket, now.plus(Duration.ofHours(24))));

        assertEquals(TicketStatus.CLOSED, ticket.getStatus());
        assertEquals(0, agent.getActiveTickets());
    }

    @Test
    void invalidStatusTransitionDoesNotChangeTicket() {
        Ticket ticket = ticket(100, now);

        assertFalse(service.applyEvent(ticket, TicketEvent.SUPPORT_RESOLVED, now));

        assertEquals(TicketStatus.NEW, ticket.getStatus());
        assertNotNull(ticket.getStatusChangedAt());
        assertEquals(now, ticket.getStatusChangedAt());
    }

    private Ticket ticket(long id, Instant createdAt) {
        return new Ticket(id, player, category, "Вопрос по покупке", id + 1000,
                "Нужна помощь с покупкой", createdAt);
    }

    private SupportAgent agent(long id, int active, int maximum, boolean online,
                               Set<Long> categoryIds) {
        return new SupportAgent(id, "Специалист " + id, online, categoryIds,
                active, maximum);
    }
}
