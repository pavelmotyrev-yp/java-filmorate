package ru.yandex.practicum.filmorate.service.mpa;

import ru.yandex.practicum.filmorate.dto.mpa.MpaDto;

import java.util.List;

/**
 * Сервис для управления возрастными рейтингами фильмов (MPAA).
 *
 * <p>Предоставляет методы для получения списка всех рейтингов
 * и получения рейтинга по идентификатору.</p>
 *
 * @see MpaDto
 * @see ru.yandex.practicum.filmorate.model.Mpa
 */
public interface MpaService {
    /**
     * Возвращает список всех возрастных рейтингов.
     *
     * @return список всех рейтингов MPAA
     */
    List<MpaDto> getAll();

    /**
     * Возвращает возрастной рейтинг по идентификатору.
     *
     * @param id идентификатор рейтинга
     * @return DTO с информацией о рейтинге
     */
    MpaDto getById(Long id);
}
