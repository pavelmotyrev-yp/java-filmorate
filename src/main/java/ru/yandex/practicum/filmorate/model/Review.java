package ru.yandex.practicum.filmorate.model;

import lombok.*;

@Getter
@Setter
@EqualsAndHashCode
@ToString
@Builder
public class Review {
    private Long id;
    private String content;
    private boolean isPositive;
    private long userId;
    private long filmId;
    private long useful;
}
