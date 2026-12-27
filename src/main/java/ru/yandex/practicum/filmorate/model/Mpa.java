package ru.yandex.practicum.filmorate.model;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * Сущность рейтинга фильма (MPAA).
 *
 * <p>Определяет возрастной рейтинг фильма: G, PG, PG-13, R, NC-17.</p>
 */
@Data
@AllArgsConstructor
public class Mpa {
    /**
     * Уникальный идентификатор рейтинга.
     */
    private Long id;

    /**
     * Название рейтинга (G, PG, PG-13, R, NC-17).
     */
    private String name;
}
