package ru.yandex.practicum.filmorate.repository.review;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;
import ru.yandex.practicum.filmorate.model.Review;
import ru.yandex.practicum.filmorate.model.ReviewLike;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@Component
public class ReviewRowMapper implements RowMapper<Review> {

    @Override
    public Review mapRow(ResultSet rs, int rowNum) throws SQLException {
        Review.ReviewBuilder builder = Review.builder()
                .id(rs.getLong("id"))
                .content(rs.getString("content"))
                .isPositive(rs.getBoolean("is_positive"))
                .userId(rs.getLong("user_id"))
                .filmId(rs.getLong("film_id"));

        String likesStr = rs.getString("likes");
        if (likesStr != null && !likesStr.isEmpty()) {
            List<ReviewLike> likes = getLikes(likesStr);
            builder.likes(likes);
        } else {
            builder.likes(new ArrayList<>());
        }

        return builder.build();
    }

    private List<ReviewLike> getLikes(String likesStr) {
        List<ReviewLike> likes = new ArrayList<>();
        String[] parts = likesStr.split(";");
        for (String part : parts) {
            String[] fields = part.split(",");
            long reviewId = Long.parseLong(fields[0].trim());
            long userId = Long.parseLong(fields[1].trim());
            boolean isLike = Boolean.parseBoolean(fields[2].trim());
            ReviewLike like = new ReviewLike();
            like.setReviewId(reviewId);
            like.setUserId(userId);
            like.setLike(isLike);
            likes.add(like);
        }
        return likes;
    }
}
