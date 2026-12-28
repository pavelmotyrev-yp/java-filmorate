package ru.yandex.practicum.filmorate.dto.review;

import lombok.experimental.UtilityClass;
import ru.yandex.practicum.filmorate.model.Review;

@UtilityClass
public class ReviewMapper {
    public static ReviewDto toReviewDto(Review review) {
        long useful = review.getLikes().stream()
                .mapToLong(like -> like.isLike() ? 1 : -1)
                .sum();
        ReviewDto reviewDto = new ReviewDto();
        reviewDto.setReviewId(review.getId());
        reviewDto.setContent(review.getContent());
        reviewDto.setPositive(review.isPositive());
        reviewDto.setUserId(review.getUserId());
        reviewDto.setFilmId(review.getFilmId());
        reviewDto.setUseful(useful);
        return reviewDto;
    }
}
