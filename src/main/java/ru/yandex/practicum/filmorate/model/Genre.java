package ru.yandex.practicum.filmorate.model;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * Сущность жанра фильма.
 *
 * <p>Определяет один из жанров: Драма, Комедия, Триллер, Боевик и т.д.</p>
 */
@Data
@AllArgsConstructor
public class Genre {
    /**
     * Уникальный идентификатор жанра.
     */
    private Long id;

    /**
     * Название жанра.
     */
    private String name;
}
