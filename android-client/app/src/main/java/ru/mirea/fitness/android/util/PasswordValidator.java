package ru.mirea.fitness.android.util;

import java.nio.charset.StandardCharsets;

public final class PasswordValidator {

    private PasswordValidator() {
    }

    public static boolean isValid(String password) {

        if (password == null || password.isEmpty()) {
            return false;
        }

        int bytes = password.getBytes(
                StandardCharsets.UTF_8
        ).length;

        return password.length() >= 8
                && bytes <= 72;
    }

    public static String validate(String password) {

        if (password == null || password.isEmpty()) {
            return "Пароль не должен быть пустым";
        }

        if (password.length() < 8) {
            return "Минимальная длина пароля — 8 символов";
        }

        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            return "Пароль превышает допустимую длину";
        }

        return null;
    }
}
