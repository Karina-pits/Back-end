# Лабораторна робота №11 — Auditing

Реалізація додана до наявного багатомодульного Spring Boot проєкту `clinic-service`
(Java 17, Spring Boot 3.3.4, PostgreSQL, Liquibase, Spring Security/Keycloak).

## Що реалізовано

1. `AuditableEntity` — спільні поля `createdAt`, `createdBy`, `updatedAt`, `updatedBy`.
   Spring Data Auditing вмикається в `AuditingConfig`, автор береться із `SecurityContext`.
   Якщо Authentication відсутній/анонімний, використовується `SYSTEM`.
2. Поля аудиту додані до `Patient`, `Doctor`, `Department`.
3. Hibernate Envers (`@Audited`) зберігає версії цих сутностей. Автор і час ревізії
   записуються в `revinfo` через `AuditRevisionListener`.
4. Поля, виключені з Envers: `Patient.phone`, `Doctor.email`, `Department.description`.
   Вони є контактними/описовими даними, а не критичними атрибутами предметної області.
5. Історія доступна адміністратору: `GET /api/admin/audit/{patient|doctor|department}/{id}`.
6. CSV імпорт пацієнтів реалізований Spring Batch: reader → processor → writer,
   chunk-size задається `clinic.import.chunk-size` (за замовчуванням 50).
7. Processor перевіряє обов'язкові поля та email, створює нового пацієнта,
   оновлює існуючого за email, а незмінений запис повертає як `null`.
8. Некоректні рядки пропускаються (ліміт 100), skip-події логуються з номером рядка/причиною.
9. `ImportActorContext` встановлює системного автора `SYSTEM_CSV_IMPORT` на час кроку імпорту.
10. REST запуск повертає HTTP 202 та executionId; endpoint статусу повертає
    read/write/filter/skip.
11. SHA-256 файлу запобігає повторному імпорту. `force=true` дозволяє свідомий повторний запуск.
12. Назва файлу перевіряється на `/`, `\\` та невідповідність basename; файл зберігається
    під згенерованим UUID у контрольованій директорії.
13. Liquibase changeset `006-auditing-envers-batch.xml` створює audit, Envers,
    Spring Batch та import-таблиці. Hibernate залишається в режимі `ddl-auto: validate`.
14. Додатково створена PostgreSQL функція `audit_row_change()` і тригери для
    `patient`, `doctor`, `department`, які зберігають JSONB snapshots у `entity_change_history`.

## CSV формат

Файл має заголовок і колонки в такому порядку:

```csv
firstName,lastName,dateOfBirth,phone,email
Ірина,Коваль,1998-04-12,+380501112233,iryna@example.com
Олег,Мельник,2001-11-03,+380671234567,oleh@example.com
```

Дата: `yyyy-MM-dd`. Email використовується як ключ пошуку пацієнта.

## Запуск

Потрібні Java 17+, Maven і PostgreSQL. Налаштування БД/Keycloak/RabbitMQ беруться
з `clinic-service/src/main/resources/application.yml` та змінних середовища.
Міграції застосовуються Liquibase автоматично під час запуску.

З кореня проєкту:

```bash
mvn -pl clinic-service -am spring-boot:run
```

Якщо проєкт запускається через наявний Docker Compose, спочатку підніміть залежні
сервіси за інструкцією основного `README.md`.

## REST перевірка

Усі наведені endpoints захищені роллю `ADMIN` і очікують JWT Bearer token Keycloak.

### Історія сутності

```http
GET /api/admin/audit/patient/1
Authorization: Bearer <ADMIN_TOKEN>
```

Аналогічно для `doctor` та `department`.

### Запуск імпорту

```bash
curl -X POST http://localhost:8080/api/admin/imports \
  -H "Authorization: Bearer <ADMIN_TOKEN>" \
  -F "file=@patients.csv"
```

Очікувана відповідь: HTTP `202 Accepted` з `executionId`.

Свідомий повтор того самого CSV:

```bash
curl -X POST "http://localhost:8080/api/admin/imports?force=true" \
  -H "Authorization: Bearer <ADMIN_TOKEN>" \
  -F "file=@patients.csv"
```

### Статус імпорту

```http
GET /api/admin/imports/{executionId}
Authorization: Bearer <ADMIN_TOKEN>
```

У відповіді: `status`, `read`, `write`, `filter`, `skip`.

## Примітки

- Автор Envers-ревізії зчитується у момент створення ревізії. Для Batch потік
  позначається `SYSTEM_CSV_IMPORT`; `AuditorAware` використовує те саме значення
  для `createdBy`/`updatedBy`.
- Для PostgreSQL-тригерів можна перед транзакцією задавати автора через
  `SET LOCAL app.current_user = 'login'`. Якщо параметр не заданий, тригер записує `SYSTEM`.
- У середовищі виконання цієї сесії Maven не встановлений, тому збірку/тести
  не вдалося запустити тут. Код і конфігурацію підготовлено, але перед здачею
  необхідно виконати `mvn -pl clinic-service -am test` локально та виправити
  можливі відмінності залежно від наявної версії БД.
