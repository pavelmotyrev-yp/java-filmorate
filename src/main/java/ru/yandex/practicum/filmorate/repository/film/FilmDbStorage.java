package ru.yandex.practicum.filmorate.repository.film;

import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import ru.yandex.practicum.filmorate.model.Film;
import ru.yandex.practicum.filmorate.model.Genre;
import ru.yandex.practicum.filmorate.repository.BaseRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
@Primary
public class FilmDbStorage extends BaseRepository<Film> implements FilmStorage {

    public FilmDbStorage(JdbcTemplate jdbcTemplate, RowMapper<Film> rowMapper) {
        super(jdbcTemplate, rowMapper);
    }

    @Override
    public Film create(Film film) {
        String query = "INSERT INTO films (name, description, release_date, duration, mpa_id) VALUES (?, ?, ?, ?, ?)";
        Long id = createObject(query,
                film.getName(),
                film.getDescription(),
                film.getReleaseDate(),
                film.getDuration(),
                film.getMpa().getId());
        film.setId(id);
        List<Long> genreIds = film.getGenre().stream().map(Genre::getId).toList();
        String insertGenreQuery = "INSERT INTO film_genres (film_id, genre_id) VALUES (?, ?)";
        for (Long genreId : genreIds) {
            updateObject(insertGenreQuery, id, genreId);
        }
        return film;
    }

    @Override
    public Film update(long id, Film film) {
        String updateQuery = "UPDATE films SET name = ?, description = ?, release_date = ?, duration = ?, mpa_id = ? " +
                "WHERE id = ?";
        updateObject(updateQuery,
                film.getName(),
                film.getDescription(),
                film.getReleaseDate(),
                film.getDuration(),
                film.getMpa().getId(),
                id);
        String deleteGenresQuery = "DELETE FROM film_genres WHERE film_id = ?";
        updateObject(deleteGenresQuery, id);
        List<Long> genreIds = film.getGenre().stream().map(Genre::getId).toList();
        String genreQuery = "INSERT INTO film_genres (film_id, genre_id) VALUES (?, ?)";
        for (Long genreId : genreIds) {
            updateObject(genreQuery, id, genreId);
        }
        return film;
    }

    @Override
    public Optional<Film> get(long id) {
        String query = "SELECT f.*, " +
                "(SELECT GROUP_CONCAT(fl.user_id) FROM film_likes fl WHERE fl.film_id = f.id) AS likes, " +
                "(SELECT GROUP_CONCAT(fg.genre_id) FROM film_genres fg WHERE fg.film_id = f.id) AS genre_ids, " +
                "(SELECT GROUP_CONCAT(g.name) FROM film_genres fg INNER JOIN genres g ON g.id = fg.genre_id WHERE fg.film_id = f.id) AS genre_names, " +
                "mpas.id AS mpa_id, " +
                "mpas.name AS mpa_name " +
                "FROM films f " +
                "LEFT JOIN mpas ON f.mpa_id = mpas.id " +
                "WHERE f.id = ?";
        return getObject(query, id);
    }

    @Override
    public Collection<Film> getAll() {
        String query = "SELECT f.*, " +
                "(SELECT GROUP_CONCAT(fl.user_id) FROM film_likes fl WHERE fl.film_id = f.id) AS likes, " +
                "(SELECT GROUP_CONCAT(fg.genre_id) FROM film_genres fg WHERE fg.film_id = f.id) AS genre_ids, " +
                "(SELECT GROUP_CONCAT(g.name) FROM film_genres fg INNER JOIN genres g ON g.id = fg.genre_id WHERE fg.film_id = f.id) AS genre_names, " +
                "mpas.id AS mpa_id, " +
                "mpas.name AS mpa_name " +
                "FROM films f " +
                "LEFT JOIN mpas ON f.mpa_id = mpas.id";
        return getObjects(query);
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
        return getObjects(query, userId, friendId);
    }

    @Override
    public boolean isExist(long id) {
        String query = "SELECT EXISTS (SELECT 1 FROM films WHERE id = ?)";
        return isObjectExist(query, id);
    }

    @Override
    public void addLike(long filmId, long userId) {
        String query = "INSERT INTO film_likes (user_id, film_id) VALUES (?, ?)";
        updateObject(query, userId, filmId);
    }

    @Override
    public void removeLike(long filmId, long userId) {
        String query = "DELETE FROM film_likes WHERE user_id = ? AND film_id = ?";
        updateObject(query, userId, filmId);
    }

    @Override
    public List<Film> getMostPopular(long size) {
        String query = "SELECT f.*, " +
                "(SELECT GROUP_CONCAT(fl.user_id) FROM film_likes fl WHERE fl.film_id = f.id) AS likes, " +
                "(SELECT GROUP_CONCAT(fg.genre_id) FROM film_genres fg WHERE fg.film_id = f.id) AS genre_ids, " +
                "(SELECT GROUP_CONCAT(g.name) FROM film_genres fg INNER JOIN genres g ON g.id = fg.genre_id WHERE fg.film_id = f.id) AS genre_names, " +
                "mpas.id AS mpa_id, " +
                "mpas.name AS mpa_name " +
                "FROM films f " +
                "LEFT JOIN mpas ON f.mpa_id = mpas.id " +
                "ORDER BY (SELECT COUNT(*) FROM film_likes fl WHERE fl.film_id = f.id) DESC " +
                "LIMIT ?";
        return getObjects(query, size);
    }

    @Override
    public void delete(long id) {
        String query = "DELETE FROM films WHERE id = ?";
        updateObject(query, id);
    }
}
