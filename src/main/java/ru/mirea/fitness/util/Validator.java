package ru.mirea.fitness.util;

import ru.mirea.fitness.exception.BusinessException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Period;
import java.util.regex.Pattern;

public final class Validator {

    private Validator() {}

    // \\p{L} = любая буква Unicode (не зависит от кодировки исходника)
    private static final Pattern EMAIL = Pattern.compile(
            "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern NAME_PART = Pattern.compile(
            "^[\\p{L}][\\p{L}\\-]{1,49}$");
    private static final Pattern PHONE = Pattern.compile(
            "^\\+?[0-9\\s\\-()]{10,25}$");

    private static final int MIN_AGE = 14;
    private static final int MAX_AGE = 100;
    private static final BigDecimal MAX_PRICE = new BigDecimal("1000000");

    public static void validateFullName(String fullName) {
        if (fullName == null || fullName.isBlank()) {
            throw new BusinessException("ФИО обязательно для заполнения");
        }
        String trimmed = fullName.trim();
        if (trimmed.length() < 5) {
            throw new BusinessException("ФИО слишком короткое: введено '" + trimmed
                    + "', длина " + trimmed.length() + " (минимум 5)");
        }
        if (trimmed.length() > 150) {
            throw new BusinessException("ФИО слишком длинное (максимум 150 символов)");
        }
        String[] parts = trimmed.split("\\s+");
        if (parts.length < 2) {
            throw new BusinessException(
                    "ФИО должно содержать минимум имя и фамилию через пробел");
        }
        for (String part : parts) {
            if (!NAME_PART.matcher(part).matches()) {
                throw new BusinessException("Некорректная часть ФИО: \"" + part
                        + "\" (допускаются только буквы и дефис)");
            }
        }
    }

    public static void validateEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new BusinessException("Email обязателен для заполнения");
        }
        String trimmed = email.trim();
        if (trimmed.length() > 150) {
            throw new BusinessException("Email слишком длинный (максимум 150 символов)");
        }
        if (!EMAIL.matcher(trimmed).matches()) {
            throw new BusinessException("Некорректный email. Ожидается формат: user@example.com");
        }
    }

    public static void validatePhone(String phone) {
        if (phone == null || phone.isBlank()) {
            throw new BusinessException("Телефон обязателен для заполнения");
        }
        String trimmed = phone.trim();
        if (!PHONE.matcher(trimmed).matches()) {
            throw new BusinessException(
                    "Некорректный телефон. Пример: +7 900 123-45-67");
        }
        long digits = trimmed.chars().filter(Character::isDigit).count();
        if (digits < 10 || digits > 15) {
            throw new BusinessException(
                    "Телефон должен содержать от 10 до 15 цифр (введено: " + digits + ")");
        }
    }

    public static void validateBirthDate(LocalDate birthDate) {
        if (birthDate == null) {
            throw new BusinessException("Дата рождения обязательна");
        }
        LocalDate today = LocalDate.now();
        if (birthDate.isAfter(today)) {
            throw new BusinessException("Дата рождения не может быть в будущем");
        }
        int age = Period.between(birthDate, today).getYears();
        if (age < MIN_AGE) {
            throw new BusinessException("Клиент должен быть старше " + MIN_AGE
                    + " лет (текущий возраст: " + age + ")");
        }
        if (age > MAX_AGE) {
            throw new BusinessException("Возраст больше " + MAX_AGE + " лет");
        }
    }

    public static void validatePrice(BigDecimal price) {
        if (price == null) {
            throw new BusinessException("Цена обязательна");
        }
        if (price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("Цена должна быть больше 0");
        }
        if (price.compareTo(MAX_PRICE) > 0) {
            throw new BusinessException("Цена слишком большая (максимум " + MAX_PRICE + ")");
        }
    }

    public static void validateStartDate(LocalDate startDate) {
        if (startDate == null) {
            throw new BusinessException("Дата начала обязательна");
        }
        LocalDate today = LocalDate.now();
        if (startDate.isBefore(today)) {
            throw new BusinessException("Дата начала не может быть в прошлом");
        }
        if (startDate.isAfter(today.plusYears(1))) {
            throw new BusinessException("Дата начала не может быть позже чем через год");
        }
    }

    public static void validateComment(String comment) {
        if (comment != null && comment.length() > 500) {
            throw new BusinessException("Комментарий слишком длинный (максимум 500 символов)");
        }
    }
}