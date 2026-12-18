package practice.support;

import java.time.Instant;

public final class Player extends User {
    private final String nickname;
    private final String email;
    private final String accountStatus;
    private final Instant createdAt;

    public Player(long id, String nickname, String email,
                  String accountStatus, Instant createdAt) {
        super(id, nickname);
        this.nickname = nickname;
        this.email = email;
        this.accountStatus = accountStatus;
        this.createdAt = createdAt;
    }

    public String getNickname() {
        return nickname;
    }

    public String getEmail() {
        return email;
    }

    public String getAccountStatus() {
        return accountStatus;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
