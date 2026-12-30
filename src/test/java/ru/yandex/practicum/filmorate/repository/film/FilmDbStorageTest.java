package ru.yandex.practicum.filmorate.repository.film;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.JdbcTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import ru.yandex.practicum.filmorate.model.Film;
import ru.yandex.practicum.filmorate.model.Genre;
import ru.yandex.practicum.filmorate.model.Mpa;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@JdbcTest
@Import({FilmDbStorage.class, FilmRowMapper.class})
class FilmDbStorageTest {

    private final FilmDbStorage filmDbStorage;
    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public FilmDbStorageTest(FilmDbStorage filmDbStorage, JdbcTemplate jdbcTemplate) {
        this.filmDbStorage = filmDbStorage;
        this.jdbcTemplate = jdbcTemplate;
    }

    @AfterEach
    void tearDown() {
        jdbcTemplate.execute("DELETE FROM film_genres");
        jdbcTemplate.execute("DELETE FROM film_likes");
        jdbcTemplate.execute("DELETE FROM films");
    }

    @Test
    void create_shouldSaveFilmWithMpaAndGenres() {
        Mpa mpa = new Mpa(1L, "PG-13");
        List<Genre> genres = List.of(new Genre(1L, "Comedy"), new Genre(5L, "Animation"));
        Film film = Film.builder()
                .name("Test Film")
                .description("Test Description")
                .releaseDate(LocalDate.of(2020, 1, 1))
                .duration(120L)
                .mpa(mpa)
                .genre(genres)
                .build();

        Film created = filmDbStorage.create(film);

        assertThat(created).isNotNull();
        assertThat(created.getId()).isNotNull();
        assertThat(created.getMpa()).isEqualTo(mpa);
        assertThat(created.getGenre()).isEqualTo(genres);
    }

    @Test
    void update_shouldUpdateFilmWithMpaAndGenres() {
        Mpa mpa = new Mpa(1L, "PG-13");
        List<Genre> genres = List.of(new Genre(1L, "Comedy"));
        Film film = Film.builder()
                .name("Test Film")
                .description("Test Description")
                .releaseDate(LocalDate.of(2020, 1, 1))
                .duration(120L)
                .mpa(mpa)
                .genre(genres)
                .build();

        Film created = filmDbStorage.create(film);

        Mpa newMpa = new Mpa(2L, "R");
        List<Genre> newGenres = List.of(new Genre(2L, "Drama"));
        Film updatedFilm = Film.builder()
                .id(created.getId())
                .name("Updated Film")
                .description("Updated Description")
                .releaseDate(LocalDate.of(2021, 1, 1))
                .duration(150L)
                .mpa(newMpa)
                .genre(newGenres)
                .build();

        Film result = filmDbStorage.update(created.getId(), updatedFilm);

        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("Updated Film");
        assertThat(result.getMpa()).isEqualTo(newMpa);
        assertThat(result.getGenre()).isEqualTo(newGenres);
    }

    @Test
    void get_shouldReturnFilmById() {
        Mpa mpa = new Mpa(1L, "PG-13");
        Film film = Film.builder()
                .name("Test Film")
                .description("Test Description")
                .releaseDate(LocalDate.of(2020, 1, 1))
                .duration(120L)
                .mpa(mpa)
                .genre(new ArrayList<>())
                .build();

        Film created = filmDbStorage.create(film);

        Optional<Film> found = filmDbStorage.get(created.getId());

        assertThat(found).isPresent();
        assertThat(found.get().getId()).isEqualTo(created.getId());
        assertThat(found.get().getName()).isEqualTo("Test Film");
    }

    @Test
    void getAll_shouldReturnAllFilms() {
        Mpa mpa = new Mpa(1L, "PG-13");
        Film film1 = Film.builder()
                .name("Film 1")
                .description("Desc 1")
                .releaseDate(LocalDate.of(2020, 1, 1))
                .duration(120L)
                .mpa(mpa)
                .genre(new ArrayList<>())
                .build();
        Film film2 = Film.builder()
                .name("Film 2")
                .description("Desc 2")
                .releaseDate(LocalDate.of(2021, 1, 1))
                .duration(100L)
                .mpa(mpa)
                .genre(new ArrayList<>())
                .build();

        filmDbStorage.create(film1);
        filmDbStorage.create(film2);

        List<Film> films = new ArrayList<>(filmDbStorage.getAll());

        assertThat(films).hasSize(2);
    }

