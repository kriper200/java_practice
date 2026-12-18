package practice.support;

import java.math.BigDecimal;
import java.time.Instant;

public final class Transaction {
    private final long id;
    private final Player player;
    private final Item item;
    private final int quantity;
    private final BigDecimal amount;
    private final PaymentStatus paymentStatus;
    private final Instant createdAt;

    public Transaction(long id, Player player, Item item, int quantity,
                       PaymentStatus paymentStatus, Instant createdAt) {
        this.id = id;
        this.player = player;
        this.item = item;
        this.quantity = quantity;
        this.amount = item.getCostPrice().multiply(BigDecimal.valueOf(quantity));
        this.paymentStatus = paymentStatus;
        this.createdAt = createdAt;
    }

    public long getId() {
        return id;
    }

    public Player getPlayer() {
        return player;
    }

    public Item getItem() {
        return item;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public PaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
