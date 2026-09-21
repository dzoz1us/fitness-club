package ru.mirea.fitness.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Client {
    private Long id;
    private String fullName;
    private String email;
    private String phone;
    private LocalDate birthDate;
    private LocalDateTime createdAt;

    public Client() {}

    public Client(Long id, String fullName, String email,
                  String phone, LocalDate birthDate, LocalDateTime createdAt) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.birthDate = birthDate;
        this.createdAt = createdAt;
    }

    public Long getId()                  { return id; }
    public void setId(Long id)           { this.id = id; }
    public String getFullName()          { return fullName; }
    public void setFullName(String v)    { this.fullName = v; }
    public String getEmail()             { return email; }
    public void setEmail(String v)       { this.email = v; }
    public String getPhone()             { return phone; }
    public void setPhone(String v)       { this.phone = v; }
    public LocalDate getBirthDate()      { return birthDate; }
    public void setBirthDate(LocalDate v){ this.birthDate = v; }
    public LocalDateTime getCreatedAt()  { return createdAt; }
    public void setCreatedAt(LocalDateTime v) { this.createdAt = v; }

    @Override
    public String toString() {
        return String.format("#%d | %s | %s | %s | д.р. %s",
                id, fullName, email, phone, birthDate);
    }
}