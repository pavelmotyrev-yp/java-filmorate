package ru.yandex.practicum.filmorate.dto.film;

import lombok.*;
import ru.yandex.practicum.filmorate.dto.genre.GenreDto;
import ru.yandex.practicum.filmorate.dto.mpa.MpaDto;
import ru.yandex.practicum.filmorate.dto.director.DirectorDto;
import java.time.LocalDate;
import java.util.List;

/**
 * DTO для ответа по фильму.
 * Содержит информацию о фильме, возвращаемую клиенту при GET-запросах.
 */
@Getter
@Setter
@Builder
@EqualsAndHashCode
@ToString
public class FilmResponseDto {

    /**
     * Уникальный идентификатор фильма.
     */
    private Long id;

    /**
     * Название фильма.
     */
    private String name;

    /**
     * Описание фильма.
     */
    private String description;

    /**
     * Дата выхода фильма.
     */
    private LocalDate releaseDate;

    /**
     * Длительность фильма в минутах.
     */
    private Long duration;

    /**
     * Возрастной рейтинг фильма (MPAA).
     */
    private MpaDto mpa;

    /**
     * Жанры фильма.
     */
    private List<GenreDto> genres;

    private List<DirectorDto> directors;

}
