package practice.support;

import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.Set;

public class Main {
    private static final Scanner SCANNER = new Scanner(System.in);
    private static final List<Player> PLAYERS = new ArrayList<>();
    private static final List<SupportAgent> AGENTS = new ArrayList<>();
    private static final List<Category> CATEGORIES = new ArrayList<>();
    private static final List<Ticket> TICKETS = new ArrayList<>();

    private static long nextTicketId = 1;
    private static long nextMessageId = 1;

    private static final TicketService TICKET_SERVICE =
            new TicketService(new CategoryWaitPriorityStrategy());

    private Main() {
    }

    public static void main(String[] args) {
        initializeDemoData();
        System.out.println("Демонстрационная система поддержки игроков");

        while (true) {
            closeExpiredTickets();
            System.out.println("\nВыберите роль:");
            System.out.println("1. Игрок");
            System.out.println("2. Сотрудник поддержки");
            System.out.println("0. Выход");

            switch (readChoice("Ваш выбор: ", 0, 2)) {
                case 1 -> playerLogin();
                case 2 -> agentLogin();
                case 0 -> {
                    System.out.println("Работа программы завершена.");
                    return;
                }
                default -> throw new IllegalStateException("Неизвестный пункт меню");
            }
        }
    }

    private static void initializeDemoData() {
        Instant createdAt = Instant.now();
        PLAYERS.add(new Player(1, "PlayerOne", "player1@example.com",
                "ACTIVE", createdAt));
        PLAYERS.add(new Player(2, "PlayerTwo", "player2@example.com",
                "ACTIVE", createdAt));

        CATEGORIES.add(new Category(1, "Проблема с покупкой", 2.0));
        CATEGORIES.add(new Category(2, "Проблема с аккаунтом", 3.0));
        CATEGORIES.add(new Category(3, "Техническая проблема", 1.5));

        AGENTS.add(new SupportAgent(1, "Алексей Иванов", true,
                Set.of(1L, 3L), 0, 5));
        AGENTS.add(new SupportAgent(2, "Мария Петрова", true,
                Set.of(1L, 2L), 0, 5));
    }

    private static void playerLogin() {
        Player player = choosePlayer();
        if (player == null) {
            return;
        }

        boolean loggedIn = true;
        while (loggedIn) {
            closeExpiredTickets();
            System.out.println("\nИгрок: " + player.getNickname());
            System.out.println("1. Посмотреть категории");
            System.out.println("2. Создать обращение");
            System.out.println("3. Посмотреть мои обращения");
            System.out.println("4. Открыть обращение и переписку");
            System.out.println("5. Ответить в обращении");
            System.out.println("0. Выйти из роли игрока");

            switch (readChoice("Ваш выбор: ", 0, 5)) {
                case 1 -> showCategories();
                case 2 -> createTicket(player);
                case 3 -> showPlayerTickets(player);
                case 4 -> showTicketForPlayer(player);
                case 5 -> playerReply(player);
                case 0 -> loggedIn = false;
                default -> throw new IllegalStateException("Неизвестный пункт меню");
            }
        }
    }

    private static void agentLogin() {
        SupportAgent agent = chooseAgent();
        if (agent == null) {
            return;
        }

        boolean loggedIn = true;
        while (loggedIn) {
            closeExpiredTickets();
            System.out.printf("\nСотрудник: %s (активных обращений: %d из %d)%n",
                    agent.getFullName(), agent.getActiveTickets(), agent.getMaxTickets());
            System.out.println("1. Посмотреть поддерживаемые категории");
            System.out.println("2. Посмотреть очередь обращений");
            System.out.println("3. Посмотреть назначенные мне обращения");
            System.out.println("4. Открыть обращение и переписку");
            System.out.println("5. Ответить на обращение");
            System.out.println("0. Выйти из роли сотрудника");

            switch (readChoice("Ваш выбор: ", 0, 5)) {
                case 1 -> showAgentCategories(agent);
                case 2 -> showQueueForAgent(agent);
                case 3 -> showAgentTickets(agent);
                case 4 -> showTicketForAgent(agent);
                case 5 -> agentReply(agent);
                case 0 -> loggedIn = false;
                default -> throw new IllegalStateException("Неизвестный пункт меню");
            }
        }
    }

    private static Player choosePlayer() {
        System.out.println("\nВыберите игрока:");
        for (int i = 0; i < PLAYERS.size(); i++) {
            System.out.printf("%d. %s%n", i + 1, PLAYERS.get(i).getNickname());
        }
        System.out.println("0. Назад");
        int choice = readChoice("Ваш выбор: ", 0, PLAYERS.size());
        return choice == 0 ? null : PLAYERS.get(choice - 1);
    }

