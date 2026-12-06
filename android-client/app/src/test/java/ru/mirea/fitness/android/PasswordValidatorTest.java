package ru.mirea.fitness.android;

import org.junit.Test;

import ru.mirea.fitness.android.util.PasswordValidator;

import static org.junit.Assert.*;

public class PasswordValidatorTest {

    @Test
    public void validPassword() {

        assertTrue(
                PasswordValidator.isValid("Strong123")
        );
    }

    @Test
    public void passwordTooShort() {

        assertFalse(
                PasswordValidator.isValid("12345")
        );
    }

    @Test
    public void emptyPassword() {

        assertFalse(
                PasswordValidator.isValid("")
        );
    }

    @Test
    public void nullPassword() {

        assertFalse(
                PasswordValidator.isValid(null)
        );
    }

    @Test
    public void passwordTooLongInUtf8() {

        assertFalse(
                PasswordValidator.isValid(
                        "А".repeat(37)
                )
        );
    }
}
