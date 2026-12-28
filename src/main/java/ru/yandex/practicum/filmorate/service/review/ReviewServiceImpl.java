package ru.yandex.practicum.filmorate.service.review;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.yandex.practicum.filmorate.dto.review.NewReviewDto;
import ru.yandex.practicum.filmorate.dto.review.ReviewDto;
import ru.yandex.practicum.filmorate.dto.review.ReviewMapper;
import ru.yandex.practicum.filmorate.dto.review.UpdateReviewDto;
import ru.yandex.practicum.filmorate.exception.NotFoundException;
import ru.yandex.practicum.filmorate.model.Review;
import ru.yandex.practicum.filmorate.model.ReviewLike;
import ru.yandex.practicum.filmorate.repository.film.FilmStorage;
import ru.yandex.practicum.filmorate.repository.review.ReviewStorage;
import ru.yandex.practicum.filmorate.repository.user.UserStorage;

import java.util.List;
import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {
    private final ReviewStorage reviewStorage;
    private final FilmStorage filmStorage;
    private final UserStorage userStorage;

    @Override
    public ReviewDto addReview(NewReviewDto newReviewDto) {
        log.info("Добавление отзыва:{}", newReviewDto);
        checkIfFilmExists(newReviewDto.getFilmId());
        checkIfUserExists(newReviewDto.getUserId());
        Review review = ReviewMapper.toReview(newReviewDto);
        review = reviewStorage.create(review);
        log.info("Добавлен отзыв с ID:{}", review.getId());
        return ReviewMapper.toReviewDto(review);
    }

    @Override
    public ReviewDto updateReview(UpdateReviewDto updateReviewDto) {
        log.info("Обновление отзыва с ID:{}", updateReviewDto.getReviewId());
        checkIfFilmExists(updateReviewDto.getFilmId());
        checkIfUserExists(updateReviewDto.getUserId());
        Optional<Review> reviewOptional = reviewStorage.getById(updateReviewDto.getReviewId());
        Review review = reviewOptional.orElseThrow(() -> new NotFoundException("Review not found by ID:" + updateReviewDto.getReviewId()));
        ReviewMapper.toReview(updateReviewDto, review);
        review = reviewStorage.update(review);
        log.info("Обновлен отзыв с ID:{}", updateReviewDto.getReviewId());
        return ReviewMapper.toReviewDto(review);
    }

    @Override
    public void deleteReview(long reviewId) {
        log.info("Удаление отзыва по ID:{}", reviewId);
        reviewStorage.delete(reviewId);
        log.info("Отзыв удален по ID:{}", reviewId);
    }

    @Override
    public ReviewDto getReviewById(long reviewId) {
        log.info("Получение отзыва по ID:{}", reviewId);
        Optional<Review> reviewOptional = reviewStorage.getById(reviewId);
        Review review = reviewOptional.orElseThrow(() -> new NotFoundException("Review not found by ID:" + reviewId));
        log.info("Получен отзыв по ID:{}", reviewId);
        return ReviewMapper.toReviewDto(review);
    }

    @Override
    public List<ReviewDto> getReviewsByFilmId(Long filmId, long size) {
        log.info("Получение отзывов фильма с ID={} размером size={}", filmId, size);
        List<Review> reviews = reviewStorage.getByFilmId(filmId, size);
        log.info("Получен список отзывов фильма с ID={} размером size={}", filmId, reviews.size());
        return reviews.stream().map(ReviewMapper::toReviewDto).toList();
    }

    @Override
    public void addReviewLike(ReviewLike reviewLike) {
        log.info("Добавление лайка/дизлайка ={}", reviewLike);
        checkIfUserExists(reviewLike.getUserId());
        checkIfReviewExist(reviewLike.getReviewId());
        reviewStorage.addLike(reviewLike);
        log.info("Лайк/дизлайк добавлен");
    }

    @Override
    public void removeReviewLike(ReviewLike reviewLike) {
        log.info("Удаление лайка/дизлайка ={}", reviewLike);
        checkIfUserExists(reviewLike.getUserId());
        checkIfReviewExist(reviewLike.getReviewId());
        reviewStorage.removeLike(reviewLike);
        log.info("Лайк/дизлайк удален");
    }

    private void checkIfFilmExists(long filmId) {
        if (!filmStorage.isExist(filmId)) {
            log.info("Film not found by ID:{}", filmId);
            throw new NotFoundException("Film not found by ID: " + filmId);
        }
    }

    private void checkIfUserExists(long userId) {
        if (!userStorage.isExist(userId)) {
            log.info("User not found by ID:{}", userId);
            throw new NotFoundException("User not found by ID: " + userId);
        }
    }

    private void checkIfReviewExist(long reviewId) {
        if (!reviewStorage.isExist(reviewId)) {
            log.info("Review not found by ID:{}", reviewId);
            throw new NotFoundException("User not found by ID: " + reviewId);
        }
    }
}
