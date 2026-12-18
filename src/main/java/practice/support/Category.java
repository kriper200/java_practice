package practice.support;

public final class Category {
    private final long id;
    private final String name;
    private final double priorityWeight;

    public Category(long id, String name, double priorityWeight) {
        this.id = id;
        this.name = name;
        this.priorityWeight = priorityWeight;
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getPriorityWeight() {
        return priorityWeight;
    }
}
