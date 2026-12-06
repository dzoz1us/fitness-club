package ru.mirea.fitness.android;

import org.junit.Test;

import ru.mirea.fitness.android.util.ApplicationStatusFormatter;

import static org.junit.Assert.*;

public class ApplicationStatusFormatterTest {

    @Test
    public void newStatus() {

        assertEquals(
                "Новая",
                ApplicationStatusFormatter.format("NEW")
        );
    }

    @Test
    public void approvedStatus() {

        assertEquals(
                "Одобрена",
                ApplicationStatusFormatter.format("APPROVED")
        );
    }

    @Test
    public void rejectedStatus() {

        assertEquals(
                "Отклонена",
                ApplicationStatusFormatter.format("REJECTED")
        );
    }

    @Test
    public void completedStatus() {

        assertEquals(
                "Завершена",
                ApplicationStatusFormatter.format("COMPLETED")
        );
    }

    @Test
    public void nullStatus() {

        assertEquals(
                "Неизвестный статус",
                ApplicationStatusFormatter.format(null)
        );
    }
}
