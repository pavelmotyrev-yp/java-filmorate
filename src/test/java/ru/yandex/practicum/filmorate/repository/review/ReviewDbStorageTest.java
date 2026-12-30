package ru.yandex.practicum.filmorate.repository.review;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.JdbcTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import ru.yandex.practicum.filmorate.model.Review;
import ru.yandex.practicum.filmorate.model.ReviewLike;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@JdbcTest
@Import({ReviewDbStorage.class, ReviewRowMapper.class})
class ReviewDbStorageTest {

    private final ReviewDbStorage reviewDbStorage;
    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public ReviewDbStorageTest(ReviewDbStorage reviewDbStorage, JdbcTemplate jdbcTemplate) {
        this.reviewDbStorage = reviewDbStorage;
        this.jdbcTemplate = jdbcTemplate;
    }

    @AfterEach
    void tearDown() {
        jdbcTemplate.execute("DELETE FROM review_likes");
        jdbcTemplate.execute("DELETE FROM reviews");
    }

    @BeforeEach
    void setup() {
        jdbcTemplate.execute("INSERT INTO users (id, email, login, name, birthday) VALUES (1, 'user1@test.ru', 'user1', 'User 1', '2000-01-01')");
        jdbcTemplate.execute("INSERT INTO users (id, email, login, name, birthday) VALUES (2, 'user2@test.ru', 'user2', 'User 2', '2001-01-01')");
        jdbcTemplate.execute("INSERT INTO films (id, name, description, release_date, duration, mpa_id) VALUES (1, 'Film 1', 'Desc 1', '2020-01-01', 120, 1)");
        jdbcTemplate.execute("INSERT INTO films (id, name, description, release_date, duration, mpa_id) VALUES (2, 'Film 2', 'Desc 2', '2021-01-01', 100, 1)");
    }

    @Test
    void create_shouldSaveReview() {
        Review review = Review.builder()
                .content("Great film!")
                .isPositive(true)
                .userId(1L)
                .filmId(1L)
                .build();

        Review created = reviewDbStorage.create(review);

        assertThat(created).isNotNull();
        assertThat(created.getId()).isNotNull();
        assertThat(created.getContent()).isEqualTo("Great film!");
        assertThat(created.isPositive()).isTrue();
        assertThat(created.getUserId()).isEqualTo(1L);
        assertThat(created.getFilmId()).isEqualTo(1L);
    }

    @Test
    void update_shouldUpdateReview() {
        Review review = Review.builder()
                .content("Original content")
                .isPositive(true)
                .userId(1L)
                .filmId(1L)
                .build();

        Review created = reviewDbStorage.create(review);

        Review updated = Review.builder()
                .id(created.getId())
                .content("Updated content")
                .isPositive(false)
                .userId(1L)
                .filmId(1L)
                .build();

        Review result = reviewDbStorage.update(updated);

        assertThat(result).isNotNull();
        assertThat(result.getContent()).isEqualTo("Updated content");
        assertThat(result.isPositive()).isFalse();
    }

    @Test
    void delete_shouldRemoveReview() {
        Review review = Review.builder()
                .content("Test review")
                .isPositive(true)
                .userId(1L)
                .filmId(1L)
                .build();

        Review created = reviewDbStorage.create(review);

        reviewDbStorage.delete(created.getId());

        assertThatThrownBy(() -> reviewDbStorage.getById(created.getId()))
                .isInstanceOf(ru.yandex.practicum.filmorate.exception.NotFoundException.class);
    }

    @Test
    void getById_shouldReturnReviewById() {
        Review review = Review.builder()
                .content("Test review")
                .isPositive(true)
                .userId(1L)
                .filmId(1L)
                .build();

        Review created = reviewDbStorage.create(review);

        Optional<Review> found = reviewDbStorage.getById(created.getId());

        assertThat(found).isPresent();
        assertThat(found.get().getId()).isEqualTo(created.getId());
        assertThat(found.get().getContent()).isEqualTo("Test review");
    }

    @Test
    void isExist_shouldReturnTrueForExistingReview() {
        Review review = Review.builder()
                .content("Test review")
                .isPositive(true)
                .userId(1L)
                .filmId(1L)
                .build();

        Review created = reviewDbStorage.create(review);

        boolean exists = reviewDbStorage.isExist(created.getId());

        assertThat(exists).isTrue();
    }

