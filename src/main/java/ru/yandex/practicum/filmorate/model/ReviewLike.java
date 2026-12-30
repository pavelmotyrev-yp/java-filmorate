package ru.yandex.practicum.filmorate.model;

import lombok.*;

/**
 * Сущность лайка к отзыву о фильме.
 *
 * <p>Представляет лайк пользователя к отзыву. Может быть полезным
 * (isLike = true) или бесполезным (isLike = false).</p>
 *
 * @see Review
 */
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode
@ToString
public class ReviewLike {
    /**
     * Идентификатор отзыва, к которому добавлен лайк.
     */
    private long reviewId;
    /**
     * Идентификатор пользователя, поставившего лайк.
     */
    private long userId;
    /**
     * Флаг типа лайка: true — полезный, false — бесполезный.
     */
    private boolean isLike;
}
