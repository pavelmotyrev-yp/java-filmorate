package ru.yandex.practicum.filmorate.dto.film;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import ru.yandex.practicum.filmorate.dto.genre.GenreDto;
import ru.yandex.practicum.filmorate.dto.mpa.MpaDto;
import ru.yandex.practicum.filmorate.model.Film;
import ru.yandex.practicum.filmorate.validator.ValidReleaseDate;
import com.fasterxml.jackson.annotation.JsonAlias;
import ru.yandex.practicum.filmorate.dto.director.DirectorDto;
import java.time.LocalDate;
import java.util.List;

/**
 * DTO для обновления информации о фильме.
 *
 * <p>Используется в запросах на обновление существующего фильма.
 * Поле id обязательно. Остальные поля необязательны — обновляются
 * только те, которые переданы в запросе.</p>
 *
 * @see Film
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString
public class UpdateFilmDto {
    /**
     * Идентификатор фильма. Не может быть null и должен быть положительным.
     */
    @NotNull(message = "id не может быть null")
    @Positive(message = "id должен быть положительным числом")
    private Long id;

    /**
     * Новое название фильма. Не может быть пустым.
     */
    @NotEmpty(message = "имя не может быть пустым")
    private String name;

    /**
     * Новое описание фильма. Максимальная длина — 200 символов.
     * Может быть null.
     */
    @Size(max = 200, message = "описание должно быть не более 200 символов")
    private String description;

    /**
     * Новая дата выхода фильма в формате yyyy-MM-dd.
     * Может быть null.
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @ValidReleaseDate(message = "Дата фильма не может быть в будущем или раньше 1895-12-28")
    private LocalDate releaseDate;

    /**
     * Новая продолжительность фильма в минутах.
     * Должна быть положительным числом, если передана.
     */
    @Positive(message = "продолжительность фильма должна быть положительным числом")
    private Long duration;

    /**
     * Новый возрастной рейтинг фильма (MPAA).
     * Может быть null.
     */
    private MpaDto mpa;

    /**
     * Новые жанры фильма.
     * Может быть null.
     */
    private List<GenreDto> genres;

    @JsonAlias("director")
    private List<DirectorDto> directors;
}
