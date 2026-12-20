package ru.yandex.practicum.filmorate.repository.genre;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.JdbcTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import ru.yandex.practicum.filmorate.model.Genre;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@JdbcTest
@Import({GenreDbStorage.class, GenreRowMapper.class})
class GenreDbStorageTest {

    private final GenreDbStorage genreDbStorage;

    @Autowired
    public GenreDbStorageTest(GenreDbStorage genreDbStorage) {
        this.genreDbStorage = genreDbStorage;
    }

    @Test
    void getById_shouldReturnGenreById() {
        Optional<Genre> found = genreDbStorage.getById(1);

        assertThat(found).isPresent();
        assertThat(found.get().getId()).isEqualTo(1L);
        assertThat(found.get().getName()).isEqualTo("Комедия");
    }

    @Test
    void getAll_shouldReturnAllGenres() {
        List<Genre> genres = genreDbStorage.getAll();

        assertThat(genres).hasSize(6);
    }

    @Test
    void getByIds_shouldReturnGenresByIds() {
        List<Genre> genres = genreDbStorage.getByIds(List.of(1L, 2L, 3L));

        assertThat(genres).hasSize(3);
        assertThat(genres).extracting(Genre::getId).containsExactlyInAnyOrder(1L, 2L, 3L);
    }
}