    @Test
    void isExist_shouldReturnFalseForNonExistingReview() {
        boolean exists = reviewDbStorage.isExist(999L);

        assertThat(exists).isFalse();
    }

    @Test
    void getByFilmId_shouldReturnReviewsForFilm() {
        Review review1 = Review.builder()
                .content("Review 1")
                .isPositive(true)
                .userId(1L)
                .filmId(1L)
                .build();
        Review review2 = Review.builder()
                .content("Review 2")
                .isPositive(false)
                .userId(2L)
                .filmId(1L)
                .build();
        Review review3 = Review.builder()
                .content("Review 3")
                .isPositive(true)
                .userId(1L)
                .filmId(2L)
                .build();

        reviewDbStorage.create(review1);
        reviewDbStorage.create(review2);
        reviewDbStorage.create(review3);

        List<Review> reviews = reviewDbStorage.getByFilmId(1L, 10);

        assertThat(reviews).hasSize(2);
    }

    @Test
    void addLike_shouldAddLikeToReview() {
        Review review = Review.builder()
                .content("Test review")
                .isPositive(true)
                .userId(1L)
                .filmId(1L)
                .build();

        Review created = reviewDbStorage.create(review);

        ReviewLike like = new ReviewLike();
        like.setReviewId(created.getId());
        like.setUserId(1L);
        like.setLike(true);

        reviewDbStorage.addLike(like);

        Optional<Review> found = reviewDbStorage.getById(created.getId());
        assertThat(found).isPresent();
        assertThat(found.get().getLikes()).hasSize(1);
        assertThat(found.get().getLikes().get(0).isLike()).isTrue();
    }

    @Test
    void addDislike_shouldAddDislikeToReview() {
        Review review = Review.builder()
                .content("Test review")
                .isPositive(true)
                .userId(1L)
                .filmId(1L)
                .build();

        Review created = reviewDbStorage.create(review);

        ReviewLike dislike = new ReviewLike();
        dislike.setReviewId(created.getId());
        dislike.setUserId(1L);
        dislike.setLike(false);

        reviewDbStorage.addLike(dislike);

        Optional<Review> found = reviewDbStorage.getById(created.getId());
        assertThat(found).isPresent();
        assertThat(found.get().getLikes()).hasSize(1);
        assertThat(found.get().getLikes().get(0).isLike()).isFalse();
    }

    @Test
    void addLike_shouldUpdateExistingLike() {
        Review review = Review.builder()
                .content("Test review")
                .isPositive(true)
                .userId(1L)
                .filmId(1L)
                .build();

        Review created = reviewDbStorage.create(review);

        ReviewLike like = new ReviewLike();
        like.setReviewId(created.getId());
        like.setUserId(1L);
        like.setLike(true);

        reviewDbStorage.addLike(like);

        like.setLike(false);
        reviewDbStorage.addLike(like);

        Optional<Review> found = reviewDbStorage.getById(created.getId());
        assertThat(found).isPresent();
        assertThat(found.get().getLikes()).hasSize(1);
        assertThat(found.get().getLikes().get(0).isLike()).isFalse();
    }

    @Test
    void removeLike_shouldRemoveLikeFromReview() {
        Review review = Review.builder()
                .content("Test review")
                .isPositive(true)
                .userId(1L)
                .filmId(1L)
                .build();

        Review created = reviewDbStorage.create(review);

        ReviewLike like = new ReviewLike();
        like.setReviewId(created.getId());
        like.setUserId(1L);
        like.setLike(true);

        reviewDbStorage.addLike(like);
        reviewDbStorage.removeLike(like);

        Optional<Review> found = reviewDbStorage.getById(created.getId());
        assertThat(found).isPresent();
        assertThat(found.get().getLikes()).isEmpty();
    }

    @Test
    void getByFilmId_withSizeLimit_shouldReturnLimitedReviews() {
        Review review1 = Review.builder()
                .content("Review 1")
                .isPositive(true)
                .userId(1L)
                .filmId(1L)
                .build();
        Review review2 = Review.builder()
                .content("Review 2")
                .isPositive(false)
                .userId(2L)
                .filmId(1L)
                .build();

        reviewDbStorage.create(review1);
        reviewDbStorage.create(review2);

        List<Review> reviews = reviewDbStorage.getByFilmId(1L, 1);

        assertThat(reviews).hasSize(1);
    }
}
