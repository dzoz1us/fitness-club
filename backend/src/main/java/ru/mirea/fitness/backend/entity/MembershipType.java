package ru.mirea.fitness.backend.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "membership_types")
public class MembershipType {

    @Id
    @Column(name = "code", nullable = false, length = 30)
    private String code;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "description")
    private String description;

    @Column(name = "duration_months")
    private Integer durationMonths;

    @Column(name = "is_active", nullable = false)
    private Boolean active;

    protected MembershipType() {
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public Integer getDurationMonths() {
        return durationMonths;
    }

    public Boolean getActive() {
        return active;
    }
}
