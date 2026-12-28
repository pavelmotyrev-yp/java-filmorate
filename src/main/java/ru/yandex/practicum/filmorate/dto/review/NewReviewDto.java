package ru.yandex.practicum.filmorate.dto.review;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

/**
 * DTO для создания нового отзыва о фильме.
 *
 * <p>Используется в запросах на создание отзыва. Все поля обязательны для заполнения.</p>
 *
 * @see ru.yandex.practicum.filmorate.model.Review
 */
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode
@ToString
public class NewReviewDto {
    /**
     * Текст отзыва. Не может быть пустым или состоять только из пробелов.
     */
    @NotBlank(message = "контент не может быть пустым")
    private String content;

    /**
     * Полярность отзыва. true — положительный, false — отрицательный.
     */
    @NotNull(message = "Должно быть указано true - если отзыв положительный и false - если нет")
    private boolean isPositive;

    /**
     * Идентификатор пользователя, создающего отзыв.
     */
    @NotNull(message = "id пользователя должен быть указан")
    @Positive(message = "id пользователя не может быть отрицательным")
    private long userId;

    /**
     * Идентификатор фильма, о котором пишется отзыв.
     */
    @NotNull(message = "id фильма должен быть указан")
    @Positive(message = "id фильма не может быть отрицательным")
    private long filmId;
}
