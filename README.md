# Filmorate

Сервис для управления фильмами и пользователями.

## Описание

Filmorate — REST API сервис для хранения и управления информацией о фильмах и пользователях. Позволяет:

- Управлять каталогом фильмов (создание, обновление, просмотр, удаление)
- Управлять пользователями (регистрация, обновление, просмотр профилей)
- Добавлять пользователей в друзья
- Ставить лайки фильмам
- Классифицировать фильмы по жанрам и возрастным рейтингам

## Стек технологий

- **Java 21**
- **Spring Boot 3.5.12**
- **Spring Data JPA** — работа с БД
- **Hibernate Validator** — валидация DTO
- **H2 Database** — встроенная база данных
- **Logbook** — логирование HTTP-запросов/ответов
- **Lombok** — генерация boilerplate-кода
- **Maven** — сборка проекта

## ER-диаграмма

![ER-диаграмма](ERdiagram.svg)

## Структура проекта

```
src/main/java/ru/yandex/practicum/filmorate/
├── controller/     # REST-контроллеры
├── dto/            # DTO для запросов/ответов
├── exception/      # Обработка исключений
├── model/          # Сущности и DTO
├── repository/     # DAO-слои
├── service/        # Бизнес-логика
└── validator/      # Валидация
```

## Запуск проекта

```bash
mvn spring-boot:run
```

## Конфигурация

Основные настройки в `src/main/resources/application.properties`:

| Параметр | Значение | Описание |
|----------|----------|----------|
| `spring.datasource.url` | `jdbc:h2:file:./db/filmorate` | Путь к H2 БД |
| `spring.datasource.driverClassName` | `org.h2.Driver` | Драйвер H2 |
| `spring.sql.init.mode` | `ALWAYS` | Инициализация схемы из SQL-файлов |
| `logging.level.org.zalando.logbook` | `TRACE` | Уровень логирования HTTP |

## API Endpoints

### Пользователи (Users)

| Метод | Endpoint | Описание |
|-------|----------|----------|
| POST | `/users` | Создать пользователя |
| PUT | `/users` | Обновить пользователя |
| DELETE | `/users/{id}` | Удалить пользователя |
| GET | `/users/{id}` | Получить пользователя |
| GET | `/users` | Получить список пользователей |

### Фильмы (Films)

| Метод | Endpoint | Описание |
|-------|----------|----------|
| POST | `/films` | Создать фильм |
| PUT | `/films` | Обновить фильм |
| DELETE | `/films/{id}` | Удалить фильм |
| GET | `/films/{id}` | Получить фильм |
| GET | `/films` | Получить список фильмов |

### Друзья (Friends)

| Метод | Endpoint | Описание |
|-------|----------|----------|
| POST | `/users/{id}/friends/{friendId}` | Добавить в друзья |
| DELETE | `/users/{id}/friends/{friendId}` | Удалить из друзей |
| GET | `/users/{id}/friends` | Список друзей |
| GET | `/users/{id}/friends/common/{otherUserId}` | Общие друзья |

### Лайки (Likes)

| Метод | Endpoint | Описание |
|-------|----------|----------|
| POST | `/users/{userId}/films/{filmId}` | Поставить лайк |
| DELETE | `/users/{userId}/films/{filmId}` | Убрать лайк |
| GET | `/users/{userId}/films` | Фильмы пользователя (с лайками) |

## Тестирование

```bash
mvn test
```

## Сборка проекта

```bash
mvn clean package
```
