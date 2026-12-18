package practice.support;

public abstract class User {
    private final long id;
    private final String fullName;

    protected User(long id, String fullName) {
        this.id = id;
        this.fullName = fullName;
    }

    public long getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }
}