    @Test
    void isExist_shouldReturnTrueForExistingFilm() {
        Mpa mpa = new Mpa(1L, "PG-13");
        Film film = Film.builder()
                .name("Test Film")
                .description("Test Description")
                .releaseDate(LocalDate.of(2020, 1, 1))
                .duration(120L)
                .mpa(mpa)
                .genre(new ArrayList<>())
                .build();

        Film created = filmDbStorage.create(film);

        boolean exists = filmDbStorage.isExist(created.getId());

        assertThat(exists).isTrue();
    }

    @Test
    void isExist_shouldReturnFalseForNonExistingFilm() {
        boolean exists = filmDbStorage.isExist(999L);

        assertThat(exists).isFalse();
    }

    @Test
    void addLike_shouldAddLikeToFilm() {
        jdbcTemplate.execute("INSERT INTO users (id, email, login, name, birthday) VALUES (1, 'test@test.ru', 'testLogin', 'Test Name', '2000-01-01')");
        Mpa mpa = new Mpa(1L, "PG-13");
        Film film = Film.builder()
                .name("Test Film")
                .description("Test Description")
                .releaseDate(LocalDate.of(2020, 1, 1))
                .duration(120L)
                .mpa(mpa)
                .genre(new ArrayList<>())
                .build();

        Film created = filmDbStorage.create(film);

        filmDbStorage.addLike(created.getId(), 1L);

        Optional<Film> found = filmDbStorage.get(created.getId());
        assertThat(found).isPresent();
        assertThat(found.get().getLikes()).contains(1L);
    }

    @Test
    void removeLike_shouldRemoveLikeFromFilm() {
        jdbcTemplate.execute("INSERT INTO users (id, email, login, name, birthday) VALUES (1, 'test@test.ru', 'testLogin', 'Test Name', '2000-01-01')");
        Mpa mpa = new Mpa(1L, "PG-13");
        Film film = Film.builder()
                .name("Test Film")
                .description("Test Description")
                .releaseDate(LocalDate.of(2020, 1, 1))
                .duration(120L)
                .mpa(mpa)
                .genre(new ArrayList<>())
                .build();

        Film created = filmDbStorage.create(film);

        filmDbStorage.addLike(created.getId(), 1L);
        filmDbStorage.removeLike(created.getId(), 1L);

        Optional<Film> found = filmDbStorage.get(created.getId());
        assertThat(found).isPresent();
        assertThat(found.get().getLikes()).doesNotContain(1L);
    }

    @Test
    void getMostPopular_shouldReturnFilmsSortedByLikes() {
        jdbcTemplate.execute("INSERT INTO users (id, email, login, name, birthday) VALUES (1, 'user1@test.ru', 'user1Login', 'User 1', '2000-01-01')");
        jdbcTemplate.execute("INSERT INTO users (id, email, login, name, birthday) VALUES (2, 'user2@test.ru', 'user2Login', 'User 2', '2001-01-01')");
        Mpa mpa = new Mpa(1L, "PG-13");
        Film film1 = Film.builder()
                .name("Film 1")
                .description("Desc 1")
                .releaseDate(LocalDate.of(2020, 1, 1))
                .duration(120L)
                .mpa(mpa)
                .genre(new ArrayList<>())
                .build();
        Film film2 = Film.builder()
                .name("Film 2")
                .description("Desc 2")
                .releaseDate(LocalDate.of(2021, 1, 1))
                .duration(100L)
                .mpa(mpa)
                .genre(new ArrayList<>())
                .build();

        Film created1 = filmDbStorage.create(film1);
        Film created2 = filmDbStorage.create(film2);

        filmDbStorage.addLike(created1.getId(), 1L);
        filmDbStorage.addLike(created1.getId(), 2L);
        filmDbStorage.addLike(created2.getId(), 1L);

        List<Film> popular = filmDbStorage.getMostPopular(10);

        assertThat(popular).hasSize(2);
        assertThat(popular.get(0).getId()).isEqualTo(created1.getId());
    }

    @Test
    void delete_shouldRemoveFilmAndRelatedRecords() {
        jdbcTemplate.execute("INSERT INTO users (id, email, login, name, birthday) VALUES (1, 'test@test.ru', 'testLogin', 'Test Name', '2000-01-01')");
        Mpa mpa = new Mpa(1L, "PG-13");
        List<Genre> genres = List.of(new Genre(1L, "Comedy"));
        Film film = Film.builder()
                .name("Film to delete")
                .description("Desc")
                .releaseDate(LocalDate.of(2020, 1, 1))
                .duration(120L)
                .mpa(mpa)
                .genre(genres)
                .build();

        Film created = filmDbStorage.create(film);
        filmDbStorage.addLike(created.getId(), 1L);

        filmDbStorage.delete(created.getId());

        assertThat(filmDbStorage.isExist(created.getId())).isFalse();
    }
}
