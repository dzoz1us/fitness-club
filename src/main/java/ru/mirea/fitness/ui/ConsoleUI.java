package ru.mirea.fitness.ui;

import ru.mirea.fitness.exception.BusinessException;
import ru.mirea.fitness.exception.DataAccessException;
import ru.mirea.fitness.exception.EntityNotFoundException;
import ru.mirea.fitness.exception.OperationCancelledException;
import ru.mirea.fitness.model.*;
import ru.mirea.fitness.repository.impl.ApplicationRepositoryJdbc;
import ru.mirea.fitness.repository.impl.ClientRepositoryJdbc;
import ru.mirea.fitness.service.ApplicationService;
import ru.mirea.fitness.service.ClientService;
import ru.mirea.fitness.service.StatisticsService;
import ru.mirea.fitness.util.ExcelExporter;

import java.io.File;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

public class ConsoleUI {
    private static final String CANCEL = "cancel";
    private static final String EXPORT_FILE_NAME = "applications.xlsx";

    private final Scanner scanner = new Scanner(System.in,
        java.nio.charset.Charset.forName("CP866"));
    private final ClientService clientService;
    private final ApplicationService appService;
    private final StatisticsService statisticsService;

    public ConsoleUI() {
        var clientRepo = new ClientRepositoryJdbc();
        var appRepo = new ApplicationRepositoryJdbc();
        this.clientService = new ClientService(clientRepo);
        this.appService = new ApplicationService(appRepo, clientRepo);
        this.statisticsService = new StatisticsService(clientRepo, appRepo);
    }

