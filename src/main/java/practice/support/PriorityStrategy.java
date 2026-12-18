package practice.support;

import java.time.Instant;

public interface PriorityStrategy {
    double calculate(Category category, Instant createdAt, Instant now);
}
