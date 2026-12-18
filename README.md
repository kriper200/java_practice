# Система поддержки игроков

Учебный проект на Java 17. В нём описаны игроки, тикеты, сообщения, категории, сотрудники поддержки и алгоритмы обработки обращений.

## Что добавлено на пятом этапе

- PostgreSQL как СУБД для физической модели данных.
- SQL-миграция Flyway: `src/main/resources/db/migration/V1__create_initial_schema.sql`.
- Автоматические тесты бизнес-логики на JUnit 6.
- Тестовые сценарии и описание найденной ошибки: `docs/test-scenarios.md`.
- Локальный запуск PostgreSQL через Docker Compose.

Сейчас Java-классы выполняют алгоритмы в памяти. Схема PostgreSQL уже подготовлена и может создаваться миграцией; слой репозиториев для чтения и записи данных из приложения в этом учебном этапе ещё не добавлялся.

## Почему выбраны эти инструменты

- **PostgreSQL** хранит связанные данные и проверяет внешние ключи, ограничения и типы значений.
- **pgJDBC** — JDBC-драйвер, через который Java-приложение может подключаться к PostgreSQL.
- **Flyway** применяет SQL-миграции по порядку и записывает, какие версии схемы уже установлены.
- **JUnit 6** запускает автоматические проверки алгоритмов командой Maven.

Сейчас в миграции используется SQL. Если структура базы изменится, существующую миграцию не переписывают: добавляют следующий файл, например `V2__add_ticket_priority.sql`.

## Запуск тестов

Из корневой папки проекта:

```bash
mvn test
```

## Запуск PostgreSQL и применение миграции

```bash
docker compose up -d database
mvn flyway:migrate -Dflyway.url=jdbc:postgresql://localhost:55432/player_support -Dflyway.user=support_app -Dflyway.password=local_dev_password
docker compose exec -T database psql -U support_app -d player_support < docs/postgres-smoke-checks.sql
```

В примере заданы локальные учебные реквизиты. Для реального размещения приложения пароль следует хранить отдельно от кода.

Остановить контейнер:

```bash
docker compose down
```

Чтобы удалить и тестовые данные базы вместе с томом:

```bash
docker compose down -v
```

## Структура проекта

```text
src/main/java/practice/support/       классы и алгоритмы
src/main/resources/db/migration/      версии SQL-схемы для Flyway
src/test/java/practice/support/       автоматические тесты
docs/                                 тестовые сценарии и результаты проверки
docker-compose.yml                    локальная PostgreSQL
pom.xml                               зависимости и команды Maven
```

## Демонстрация алгоритмов

```bash
mvn compile
java -cp target/classes practice.support.Main
```