    public void run() {
        while (true) {
            printMainMenu();
            int choice;
            try {
                choice = readInt("Выберите действие: ");
            } catch (OperationCancelledException e) {
                System.out.println(e.getMessage());
                continue;
            }
            try {
                switch (choice) {
                    case 1 -> clientsMenu();
                    case 2 -> applicationsMenu();
                    case 3 -> searchMenu();
                    case 4 -> filterMenu();
                    case 5 -> sortMenu();
                    case 6 -> showStatistics();
                    case 7 -> exportExcel();
                    case 8 -> showTables();
                    case 0 -> { System.out.println("Выход."); return; }
                    default -> System.out.println("Неверный пункт меню.");
                }
            } catch (OperationCancelledException e) {
                System.out.println(e.getMessage());
            } catch (BusinessException | EntityNotFoundException e) {
                System.out.println("Ошибка: " + e.getMessage());
            } catch (DataAccessException e) {
                System.out.println("Ошибка БД: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("Неожиданная ошибка: " + e.getMessage());
            }
            System.out.println();
        }
    }

    // ============ Главное меню ============
    private void printMainMenu() {
        System.out.println("======================================== ФИТНЕС-КЛУБ ========================================");
        System.out.println("1. Клиенты");
        System.out.println("2. Заявки на абонемент");
        System.out.println("3. Поиск");
        System.out.println("4. Фильтрация");
        System.out.println("5. Сортировка");
        System.out.println("6. Статистика");
        System.out.println("7. Экспорт данных в Excel");
        System.out.println("8. Вывести таблицы базы данных");
        System.out.println("0. Выход");
        System.out.println("(в любом поле введите 'cancel', чтобы отменить операцию)");
    }

    // ============ CRUD клиентов ============
    private void clientsMenu() {
        while (true) {
            System.out.println("----- КЛИЕНТЫ -----");
            System.out.println("1. Список клиентов");
            System.out.println("2. Добавить клиента");
            System.out.println("3. Найти по ID");
            System.out.println("4. Изменить клиента");
            System.out.println("5. Удалить клиента");
            System.out.println("0. Назад");
            int ch;
            try {
                ch = readInt("Выберите действие: ");
            } catch (OperationCancelledException e) {
                System.out.println(e.getMessage());
                continue;
            }
            try {
                switch (ch) {
                    case 1 -> printClients(clientService.findAll());
                    case 2 -> createClient();
                    case 3 -> showClientById();
                    case 4 -> updateClient();
                    case 5 -> deleteClient();
                    case 0 -> { return; }
                    default -> System.out.println("Неверный пункт.");
                }
            } catch (OperationCancelledException e) {
                System.out.println(e.getMessage());
            } catch (BusinessException | EntityNotFoundException e) {
                System.out.println("Ошибка: " + e.getMessage());
            } catch (DataAccessException e) {
                System.out.println("Ошибка БД: " + e.getMessage());
            }
        }
    }

    private void createClient() {
        String fullName = readString("ФИО: ");
        String email = readString("Email: ");
        String phone = readString("Телефон: ");
        LocalDate birth = readDate("Дата рождения (yyyy-MM-dd): ");
        Client c = clientService.create(fullName, email, phone, birth);
        System.out.println("Создан клиент: " + c);
    }

    private void showClientById() {
        Long id = readLong("ID клиента: ");
        System.out.println(clientService.getById(id));
    }

    private void updateClient() {
        Long id = readLong("ID клиента для изменения: ");
        Client existing = clientService.getById(id);
        String fullName = readString("Новое ФИО [" + existing.getFullName() + "]: ");
        if (fullName.isBlank()) fullName = existing.getFullName();
        String email = readString("Новый email [" + existing.getEmail() + "]: ");
        if (email.isBlank()) email = existing.getEmail();
        String phone = readString("Новый телефон [" + existing.getPhone() + "]: ");
        if (phone.isBlank()) phone = existing.getPhone();
        LocalDate birth = readDate("Новая дата рождения [" + existing.getBirthDate() + "]: ");
        if (birth == null) birth = existing.getBirthDate();
        clientService.update(id, fullName, email, phone, birth);
        System.out.println("Клиент обновлён.");
    }

    private void deleteClient() {
        Long id = readLong("ID клиента для удаления: ");
        clientService.delete(id);
        System.out.println("Клиент удалён.");
    }

    private void printClients(List<Client> clients) {
        if (clients.isEmpty()) { System.out.println("Список пуст."); return; }
        clients.forEach(System.out::println);
    }

    // ============ CRUD заявок ============
    private void applicationsMenu() {
        while (true) {
            System.out.println("----- ЗАЯВКИ НА АБОНЕМЕНТ -----");
            System.out.println("1. Список заявок");
            System.out.println("2. Создать заявку");
            System.out.println("3. Найти по ID");
            System.out.println("4. Изменить заявку");
            System.out.println("5. Сменить статус");
            System.out.println("6. Удалить заявку");
            System.out.println("0. Назад");
            int ch;
            try {
                ch = readInt("Выберите действие: ");
            } catch (OperationCancelledException e) {
                System.out.println(e.getMessage());
                continue;
            }
            try {
                switch (ch) {
                    case 1 -> printApplications(appService.findAll());
                    case 2 -> createApplication();
                    case 3 -> System.out.println(appService.getById(readLong("ID заявки: ")));
                    case 4 -> updateApplication();
                    case 5 -> changeStatus();
                    case 6 -> deleteApplication();
                    case 0 -> { return; }
                    default -> System.out.println("Неверный пункт.");
                }
            } catch (OperationCancelledException e) {
                System.out.println(e.getMessage());
            } catch (BusinessException | EntityNotFoundException e) {
                System.out.println("Ошибка: " + e.getMessage());
            } catch (DataAccessException e) {
                System.out.println("Ошибка БД: " + e.getMessage());
            }
        }
    }

    private void createApplication() {
        Long clientId = readLong("ID клиента: ");
        MembershipType type = readEnum(MembershipType.class, "Тип абонемента");
        BigDecimal price = readBigDecimal("Цена: ");
        LocalDate start = readDate("Дата начала (yyyy-MM-dd): ");
        String comment = readString("Комментарий (опционально): ");
        MembershipApplication a = appService.create(clientId, type, price, start, comment);
        System.out.println("Создана заявка: " + a);
    }

    private void updateApplication() {
        Long id = readLong("ID заявки: ");
        MembershipApplication existing = appService.getById(id);
        MembershipType type = readEnum(MembershipType.class,
                "Новый тип [" + existing.getType() + "]");
        if (type == null) type = existing.getType();
        BigDecimal price = readBigDecimal("Новая цена [" + existing.getPrice() + "]: ");
        if (price == null) price = existing.getPrice();
        LocalDate start = readDate("Новая дата начала [" + existing.getStartDate() + "]: ");
        if (start == null) start = existing.getStartDate();
        String comment = readString("Новый комментарий [" +
                (existing.getComment() == null ? "" : existing.getComment()) + "]: ");
        if (comment.isBlank()) comment = existing.getComment();
        appService.update(id, type, price, start, comment);
        System.out.println("Заявка обновлена.");
    }

    private void changeStatus() {
        Long id = readLong("ID заявки: ");
        ApplicationStatus status = readEnum(ApplicationStatus.class, "Новый статус");
        appService.changeStatus(id, status);
        System.out.println("Статус изменён.");
    }

    private void deleteApplication() {
        Long id = readLong("ID заявки для удаления: ");
        appService.delete(id);
        System.out.println("Заявка удалена.");
    }

    private void printApplications(List<MembershipApplication> apps) {
        if (apps.isEmpty()) { System.out.println("Список пуст."); return; }
        apps.forEach(System.out::println);
    }

    // ============ Поиск ============
    private void searchMenu() {
        while (true) {
            System.out.println("----- ПОИСК -----");
            System.out.println("1. Клиенты по ФИО");
            System.out.println("2. Клиенты по email");
            System.out.println("3. Заявки по ФИО клиента");
            System.out.println("0. Назад");
            int ch;
            try {
                ch = readInt("Выберите действие: ");
            } catch (OperationCancelledException e) {
                System.out.println(e.getMessage());
                continue;
            }
            try {
                switch (ch) {
                    case 1 -> printClients(clientService.searchByName(readString("Запрос: ")));
                    case 2 -> printClients(clientService.searchByEmail(readString("Запрос: ")));
                    case 3 -> printApplications(appService.searchByClientName(readString("Запрос: ")));
                    case 0 -> { return; }
                    default -> System.out.println("Неверный пункт.");
                }
            } catch (OperationCancelledException e) {
                System.out.println(e.getMessage());
            } catch (DataAccessException e) {
                System.out.println("Ошибка БД: " + e.getMessage());
            }
        }
    }

    // ============ Фильтрация ============
    private void filterMenu() {
        while (true) {
            System.out.println("----- ФИЛЬТРАЦИЯ -----");
            System.out.println("1. Заявки по статусу");
            System.out.println("2. Заявки по типу абонемента");
            System.out.println("0. Назад");
            int ch;
            try {
                ch = readInt("Выберите действие: ");
            } catch (OperationCancelledException e) {
                System.out.println(e.getMessage());
                continue;
            }
            try {
                switch (ch) {
                    case 1 -> {
                        ApplicationStatus s = readEnum(ApplicationStatus.class, "Статус");
                        printApplications(appService.filterByStatus(s));
                    }
                    case 2 -> {
                        MembershipType t = readEnum(MembershipType.class, "Тип");
                        printApplications(appService.filterByType(t));
                    }
                    case 0 -> { return; }
                    default -> System.out.println("Неверный пункт.");
                }
            } catch (OperationCancelledException e) {
                System.out.println(e.getMessage());
            } catch (DataAccessException e) {
                System.out.println("Ошибка БД: " + e.getMessage());
            }
        }
    }

    // ============ Сортировка ============
    private void sortMenu() {
        while (true) {
            System.out.println("----- СОРТИРОВКА ЗАЯВОК -----");
            System.out.println("1. По дате создания (возр.)");
            System.out.println("2. По дате создания (убыв.)");
            System.out.println("3. По цене (возр.)");
            System.out.println("4. По цене (убыв.)");
            System.out.println("0. Назад");
            int ch;
            try {
                ch = readInt("Выберите действие: ");
            } catch (OperationCancelledException e) {
                System.out.println(e.getMessage());
                continue;
            }
            try {
                switch (ch) {
                    case 1 -> printApplications(appService.sortByCreatedAt(true));
                    case 2 -> printApplications(appService.sortByCreatedAt(false));
                    case 3 -> printApplications(appService.sortByPrice(true));
                    case 4 -> printApplications(appService.sortByPrice(false));
                    case 0 -> { return; }
                    default -> System.out.println("Неверный пункт.");
                }
            } catch (DataAccessException e) {
                System.out.println("Ошибка БД: " + e.getMessage());
            }
        }
    }

    // ============ Статистика ============
    private void showStatistics() {
        System.out.println("----- СТАТИСТИКА -----");
        statisticsService.collect()
                .forEach((k, v) -> System.out.printf("%-35s : %s%n", k, v));
    }

    // ============ Экспорт ============
    private void exportExcel() {
        try {
            // Файл кладём в текущую рабочую папку (корень проекта fitness-club)
            File target = new File(EXPORT_FILE_NAME);
            ExcelExporter.exportApplications(appService.findAll(), target.getAbsolutePath());
            System.out.println("Экспортировано: " + target.getAbsolutePath());
        } catch (Exception e) {
            System.out.println("Ошибка экспорта: " + e.getMessage());
        }
    }

    // ============ "Вывести таблицы БД" ============
    private void showTables() {
        System.out.println("----- CLIENTS -----");
        printClients(clientService.findAll());
        System.out.println("----- MEMBERSHIP_APPLICATIONS -----");
        printApplications(appService.findAll());
    }

    // ============ Утилиты ввода ============
    private String readString(String prompt) {
        System.out.print(prompt);
        String s = scanner.nextLine();
        if (s.trim().equalsIgnoreCase(CANCEL)) {
            throw new OperationCancelledException("Операция отменена пользователем.");
        }
        return s;
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = scanner.nextLine().trim();
            if (s.equalsIgnoreCase(CANCEL)) {
                throw new OperationCancelledException("Операция отменена пользователем.");
            }
            try { return Integer.parseInt(s); }
            catch (NumberFormatException e) {
                System.out.println("Ошибка: нужно целое число (или 'cancel' для отмены).");
            }
        }
    }

