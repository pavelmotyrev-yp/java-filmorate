package ru.yandex.practicum.filmorate.dto.review;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;
import ru.yandex.practicum.filmorate.validator.NotEmptyOrBlank;

/**
 * DTO для обновления отзыва о фильме.
 *
 * <p>Используется в запросах на обновление существующего отзыва.
 * Поле reviewId, userId, filmId обязательны. Остальные поля необязательны — обновляются
 * только те, которые переданы в запросе.</p>
 *
 * @see ru.yandex.practicum.filmorate.model.Review
 */
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode
@ToString
public class UpdateReviewDto {
    /**
     * Идентификатор отзыва. Обязателен и должен быть положительным.
     */
    @NotNull(message = "id отзыва должен быть укзаан")
    @Positive(message = "id отзыва должен быть положительным числом")
    private Long reviewId;

    /**
     * Новый текст отзыва. Не может быть пустым или состоять только из пробелов.
     * Может быть null — тогда поле не обновляется.
     */
    @NotEmptyOrBlank(message = "описание отзыва не может быть пустым")
    private String content;

    /**
     * Флаг полярности отзыва. Может быть null.
     */
    private Boolean isPositive;

    /**
     * Идентификатор пользователя. Обязателен.
     */
    @NotNull(message = "id пользователя должен быть укзаан")
    private long userId;

    /**
     * Идентификатор фильма. Обязателен.
     */
    @NotNull(message = "id фильма должен быть указан")
    private long filmId;

    /**
     * Количество полезных лайков. Может быть null.
     */
    private long useful;
}
