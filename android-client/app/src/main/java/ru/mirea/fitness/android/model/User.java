package ru.mirea.fitness.android.model;

public class User {

    private Long id;
    private String username;
    private String email;
    private String role;
    private boolean enabled;
    private String createdAt;
    private String updatedAt;

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public String getRole() {
        return role;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public String getCreatedAt() {
        return createdAt;
    }
}
