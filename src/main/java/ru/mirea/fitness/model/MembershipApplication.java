package ru.mirea.fitness.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class MembershipApplication {
    private Long id;
    private Long clientId;
    private String clientName;      // подтягиваем JOIN-ом для удобного вывода
    private MembershipType type;
    private ApplicationStatus status;
    private BigDecimal price;
    private LocalDate startDate;
    private LocalDateTime createdAt;
    private String comment;

    public MembershipApplication() {}

    public Long getId()                       { return id; }
    public void setId(Long id)                { this.id = id; }
    public Long getClientId()                 { return clientId; }
    public void setClientId(Long v)           { this.clientId = v; }
    public String getClientName()             { return clientName; }
    public void setClientName(String v)       { this.clientName = v; }
    public MembershipType getType()           { return type; }
    public void setType(MembershipType v)     { this.type = v; }
    public ApplicationStatus getStatus()      { return status; }
    public void setStatus(ApplicationStatus v){ this.status = v; }
    public BigDecimal getPrice()              { return price; }
    public void setPrice(BigDecimal v)        { this.price = v; }
    public LocalDate getStartDate()           { return startDate; }
    public void setStartDate(LocalDate v)     { this.startDate = v; }
    public LocalDateTime getCreatedAt()       { return createdAt; }
    public void setCreatedAt(LocalDateTime v) { this.createdAt = v; }
    public String getComment()                { return comment; }
    public void setComment(String v)          { this.comment = v; }

    @Override
    public String toString() {
        return String.format("#%d | клиент #%d %s | %s | %s | %.2f руб | старт %s | %s",
                id, clientId, clientName == null ? "" : "(" + clientName + ")",
                type == null ? "?" : type.getTitle(),
                status == null ? "?" : status.getTitle(),
                price == null ? BigDecimal.ZERO : price,
                startDate,
                comment == null ? "" : comment);
    }
}