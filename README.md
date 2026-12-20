# Filmorate

Сервис для управления фильмами и пользователями.

## Описание

Filmorate — REST API сервис для хранения и управления информацией о фильмах и пользователях. Позволяет:

- Управлять каталогом фильмов (создание, обновление, просмотр)
- Управлять пользователями (регистрация, обновление, просмотр профилей)
- Добавлять пользователей в друзья
- Ставить лайки фильмам
- Классифицировать фильмы по жанрам и возрастным рейтингам

## Стек технологий

- **Java 21**
- **Spring Boot 3.5.12**
- **Spring JDBC (JdbcTemplate)** — работа с БД
- **Hibernate Validator** — валидация DTO
- **H2 Database** — встроенная база данных
- **Logbook** — логирование HTTP-запросов/ответов
- **Lombok** — генерация boilerplate-кода
- **Maven** — сборка проекта

## ER-диаграмма

![ER-диаграмма](erdiagram.svg)

## Структура проекта

```
src/main/java/ru/yandex/practicum/filmorate/
├── controller/     # REST-контроллеры
├── dto/            # DTO для запросов/ответов
├── exception/      # Обработка исключений
├── model/          # Сущности
├── repository/     # DAO-слои (JdbcTemplate)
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
| `spring.datasource.username` | `sa` | Имя пользователя |
| `spring.datasource.password` | `password` | Пароль |
| `spring.sql.init.mode` | `ALWAYS` | Инициализация схемы из SQL-файлов |
| `logging.level.org.zalando.logbook` | `TRACE` | Уровень логирования HTTP |

## API Endpoints

### Пользователи (Users)

| Метод | Endpoint | Описание |
|-------|----------|----------|
| POST | `/users` | Создать пользователя |
| PUT | `/users` | Обновить пользователя |
| GET | `/users` | Получить список пользователей |
| GET | `/users/{id}` | Получить пользователя |

### Фильмы (Films)

| Метод | Endpoint | Описание |
|-------|----------|----------|
| POST | `/films` | Создать фильм |
| PUT | `/films` | Обновить фильм |
| GET | `/films` | Получить список фильмов |
| GET | `/films/{id}` | Получить фильм |
| GET | `/films/popular` | Получить популярные фильмы |

### Друзья (Friends)

| Метод | Endpoint | Описание |
|-------|----------|----------|
| PUT | `/users/{id}/friends/{friendId}` | Добавить в друзья |
| DELETE | `/users/{id}/friends/{friendId}` | Удалить из друзей |
| GET | `/users/{id}/friends` | Список друзей пользователя |
| GET | `/users/{id}/friends/common/{otherId}` | Общие друзья |

### Лайки (Likes)

| Метод | Endpoint | Описание |
|-------|----------|----------|
| PUT | `/films/{id}/like/{userId}` | Поставить лайк |
| DELETE | `/films/{id}/like/{userId}` | Убрать лайк |

### Жанры (Genres)

| Метод | Endpoint | Описание |
|-------|----------|----------|
| GET | `/genres` | Получить список всех жанров |
| GET | `/genres/{id}` | Получить жанр по ID |

### Рейтинги (MPA)

| Метод | Endpoint | Описание |
|-------|----------|----------|
| GET | `/mpa` | Получить список всех рейтингов |
| GET | `/mpa/{id}` | Получить рейтинг по ID |

## Тестирование

```bash
mvn test
```

## Сборка проекта

```bash
mvn clean package
```
