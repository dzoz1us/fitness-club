package ru.mirea.fitness.android;

import org.junit.Test;

import ru.mirea.fitness.android.util.ClientFormatter;

import static org.junit.Assert.*;

public class ClientFormatterTest {

    @Test
    public void activeClientStatus() {

        assertEquals(
                "Активен",
                ClientFormatter.formatStatus("ACTIVE")
        );
    }

    @Test
    public void unknownStatus() {

        assertEquals(
                "BLOCKED",
                ClientFormatter.formatStatus("BLOCKED")
        );
    }

    @Test
    public void nullStatus() {

        assertEquals(
                "Неизвестен",
                ClientFormatter.formatStatus(null)
        );
    }

    @Test
    public void archivedClient() {

        assertEquals(
                "В архиве",
                ClientFormatter.formatArchived(true)
        );
    }
}
