package ru.yandex.practicum.filmorate.dto.review;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@NoArgsConstructor
@ToString
public class ReviewDto {
    private Long reviewId;
    private String content;
    private boolean isPositive;
    private long userId;
    private long filmId;
    private long useful;
}
