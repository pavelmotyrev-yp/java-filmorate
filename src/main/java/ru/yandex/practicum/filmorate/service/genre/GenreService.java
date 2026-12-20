package ru.yandex.practicum.filmorate.service.genre;

import ru.yandex.practicum.filmorate.dto.genre.GenreDto;

import java.util.List;

/**
 * Сервис для управления жанрами фильмов.
 *
 * <p>Предоставляет методы для получения списка всех жанров
 * и получения жанра по идентификатору.</p>
 *
 * @see GenreDto
 * @see ru.yandex.practicum.filmorate.model.Genre
 */
public interface GenreService {
    /**
     * Возвращает список всех жанров.
     *
     * @return список всех жанров
     */
    List<GenreDto> getAll();

    /**
     * Возвращает жанр по идентификатору.
     *
     * @param id идентификатор жанра
     * @return DTO с информацией о жанре
     */
    GenreDto getById(long id);
}
