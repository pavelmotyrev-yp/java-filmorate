package ru.yandex.practicum.filmorate.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.yandex.practicum.filmorate.dto.review.NewReviewDto;
import ru.yandex.practicum.filmorate.dto.review.ReviewDto;
import ru.yandex.practicum.filmorate.dto.review.UpdateReviewDto;
import ru.yandex.practicum.filmorate.model.ReviewLike;
import ru.yandex.practicum.filmorate.service.review.ReviewService;

import java.util.List;

@RestController
@RequestMapping("/reviews")
@RequiredArgsConstructor
public class ReviewController {
    private final ReviewService reviewService;

    @PostMapping
    public ResponseEntity<ReviewDto> addReview(@RequestBody @Valid NewReviewDto newReviewDto) {
        ReviewDto reviewDto = reviewService.addReview(newReviewDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(reviewDto);
    }

    @PutMapping
    public ResponseEntity<ReviewDto> updateReview(@RequestBody @Valid UpdateReviewDto updateReviewDto) {
        ReviewDto reviewDto = reviewService.updateReview(updateReviewDto);
        return ResponseEntity.status(HttpStatus.OK).body(reviewDto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReview(@PathVariable Long id) {
        reviewService.deleteReview(id);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReviewDto> getReview(@PathVariable Long id) {
        ReviewDto reviewDto = reviewService.getReviewById(id);
        return ResponseEntity.status(HttpStatus.OK).body(reviewDto);
    }

    @GetMapping
    public ResponseEntity<List<ReviewDto>> getReviews(@RequestParam(required = false) Long filmId,
                                                      @RequestParam(defaultValue = "10") Long count) {
        List<ReviewDto> reviews = reviewService.getReviewsByFilmId(filmId, count);
        return ResponseEntity.status(HttpStatus.OK).body(reviews);
    }

    @PutMapping("/{id}/like/{userId}")
    public ResponseEntity<Void> addLike(@PathVariable Long id, @PathVariable Long userId) {
        ReviewLike reviewLike = new ReviewLike();
        reviewLike.setReviewId(id);
        reviewLike.setUserId(userId);
        reviewLike.setLike(true);
        reviewService.addReviewLike(reviewLike);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @PutMapping("/{id}/dislike/{userId}")
    public ResponseEntity<Void> addDislike(@PathVariable Long id, @PathVariable Long userId) {
        ReviewLike reviewLike = new ReviewLike();
        reviewLike.setReviewId(id);
        reviewLike.setUserId(userId);
        reviewLike.setLike(false);
        reviewService.addReviewLike(reviewLike);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @DeleteMapping({"/{id}/like/{userId}", "/{id}/dislike/{userId}"})
    public ResponseEntity<Void> deleteLike(@PathVariable Long id, @PathVariable Long userId) {
        ReviewLike reviewLike = new ReviewLike();
        reviewLike.setReviewId(id);
        reviewLike.setUserId(userId);
        reviewService.removeReviewLike(reviewLike);
        return ResponseEntity.status(HttpStatus.OK).build();
    }
}
