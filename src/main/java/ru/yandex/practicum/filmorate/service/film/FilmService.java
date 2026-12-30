package ru.yandex.practicum.filmorate.service.film;

import ru.yandex.practicum.filmorate.dto.film.FilmResponseDto;
import ru.yandex.practicum.filmorate.dto.film.NewFilmDto;
import ru.yandex.practicum.filmorate.dto.film.UpdateFilmDto;
import ru.yandex.practicum.filmorate.exception.NotFoundException;

import java.util.List;

/**
 * Сервис для управления фильмами.
 * Предоставляет методы для создания, обновления, получения фильмов,
 * управления лайками и поиска фильмов.
 */
public interface FilmService {

    /**
     * Создаёт новый фильм по DTO с новыми данными.
     *
     * @param newFilmDto DTO с данными для создания фильма
     * @return DTO созданного фильма
     */
    FilmResponseDto save(NewFilmDto newFilmDto);

    /**
     * Обновляет данные существующего фильма.
     *
     * @param updateFilmDto DTO с данными для обновления
     * @return DTO обновлённого фильма
     */
    FilmResponseDto update(UpdateFilmDto updateFilmDto);

    /**
     * Возвращает список всех фильмов.
     *
     * @return список DTO всех фильмов
     */
    List<FilmResponseDto> getAll();

    /**
     * Получает фильм по уникальному идентификатору.
     *
     * @param filmId идентификатор фильма
     * @return DTO фильма
     * @throws NotFoundException если фильм не найден
     */
    FilmResponseDto getById(long filmId);

    /**
     * Возвращает фильмы, которые понравились обоим пользователям.
     *
     * @param userId идентификатор первого пользователя
     * @param friendId идентификатор второго пользователя
     * @return список общих фильмов
     * @throws NotFoundException если один из пользователей не найден
     */
    List<FilmResponseDto> getCommonFilms(long userId, long friendId);

    /**
     * Добавляет лайк фильму от пользователя.
     *
     * @param filmId идентификатор фильма
     * @param userId идентификатор пользователя
     * @throws NotFoundException если фильм или пользователь не найдены
     */
    void addLike(long filmId, long userId);

    /**
     * Удаляет лайк фильма у пользователя.
     *
     * @param filmId идентификатор фильма
     * @param userId идентификатор пользователя
     * @throws NotFoundException если фильм или пользователь не найдены
     */
    void removeLike(long filmId, long userId);

    /**
     * Возвращает список наиболее популярных фильмов.
     *
     * @param size количество возвращаемых фильмов
     * @return список DTO популярных фильмов
     */
    List<FilmResponseDto> getMostPopular(long size);

    /**
     * Возвращает фильмы режиссёра,
     * отсортированные по дате выпуска или лайкам.
     */
    List<FilmResponseDto> getFilmsByDirector(long directorId, String sortBy);

    /**
     * Выполняет поиск фильмов по названию или имени режиссёра.
     *
     * @param query текст поиска
     * @param by направления поиска
     * @return список фильмов по популярности
     */
    List<FilmResponseDto> search(String query, String by);
}