    private static SupportAgent chooseAgent() {
        System.out.println("\nВыберите сотрудника поддержки:");
        for (int i = 0; i < AGENTS.size(); i++) {
            SupportAgent agent = AGENTS.get(i);
            System.out.printf("%d. %s%n", i + 1, agent.getFullName());
        }
        System.out.println("0. Назад");
        int choice = readChoice("Ваш выбор: ", 0, AGENTS.size());
        return choice == 0 ? null : AGENTS.get(choice - 1);
    }

    private static void showCategories() {
        System.out.println("\nКатегории обращений:");
        for (Category category : CATEGORIES) {
            System.out.printf("%d. %s (вес приоритета %.1f)%n",
                    category.getId(), category.getName(), category.getPriorityWeight());
        }
    }

    private static void showAgentCategories(SupportAgent agent) {
        System.out.println("\nКатегории, с которыми работает сотрудник:");
        boolean found = false;
        for (Category category : CATEGORIES) {
            if (agent.canAccept(category.getId())) {
                System.out.println("- " + category.getName());
                found = true;
            }
        }
        if (!found) {
            System.out.println("Сейчас нет доступных категорий.");
        }
    }

    private static void createTicket(Player player) {
        showCategories();
        Category category = chooseCategory();
        if (category == null) {
            return;
        }

        String subject = readText("Тема обращения: ");
        String message = readText("Опишите проблему: ");
        Instant now = Instant.now();
        Ticket ticket = new Ticket(nextTicketId++, player, category, subject,
                nextMessageId++, message, now);
        TICKETS.add(ticket);

        boolean assigned = TICKET_SERVICE.assignTicket(ticket, AGENTS, now);
        System.out.printf("Обращение #%d создано. Категория: %s. Статус: %s.%n",
                ticket.getId(), category.getName(), ticket.getStatus());
        if (assigned) {
            System.out.println("Назначен сотрудник: " + ticket.getAgent().getFullName());
        } else {
            System.out.println("Сейчас нет подходящего свободного сотрудника; обращение добавлено в очередь.");
        }
    }

    private static Category chooseCategory() {
        System.out.println("Введите номер категории или 0 для отмены:");
        int choice = readChoice("Категория: ", 0, CATEGORIES.size());
        return choice == 0 ? null : CATEGORIES.get(choice - 1);
    }

    private static void showPlayerTickets(Player player) {
        List<Ticket> tickets = ticketsForPlayer(player);
        if (tickets.isEmpty()) {
            System.out.println("У игрока пока нет обращений.");
            return;
        }
        tickets.forEach(Main::printTicketSummary);
    }

    private static void showAgentTickets(SupportAgent agent) {
        List<Ticket> tickets = TICKETS.stream()
                .filter(ticket -> ticket.getAgent() == agent)
                .toList();
        if (tickets.isEmpty()) {
            System.out.println("На сотрудника пока не назначено обращений.");
            return;
        }
        tickets.forEach(Main::printTicketSummary);
    }

    private static void showQueueForAgent(SupportAgent agent) {
        List<Ticket> queue = TICKET_SERVICE.prioritizeTickets(
                TICKETS.stream()
                        .filter(ticket -> ticket.getStatus() == TicketStatus.NEW
                                || ticket.getStatus() == TicketStatus.QUEUED)
                        .toList(),
                Instant.now());
        if (queue.isEmpty()) {
            System.out.println("Очередь пуста.");
            return;
        }

        for (Ticket ticket : queue) {
            printTicketSummary(ticket);
            if (agent.canAccept(ticket.getCategory().getId())) {
                System.out.println("  Чтобы взять обращение, выберите пункт «Ответить на обращение» и укажите его номер.");
            }
        }
    }

    private static void showTicketForPlayer(Player player) {
        Ticket ticket = findTicketForPlayer(player);
        if (ticket != null) {
            printConversation(ticket);
        }
    }

    private static void showTicketForAgent(SupportAgent agent) {
        Ticket ticket = findTicketById();
        if (ticket == null) {
            return;
        }
        if (ticket.getAgent() != agent && ticket.getStatus() != TicketStatus.NEW
                && ticket.getStatus() != TicketStatus.QUEUED) {
            System.out.println("Это обращение назначено другому сотруднику.");
            return;
        }
        printConversation(ticket);
    }

    private static void playerReply(Player player) {
        Ticket ticket = findTicketForPlayer(player);
        if (ticket == null) {
            return;
        }
        if (ticket.getStatus() == TicketStatus.CLOSED) {
            System.out.println("Закрытое обращение нельзя продолжить.");
            return;
        }

        String text = readText("Сообщение: ");
        Instant now = Instant.now();
        ticket.addPlayerMessage(nextMessageId++, text, now);
        if (ticket.getStatus() == TicketStatus.WAITING_PLAYER) {
            TICKET_SERVICE.applyEvent(ticket, TicketEvent.PLAYER_REPLY, now);
        }
        System.out.println("Сообщение добавлено.");
    }

