package ru.yandex.practicum.filmorate.repository.film;

import org.junit.jupiter.api.Test;
import ru.yandex.practicum.filmorate.model.Film;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class InMemoryFilmStorageTest {

    @Test
    void getCommonFilmsFiltersByBothUsersAndSortsByAllLikes() {
        InMemoryFilmStorage storage = new InMemoryFilmStorage();
        Film first = storage.create(Film.builder().likes(Set.of(1L, 2L)).build());
        Film popular = storage.create(Film.builder().likes(Set.of(1L, 2L, 3L)).build());
        Film last = storage.create(Film.builder().likes(Set.of(1L, 2L)).build());
        storage.create(Film.builder().likes(Set.of(2L, 3L, 4L)).build());

        assertThat(storage.getCommonFilms(1L, 2L)).containsExactly(popular, first, last);
        assertThat(storage.getCommonFilms(1L, 4L)).isEmpty();
    }
}
