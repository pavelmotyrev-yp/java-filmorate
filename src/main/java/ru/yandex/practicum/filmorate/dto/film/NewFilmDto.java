package ru.yandex.practicum.filmorate.dto.film;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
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
 * DTO для создания нового фильма.
 *
 * <p>Используется в запросах на создание фильма. Все поля, кроме description,
 * обязательны для заполнения.</p>
 *
 * @see Film
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString
public class NewFilmDto {
    /**
     * Название фильма. Не может быть пустым или состоять только из пробелов.
     */
    @NotBlank(message = "название не может быть пустым")
    private String name;

    /**
     * Описание фильма. Максимальная длина — 200 символов.
     * Может быть null или пустой строкой.
     */
    @Size(max = 200, message = "описание должно быть не более 200 символов")
    private String description;

    /**
     * Дата выхода фильма в прокат в формате yyyy-MM-dd.
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @NotNull(message = "дата релиза обязательна к заполнению")
    @ValidReleaseDate(message = "Дата фильма не может быть в будущем или раньше 1895-12-28")
    private LocalDate releaseDate;

    /**
     * Продолжительность фильма в минутах.
     * Должна быть положительным числом.
     */
    @Positive(message = "продолжительность фильма должна быть положительным числом")
    @NotNull(message = "продолжительность обязательна к заполнению")
    private Long duration;

    /**
     * Возрастной рейтинг фильма (MPAA).
     */
    private MpaDto mpa;

    /**
     * Жанры фильма.
     */
    private List<GenreDto> genres;

    @JsonAlias("director")
    private List<DirectorDto> directors;
}
