package ru.mirea.fitness.model;

public enum ApplicationStatus {
    NEW("Новая"),
    APPROVED("Одобрена"),
    REJECTED("Отклонена"),
    CANCELLED("Отменена"),
    COMPLETED("Завершена");

    private final String title;

    ApplicationStatus(String title) {
        this.title = title;
    }

    public String getTitle() {
        return title;
    }

    /** Разрешён ли переход в другой статус. */
    public boolean canTransitionTo(ApplicationStatus next) {
        return switch (this) {
            case NEW      -> next == APPROVED || next == REJECTED || next == CANCELLED;
            case APPROVED -> next == COMPLETED || next == CANCELLED;
            case REJECTED, COMPLETED, CANCELLED -> false;
        };
    }
}