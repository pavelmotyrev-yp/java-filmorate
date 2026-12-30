package ru.yandex.practicum.filmorate.repository.review;

import ru.yandex.practicum.filmorate.model.Review;
import ru.yandex.practicum.filmorate.model.ReviewLike;

import java.util.List;
import java.util.Optional;

/**
 * Интерфейс хранилища отзывов о фильмах.
 *
 * <p>Предоставляет методы для CRUD-операций с отзывами
 * и управления лайками к отзывам.</p>
 *
 * @see Review
 * @see ReviewLike
 */
public interface ReviewStorage {
    /**
     * Создаёт новый отзыв о фильме.
     *
     * @param review отзыв для создания
     * @return созданный отзыв с присвоенным идентификатором
     */
    Review create(Review review);

    /**
     * Обновляет данные существующего отзыва.
     *
     * @param review обновлённый отзыв
     * @return обновлённый отзыв
     */
    Review update(Review review);

    /**
     * Удаляет отзыв по идентификатору.
     *
     * @param reviewId идентификатор отзыва
     */
    void delete(long reviewId);

    /**
     * Получает отзыв по идентификатору вместе со списком лайков.
     *
     * @param reviewId идентификатор отзыва
     * @return Optional с отзывом, если он найден
     */
    Optional<Review> getById(long reviewId);

    /**
     * Возвращает список отзывов, отсортированный по убыванию идентификатора.
     * Если filmId не указан — возвращает все отзывы.
     *
     * @param filmId идентификатор фильма (может быть null)
     * @param size   количество возвращаемых отзывов
     * @return список отзывов
     */
    List<Review> getByFilmId(Long filmId, long size);

    /**
     * Добавляет лайк к отзыву.
     *
     * @param like лайк для добавления
     */
    void addLike(ReviewLike like);

    /**
     * Удаляет лайк из отзыва.
     *
     * @param like лайк для удаления
     */
    void removeLike(ReviewLike like);

    /**
     * Проверяет существование отзыва по идентификатору.
     *
     * @param reviewId идентификатор отзыва
     * @return true, если отзыв существует
     */
    boolean isExist(long reviewId);
}
