package ru.mirea.fitness.android.model;

public class MembershipType {

    private Long id;
    private String name;
    private String description;
    private Integer durationMonths;
    private Boolean active;

    public Long getId() {
        return id;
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

    @Override
    public String toString() {
        return name;
    }
}