    private static void agentReply(SupportAgent agent) {
        Ticket ticket = findTicketById();
        if (ticket == null) {
            return;
        }

        if (ticket.getStatus() == TicketStatus.NEW || ticket.getStatus() == TicketStatus.QUEUED) {
            boolean assigned = TICKET_SERVICE.assignTicket(ticket, List.of(agent), Instant.now());
            if (!assigned) {
                System.out.println("Сотрудник не может принять это обращение: проверьте категорию и лимит.");
                return;
            }
            System.out.println("Обращение назначено сотруднику " + agent.getFullName() + ".");
        }

        if (ticket.getAgent() != agent) {
            System.out.println("Это обращение назначено другому сотруднику.");
            return;
        }
        if (ticket.getStatus() != TicketStatus.IN_PROGRESS) {
            System.out.println("Сейчас на это обращение нельзя ответить. Текущий статус: "
                    + ticket.getStatus());
            return;
        }

        String text = readText("Ответ игроку: ");
        Instant now = Instant.now();
        ticket.addAgentMessage(nextMessageId++, text, now);
        TICKET_SERVICE.applyEvent(ticket, TicketEvent.SUPPORT_RESOLVED, now);
        System.out.println("Ответ отправлен. Тикет ожидает ответа игрока.");
    }

    private static Ticket findTicketForPlayer(Player player) {
        List<Ticket> tickets = ticketsForPlayer(player);
        if (tickets.isEmpty()) {
            System.out.println("Обращений не найдено.");
            return null;
        }
        tickets.forEach(Main::printTicketSummary);
        long id = readLong("Введите номер обращения (0 — отмена): ");
        if (id == 0) {
            return null;
        }
        return tickets.stream().filter(ticket -> ticket.getId() == id).findFirst()
                .orElseGet(() -> {
                    System.out.println("Обращение с таким номером не найдено.");
                    return null;
                });
    }

    private static Ticket findTicketById() {
        if (TICKETS.isEmpty()) {
            System.out.println("Обращений пока нет.");
            return null;
        }
        long id = readLong("Введите номер обращения (0 — отмена): ");
        if (id == 0) {
            return null;
        }
        return TICKETS.stream().filter(ticket -> ticket.getId() == id).findFirst()
                .orElseGet(() -> {
                    System.out.println("Обращение с таким номером не найдено.");
                    return null;
                });
    }

    private static List<Ticket> ticketsForPlayer(Player player) {
        return TICKETS.stream()
                .filter(ticket -> ticket.getPlayer() == player)
                .toList();
    }

    private static void printTicketSummary(Ticket ticket) {
        if (ticket.getStatus() != TicketStatus.CLOSED) {
            TICKET_SERVICE.prioritizeTickets(List.of(ticket), Instant.now());
        }
        String agentName = ticket.getAgent() == null
                ? "не назначен" : ticket.getAgent().getFullName();
        System.out.printf("#%d | %s | %s | приоритет %.2f | игрок %s | сотрудник %s%n",
                ticket.getId(), ticket.getCategory().getName(), ticket.getStatus(),
                ticket.getPriorityScore(), ticket.getPlayer().getNickname(), agentName);
        System.out.println("  Тема: " + ticket.getDescription());
    }

    private static void printConversation(Ticket ticket) {
        printTicketSummary(ticket);
        System.out.println("Переписка:");
        for (TicketMessage message : ticket.getMessages()) {
            String sender = message.getSender().getFullName();
            String time = DateTimeFormatter.ISO_LOCAL_DATE_TIME
                    .withZone(java.time.ZoneId.systemDefault())
                    .format(message.getCreatedAt());
            System.out.printf("[%s] %s (%s): %s%n",
                    time, sender, message.getSenderType(), message.getText());
        }
    }

    private static void closeExpiredTickets() {
        int closed = TICKET_SERVICE.closeExpiredTickets(TICKETS, Instant.now());
        if (closed > 0) {
            System.out.printf("Автоматически закрыто обращений по тайм-ауту: %d%n", closed);
        }
    }

    private static String readText(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = SCANNER.nextLine().trim();
            if (!value.isEmpty()) {
                return value;
            }
            System.out.println("Поле не должно быть пустым.");
        }
    }

    private static int readChoice(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String value = SCANNER.nextLine().trim();
            try {
                int choice = Integer.parseInt(value);
                if (choice >= min && choice <= max) {
                    return choice;
                }
            } catch (NumberFormatException ignored) {
                // Повторный запрос выводится ниже.
            }
            System.out.printf("Введите число от %d до %d.%n", min, max);
        }
    }

    private static long readLong(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = SCANNER.nextLine().trim();
            try {
                long result = Long.parseLong(value);
                if (result >= 0) {
                    return result;
                }
            } catch (NumberFormatException ignored) {
                // Повторный запрос выводится ниже.
            }
            System.out.println("Введите неотрицательный номер обращения.");
        }
    }
}
