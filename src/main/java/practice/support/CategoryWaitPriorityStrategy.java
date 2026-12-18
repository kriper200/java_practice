package practice.support;

import java.time.Duration;
import java.time.Instant;

public final class CategoryWaitPriorityStrategy implements PriorityStrategy {
    @Override
    public double calculate(Category category, Instant createdAt, Instant now) {
        double waitingMinutes = Math.max(
                0,
                Duration.between(createdAt, now).toSeconds() / 60.0
        );
        double waitingFactor = Math.min(waitingMinutes / 30.0, 10.0);
        return category.getPriorityWeight() * waitingFactor;
    }
}