    private Long readLong(String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = scanner.nextLine().trim();
            if (s.equalsIgnoreCase(CANCEL)) {
                throw new OperationCancelledException("Операция отменена пользователем.");
            }
            try { return Long.parseLong(s); }
            catch (NumberFormatException e) {
                System.out.println("Ошибка: ID должен быть целым числом (или 'cancel' для отмены).");
            }
        }
    }

    private BigDecimal readBigDecimal(String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = scanner.nextLine().trim();
            if (s.equalsIgnoreCase(CANCEL)) {
                throw new OperationCancelledException("Операция отменена пользователем.");
            }
            if (s.isBlank()) return null;
            try { return new BigDecimal(s.replace(',', '.')); }
            catch (NumberFormatException e) {
                System.out.println("Ошибка: нужно число (или 'cancel' для отмены).");
            }
        }
    }

    private LocalDate readDate(String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = scanner.nextLine().trim();
            if (s.equalsIgnoreCase(CANCEL)) {
                throw new OperationCancelledException("Операция отменена пользователем.");
            }
            if (s.isBlank()) return null;
            try { return LocalDate.parse(s); }
            catch (Exception e) {
                System.out.println("Ошибка: формат даты yyyy-MM-dd (или 'cancel' для отмены).");
            }
        }
    }

    private <E extends Enum<E>> E readEnum(Class<E> clazz, String prompt) {
        while (true) {
            System.out.println(prompt + " (или 'cancel' для отмены):");
            E[] values = clazz.getEnumConstants();
            for (int i = 0; i < values.length; i++) {
                System.out.printf("  %d. %s%n", i + 1, values[i]);
            }
            int idx = readInt("Номер: ");
            if (idx >= 1 && idx <= values.length) return values[idx - 1];
            System.out.println("Неверный номер.");
        }
    }
}