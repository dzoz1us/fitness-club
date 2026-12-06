package ru.mirea.fitness.android.util;

public final class ApplicationStatusFormatter {

    private ApplicationStatusFormatter() {
    }

    public static String format(String status) {

        if (status == null) {
            return "Неизвестный статус";
        }

        switch (status.toUpperCase()) {

            case "NEW":
                return "Новая";

            case "APPROVED":
                return "Одобрена";

            case "REJECTED":
                return "Отклонена";

            case "CANCELLED":
                return "Отменена";

            case "COMPLETED":
                return "Завершена";

            default:
                return status;
        }
    }
}
