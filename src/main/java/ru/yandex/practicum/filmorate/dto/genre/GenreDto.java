package ru.yandex.practicum.filmorate.dto.genre;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import ru.yandex.practicum.filmorate.model.Genre;

/**
 * Класс для передачи информации о жанре фильма.
 *
 * <p>Используется в запросах на создание и обновление фильма
 * для указания жанров.</p>
 *
 * @see Genre
 */
@Getter
@Setter
@NoArgsConstructor
@ToString
public class GenreDto {
    /**
     * Уникальный идентификатор жанра.
     */
    private Long id;
    /**
     * Название жанра.
     */
    private String name;
}
