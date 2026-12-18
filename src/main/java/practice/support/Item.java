package practice.support;

import java.math.BigDecimal;

public final class Item {
    private final long id;
    private final String name;
    private final BigDecimal costPrice;

    public Item(long id, String name, BigDecimal costPrice) {
        this.id = id;
        this.name = name;
        this.costPrice = costPrice;
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getCostPrice() {
        return costPrice;
    }
}
