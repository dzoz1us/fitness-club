# Фитнес-клуб - консольная ИС

## Требования
- JDK 17+
- Maven 3.8+
- PostgreSQL 14+

## Установка БД
1. Запустить PostgreSQL.
2. В psql выполнить:
   '''sql
   CREATE DATABASE fitness_club;
   \c fitness_club
   \i sql/schema.sql
   '''

## Настройка подключения
По умолчанию: `jdbc:postgresql://localhost:5432/fitness_club`, `postgres/postgres`.
Можно переопределить переменными среды: `DB_URL`, `DB_USER`, `DB_PASSWORD`.

## Запуск
```bash
mvn clean package
mvn exec:java -Dexec.mainClass="ru.mirea.fitness.Main"
```
Либо запустить `Main.java` из IDE.

## Экспорт
Пункт меню «7. Экспорт данных в Excel» создаст `.xlsx`-файл с заявками.