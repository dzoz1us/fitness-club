package ru.mirea.fitness.model;

public enum MembershipType {
    MONTHLY("Месячный", 30),
    QUARTERLY("Квартальный", 90),
    YEARLY("Годовой", 365),
    SINGLE_VISIT("Разовое посещение", 1);

    private final String title;
    private final int days;

    MembershipType(String title, int days) {
        this.title = title;
        this.days = days;
    }

    public String getTitle() { return title; }
    public int getDays()     { return days; }
}