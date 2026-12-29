package ru.yandex.practicum.filmorate.dto.review;

import lombok.experimental.UtilityClass;
import ru.yandex.practicum.filmorate.model.Review;

import java.util.ArrayList;

@UtilityClass
public class ReviewMapper {
    public static ReviewDto toReviewDto(Review review) {
        long useful = review.getLikes().stream()
                .mapToLong(like -> like.isLike() ? 1 : -1)
                .sum();
        ReviewDto reviewDto = new ReviewDto();
        reviewDto.setReviewId(review.getId());
        reviewDto.setContent(review.getContent());
        reviewDto.setIsPositive(review.isPositive());
        reviewDto.setUserId(review.getUserId());
        reviewDto.setFilmId(review.getFilmId());
        reviewDto.setUseful(useful);
        return reviewDto;
    }

    public static Review toReview(NewReviewDto newReviewDto) {
        return Review.builder()
                .content(newReviewDto.getContent())
                .isPositive(newReviewDto.getIsPositive())
                .userId(newReviewDto.getUserId())
                .filmId(newReviewDto.getFilmId())
                .likes(new ArrayList<>())
                .build();
    }

    public static Review toReview(UpdateReviewDto updateReviewDto, Review review) {
        if (updateReviewDto.getContent() != null) {
            review.setContent(updateReviewDto.getContent());
        }
        if (updateReviewDto.getIsPositive() != null) {
            review.setPositive(updateReviewDto.getIsPositive());
        }
        return review;
    }
}
