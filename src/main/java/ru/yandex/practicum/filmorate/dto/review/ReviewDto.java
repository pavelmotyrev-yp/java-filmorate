package ru.yandex.practicum.filmorate.dto.review;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * DTO для передачи информации об отзыве о фильме.
 *
 * <p>Используется в запросах для возврата данных клиенту.</p>
 *
 * @see ru.yandex.practicum.filmorate.model.Review
 */
@Getter
@Setter
@NoArgsConstructor
@ToString
public class ReviewDto {
    /**
     * Уникальный идентификатор отзыва.
     */
    private Long reviewId;
    /**
     * Текст отзыва.
     */
    private String content;
    /**
     * Флаг, указывающий, является ли отзыв положительным.
     */
    private Boolean isPositive;
    /**
     * Идентификатор пользователя, оставившего отзыв.
     */
    private long userId;
    /**
     * Идентификатор фильма, о котором написан отзыв.
     */
    private long filmId;
    /**
     * Количество полезных лайков к отзыву.
     */
    private long useful;
}
