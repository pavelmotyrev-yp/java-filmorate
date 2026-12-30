package ru.yandex.practicum.filmorate.model;

import lombok.*;

import java.util.List;

/**
 * Сущность отзыва о фильме.
 *
 * <p>Представляет отзыв пользователя о фильме, включающий текст,
 * полярность (положительный/отрицательный), информацию о пользователе
 * и список лайков.</p>
 *
 * @see ReviewLike
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString
@Builder
public class Review {
    /**
     * Уникальный идентификатор отзыва.
     */
    private Long id;
    /**
     * Текст отзыва.
     */
    private String content;
    /**
     * Флаг, указывающий, является ли отзыв положительным.
     */
    private boolean isPositive;
    /**
     * Идентификатор пользователя, оставившего отзыв.
     */
    private long userId;
    /**
     * Идентификатор фильма, о котором написан отзыв.
     */
    private long filmId;
    /**
     * Список лайков к отзыву.
     */
    private List<ReviewLike> likes;
}
