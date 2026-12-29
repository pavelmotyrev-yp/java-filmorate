package ru.yandex.practicum.filmorate.repository.review;

import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import ru.yandex.practicum.filmorate.model.Review;
import ru.yandex.practicum.filmorate.model.ReviewLike;
import ru.yandex.practicum.filmorate.repository.BaseRepository;

import java.util.List;
import java.util.Optional;

@Repository
@Primary
public class ReviewDbStorage extends BaseRepository<Review> implements ReviewStorage {
    public ReviewDbStorage(RowMapper<Review> rowMapper, JdbcTemplate jdbcTemplate) {
        super(jdbcTemplate, rowMapper);
    }

    @Override
    public Review create(Review review) {
        String query = "INSERT INTO reviews (content, is_positive, user_id, film_id) VALUES (?, ?, ?, ?)";
        Long id = createObject(query,
                review.getContent(),
                review.isPositive(),
                review.getUserId(),
                review.getFilmId());
        review.setId(id);
        return review;
    }

    @Override
    public Review update(Review review) {
        String query = "UPDATE reviews SET content = ?, is_positive = ?, user_id = ?, film_id = ? WHERE id = ?";
        updateObject(query,
                review.getContent(),
                review.isPositive(),
                review.getUserId(),
                review.getFilmId(),
                review.getId());
        return review;
    }

    @Override
    public void delete(long reviewId) {
        updateObject("DELETE FROM reviews WHERE id = ?", reviewId);
    }

    @Override
    public Optional<Review> getById(long reviewId) {
        String query = "SELECT r.*, " +
                "(SELECT GROUP_CONCAT(rl.review_id || ',' || rl.user_id || ',' || rl.is_like) FROM review_likes rl WHERE rl.review_id = r.id) AS likes " +
                "FROM reviews r " +
                "WHERE r.id = ?";
        return getObject(query, reviewId);
    }

    @Override
    public List<Review> getByFilmId(Long filmId, long size) {
        String query = "SELECT r.*, " +
                "(SELECT GROUP_CONCAT(rl.review_id || ',' || rl.user_id || ',' || rl.is_like) FROM review_likes rl WHERE rl.review_id = r.id) AS likes " +
                "FROM reviews r ";
        if (filmId != null) {
            query += "WHERE r.film_id = ? ";
        }
        query += "ORDER BY r.id ASC LIMIT ?";
        if (filmId != null) {
            return getObjects(query, filmId, size);
        }
        return getObjects(query, size);
    }

    @Override
    public void addLike(ReviewLike like) {
        String query = "MERGE INTO review_likes (review_id, user_id, is_like) KEY (review_id, user_id) " +
                "VALUES (?, ?, ?)";
        updateObject(query,
                like.getReviewId(),
                like.getUserId(),
                like.isLike());
    }

    @Override
    public void removeLike(ReviewLike like) {
        updateObject("DELETE FROM review_likes WHERE review_id = ? AND user_id = ?",
                like.getReviewId(),
                like.getUserId());
    }

    @Override
    public boolean isExist(long reviewId) {
        String query = "SELECT EXISTS (SELECT 1 FROM reviews WHERE id = ?)";
        return isObjectExist(query, reviewId);
    }
}
