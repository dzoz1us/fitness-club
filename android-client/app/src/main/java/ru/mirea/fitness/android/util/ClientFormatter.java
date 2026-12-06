package ru.mirea.fitness.android.util;

public final class ClientFormatter {

    private ClientFormatter() {
    }

    public static String formatStatus(String status) {

        if (status == null) {
            return "Неизвестен";
        }

        switch (status.toUpperCase()) {

            case "ACTIVE":
                return "Активен";

            default:
                return status;
        }
    }

    public static String formatArchived(Boolean archived) {

        return Boolean.TRUE.equals(archived)
                ? "В архиве"
                : "Активен";
    }
}
