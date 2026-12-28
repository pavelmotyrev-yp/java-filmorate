package ru.yandex.practicum.filmorate.service.review;

import ru.yandex.practicum.filmorate.dto.review.NewReviewDto;
import ru.yandex.practicum.filmorate.dto.review.ReviewDto;
import ru.yandex.practicum.filmorate.dto.review.UpdateReviewDto;
import ru.yandex.practicum.filmorate.model.ReviewLike;

import java.util.List;

/**
 * Сервис для управления отзывами о фильмах.
 *
 * <p>Предоставляет методы для создания, обновления, удаления отзывов,
 * а также управления лайками к отзывам.</p>
 *
 * @see ReviewDto
 * @see ru.yandex.practicum.filmorate.model.Review
 */
public interface ReviewService {
    /**
     * Создаёт новый отзыв о фильме.
     *
     * @param newReviewDto данные для создания отзыва
     * @return DTO созданного отзыва
     */
    ReviewDto addReview(NewReviewDto newReviewDto);

    /**
     * Обновляет существующий отзыв.
     *
     * @param updateReviewDto данные для обновления
     * @return DTO обновлённого отзыва
     */
    ReviewDto updateReview(UpdateReviewDto updateReviewDto);

    /**
     * Удаляет отзыв по идентификатору.
     *
     * @param reviewId идентификатор отзыва
     */
    void deleteReview(long reviewId);

    /**
     * Получает отзыв по идентификатору.
     *
     * @param reviewId идентификатор отзыва
     * @return DTO отзыва
     */
    ReviewDto getReviewById(long reviewId);

    /**
     * Возвращает список отзывов о фильме.
     *
     * @param filmId идентификатор фильма (может быть null для получения всех отзывов)
     * @param size   количество возвращаемых отзывов
     * @return список DTO отзывов
     */
    List<ReviewDto> getReviewsByFilmId(Long filmId, long size);

    /**
     * Добавляет лайк к отзыву.
     *
     * @param reviewLike лайк для добавления
     */
    void addReviewLike(ReviewLike reviewLike);

    /**
     * Удаляет лайк из отзыва.
     *
     * @param reviewLike лайк для удаления
     */
    void removeReviewLike(ReviewLike reviewLike);
}
