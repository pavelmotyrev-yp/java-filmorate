package ru.yandex.practicum.filmorate.dto.mpa;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * DTO для передачи информации о возрастном рейтинге фильма (MPAA).
 *
 * @see ru.yandex.practicum.filmorate.model.Mpa
 */
@Getter
@Setter
@NoArgsConstructor
@ToString
public class MpaDto {
    /**
     * Уникальный идентификатор рейтинга.
     */
    private Long id;
}
