package ru.yandex.practicum.filmorate.dto.mpa;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * Класс для передачи информации о возрастном рейтинге фильма.
 *
 * <p>Используется в запросах на создание и обновление фильма
 * для указания рейтинга (MPAA).</p>
 *
 * @see ru.yandex.practicum.filmorate.model.Mpa
 */
@Getter
@Setter
@NoArgsConstructor
@ToString
public class MpaDto {
    /**
     * Уникальный идентификатор возрастного рейтинга (MPAA).
     */
    private Long id;
    /**
     * Название возрастного рейтинга.
     */
    private String name;
}
