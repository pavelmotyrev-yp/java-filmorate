package ru.yandex.practicum.filmorate.dto.genre;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import ru.yandex.practicum.filmorate.model.Genre;

/**
 * DTO для передачи информации о жанре.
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

    private String name;
}
