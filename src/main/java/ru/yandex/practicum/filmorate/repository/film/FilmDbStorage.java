package ru.yandex.practicum.filmorate.repository.film;

import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowCallbackHandler;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import ru.yandex.practicum.filmorate.model.Director;
import ru.yandex.practicum.filmorate.model.DirectorFilmSort;
import ru.yandex.practicum.filmorate.model.Film;
import ru.yandex.practicum.filmorate.model.Genre;
import ru.yandex.practicum.filmorate.repository.BaseRepository;
import ru.yandex.practicum.filmorate.model.FilmSearchField;
import java.util.Set;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
@Primary
public class FilmDbStorage extends BaseRepository<Film>
        implements FilmStorage {

    public FilmDbStorage(JdbcTemplate jdbcTemplate,
                         RowMapper<Film> rowMapper) {
        super(jdbcTemplate, rowMapper);
    }

    @Override
    @Transactional
    public Film create(Film film) {
        String query = """
                INSERT INTO films
                (name, description, release_date, duration, mpa_id)
                VALUES (?, ?, ?, ?, ?)
                """;

        Long id = createObject(
                query,
                film.getName(),
                film.getDescription(),
                film.getReleaseDate(),
                film.getDuration(),
                film.getMpa().getId()
        );

        film.setId(id);

        List<Long> genreIds = film.getGenre().stream()
                .map(Genre::getId)
                .toList();

        String insertGenreQuery =
                "INSERT INTO film_genres (film_id, genre_id) VALUES (?, ?)";

        for (Long genreId : genreIds) {
            updateObject(insertGenreQuery, id, genreId);
        }

        replaceDirectors(id, film.getDirectors());

        return film;
    }

    @Override
    @Transactional
    public Film update(long id, Film film) {
        String updateQuery = """
                UPDATE films
                SET name = ?,
                    description = ?,
                    release_date = ?,
                    duration = ?,
                    mpa_id = ?
                WHERE id = ?
                """;

        updateObject(
                updateQuery,
                film.getName(),
                film.getDescription(),
                film.getReleaseDate(),
                film.getDuration(),
                film.getMpa().getId(),
                id
        );

        String deleteGenresQuery =
                "DELETE FROM film_genres WHERE film_id = ?";

        updateObject(deleteGenresQuery, id);

        List<Long> genreIds = film.getGenre().stream()
                .map(Genre::getId)
                .toList();

        String genreQuery =
                "INSERT INTO film_genres (film_id, genre_id) VALUES (?, ?)";

        for (Long genreId : genreIds) {
            updateObject(genreQuery, id, genreId);
        }

        replaceDirectors(id, film.getDirectors());

        return film;
    }

    @Override
    public List<Film> search(String query, Set<FilmSearchField> fields) {
        List<String> conditions = new ArrayList<>();
        List<String> parameters = new ArrayList<>();

        if (fields.contains(FilmSearchField.TITLE)) {
            conditions.add("LOCATE(LOWER(?), LOWER(f.name)) > 0");
            parameters.add(query);
        }

        if (fields.contains(FilmSearchField.DIRECTOR)) {
            conditions.add("""
                    EXISTS (
                        SELECT 1
                        FROM film_directors fd
                        JOIN directors d ON d.id = fd.director_id
                        WHERE fd.film_id = f.id
                          AND LOCATE(LOWER(?), LOWER(d.name)) > 0
                    )
                    """);

            parameters.add(query);
        }

        if (conditions.isEmpty()) {
            return List.of();
        }

        String suffix = "WHERE ("
                + String.join(" OR ", conditions)
                + ") "
                + """
                ORDER BY (
                    SELECT COUNT(*)
                    FROM film_likes fl
                    WHERE fl.film_id = f.id
                ) DESC, f.id ASC
                """;

        return findFilms(suffix, parameters.toArray());
    }

    @Override
    public Optional<Film> get(long id) {
        return findFilms("WHERE f.id = ?", id)
                .stream()
                .findFirst();
    }

    @Override
    public Collection<Film> getAll() {
        return findFilms("");
    }

    @Override
    public List<Film> getCommonFilms(long userId, long friendId) {
        String query = """
                SELECT f.*, m.name AS mpa_name, GROUP_CONCAT(fl.user_id) AS likes,
                       (SELECT GROUP_CONCAT(fg.genre_id ORDER BY fg.genre_id)
                        FROM film_genres fg WHERE fg.film_id = f.id) AS genre_ids,
                       (SELECT GROUP_CONCAT(g.name ORDER BY g.id)
                        FROM film_genres fg JOIN genres g ON g.id = fg.genre_id
                        WHERE fg.film_id = f.id) AS genre_names
                FROM films f
                JOIN mpas m ON m.id = f.mpa_id
                JOIN film_likes fl ON fl.film_id = f.id
                WHERE f.id IN (
                    SELECT film_id FROM film_likes WHERE user_id = ?
                    INTERSECT
                    SELECT film_id FROM film_likes WHERE user_id = ?
                )
                GROUP BY f.id, m.name
                ORDER BY COUNT(*) DESC, f.id
                """;

        List<Film> films = getObjects(query, userId, friendId);
        loadDirectors(films);

        return films;
    }

    @Override
    public boolean isExist(long id) {
        String query =
                "SELECT EXISTS (SELECT 1 FROM films WHERE id = ?)";

        return isObjectExist(query, id);
    }

    @Override
    public void addLike(long filmId, long userId) {
        String query =
                "INSERT INTO film_likes (user_id, film_id) VALUES (?, ?)";

        updateObject(query, userId, filmId);
    }

    @Override
    public void removeLike(long filmId, long userId) {
        String query =
                "DELETE FROM film_likes WHERE user_id = ? AND film_id = ?";

        updateObject(query, userId, filmId);
    }

    @Override
    public List<Film> getMostPopular(long size) {
        return findFilms("""
                ORDER BY (
                    SELECT COUNT(*)
                    FROM film_likes fl
                    WHERE fl.film_id = f.id
                ) DESC, f.id ASC
                LIMIT ?
                """, size);
    }

    @Override
    public List<Film> getFilmsByDirector(long directorId,
                                         DirectorFilmSort sortBy) {

        String orderBy = switch (sortBy) {

            case YEAR -> """
                    ORDER BY f.release_date ASC, f.id ASC
                    """;

            case LIKES -> """
                    ORDER BY (
                        SELECT COUNT(*)
                        FROM film_likes fl
                        WHERE fl.film_id = f.id
                    ) DESC, f.id ASC
                    """;
        };

        return findFilms("""
                WHERE EXISTS (
                    SELECT 1
                    FROM film_directors fd
                    WHERE fd.film_id = f.id
                      AND fd.director_id = ?
                )
                """ + orderBy, directorId);
    }

    private List<Film> findFilms(String suffix, Object... args) {

        String query = """
                SELECT f.*,

                       (SELECT GROUP_CONCAT(fl.user_id)
                        FROM film_likes fl
                        WHERE fl.film_id = f.id) AS likes,

                       (SELECT GROUP_CONCAT(fg.genre_id ORDER BY fg.genre_id)
                        FROM film_genres fg
                        WHERE fg.film_id = f.id) AS genre_ids,

                       (SELECT GROUP_CONCAT(g.name ORDER BY fg.genre_id)
                        FROM film_genres fg
                        JOIN genres g ON g.id = fg.genre_id
                        WHERE fg.film_id = f.id) AS genre_names,

                       mpas.id AS mpa_id,
                       mpas.name AS mpa_name

                FROM films f
                LEFT JOIN mpas ON f.mpa_id = mpas.id
                """ + suffix;

        List<Film> films = getObjects(query, args);

        loadDirectors(films);

        return films;
    }

    private void replaceDirectors(long filmId,
                                  List<Director> directors) {

        updateObject(
                "DELETE FROM film_directors WHERE film_id = ?",
                filmId
        );

        if (directors == null) {
            return;
        }

        List<Long> directorIds = directors.stream()
                .map(Director::getId)
                .distinct()
                .toList();

        for (Long directorId : directorIds) {

            updateObject(
                    "INSERT INTO film_directors (film_id, director_id) VALUES (?, ?)",
                    filmId,
                    directorId
            );
        }
    }

    private void loadDirectors(List<Film> films) {

        if (films.isEmpty()) {
            return;
        }

        Map<Long, Film> filmsById = new HashMap<>();

        for (Film film : films) {
            film.setDirectors(new ArrayList<>());
            filmsById.put(film.getId(), film);
        }

        String placeholders = String.join(
                ", ",
                Collections.nCopies(filmsById.size(), "?")
        );

        String query = """
                SELECT fd.film_id, d.id, d.name
                FROM film_directors fd
                JOIN directors d ON d.id = fd.director_id
                WHERE fd.film_id IN (%s)
                ORDER BY fd.film_id, d.id
                """.formatted(placeholders);

        getJdbcTemplate().query(query, (RowCallbackHandler) rs -> {

            Film film = filmsById.get(rs.getLong("film_id"));

            film.getDirectors().add(
                    new Director(
                            rs.getLong("id"),
                            rs.getString("name")
                    )
            );

        }, filmsById.keySet().toArray());
    }
}