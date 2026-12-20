package ru.yandex.practicum.filmorate.repository.film;

import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import ru.yandex.practicum.filmorate.model.Film;
import ru.yandex.practicum.filmorate.model.Genre;
import ru.yandex.practicum.filmorate.repository.BaseRepository;
import ru.yandex.practicum.filmorate.repository.FilmStorage;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
@Primary
public class FilmDbStorage extends BaseRepository<Film> implements FilmStorage {
    private static final String CREATE_FILM_QUERY = "INSERT INTO films (name, description, release_date, duration, mpa_id) VALUES (?, ?, ?, ?, ?)";
    private static final String UPDATE_FILM_QUERY = "UPDATE films SET name = ?, description = ?, release_date = ?, duration = ?, mpa_id = ? WHERE id = ?";
    private static final String ADD_GENRE_QUERY = "INSERT INTO film_genres (film_id, genre_id) VALUES (?, ?)";
    private static final String DELETE_GENRES_QUERY = "DELETE FROM film_genres WHERE film_id = ?";
    private static final String GET_BY_ID_QUERY = "SELECT f.*, " +
            "(SELECT GROUP_CONCAT(fl.user_id) FROM film_likes fl WHERE fl.film_id = f.id) AS likes, " +
            "(SELECT GROUP_CONCAT(fg.genre_id) FROM film_genres fg WHERE fg.film_id = f.id) AS genre_ids, " +
            "(SELECT GROUP_CONCAT(g.name) FROM film_genres fg INNER JOIN genres g ON g.id = fg.genre_id WHERE fg.film_id = f.id) AS genre_names, " +
            "mpas.id AS mpa_id, " +
            "mpas.name AS mpa_name " +
            "FROM films f " +
            "LEFT JOIN mpas ON f.mpa_id = mpas.id " +
            "WHERE f.id = ?";
    private static final String GET_ALL_QUERY = "SELECT f.*, " +
            "(SELECT GROUP_CONCAT(fl.user_id) FROM film_likes fl WHERE fl.film_id = f.id) AS likes, " +
            "(SELECT GROUP_CONCAT(fg.genre_id) FROM film_genres fg WHERE fg.film_id = f.id) AS genre_ids, " +
            "(SELECT GROUP_CONCAT(g.name) FROM film_genres fg INNER JOIN genres g ON g.id = fg.genre_id WHERE fg.film_id = f.id) AS genre_names, " +
            "mpas.id AS mpa_id, " +
            "mpas.name AS mpa_name " +
            "FROM films f " +
            "LEFT JOIN mpas ON f.mpa_id = mpas.id";
    private static final String EXISTS_BY_ID_QUERY = "SELECT EXISTS (SELECT 1 FROM films WHERE id = ?)";
    private static final String ADD_LIKE_QUERY = "INSERT INTO film_likes (user_id, film_id) VALUES (?, ?)";
    private static final String REMOVE_LIKE_QUERY = "DELETE FROM film_likes WHERE user_id = ? AND film_id = ?";
    private static final String GET_MOST_POPULAR_QUERY = "SELECT f.*, " +
            "(SELECT GROUP_CONCAT(fl.user_id) FROM film_likes fl WHERE fl.film_id = f.id) AS likes, " +
            "(SELECT GROUP_CONCAT(fg.genre_id) FROM film_genres fg WHERE fg.film_id = f.id) AS genre_ids, " +
            "(SELECT GROUP_CONCAT(g.name) FROM film_genres fg INNER JOIN genres g ON g.id = fg.genre_id WHERE fg.film_id = f.id) AS genre_names, " +
            "mpas.id AS mpa_id, " +
            "mpas.name AS mpa_name " +
            "FROM films f " +
            "LEFT JOIN mpas ON f.mpa_id = mpas.id " +
            "ORDER BY (SELECT COUNT(*) FROM film_likes fl WHERE fl.film_id = f.id) DESC " +
            "LIMIT ?";

    public FilmDbStorage(JdbcTemplate jdbcTemplate, RowMapper<Film> rowMapper) {
        super(jdbcTemplate, rowMapper);
    }

    @Override
    public Film create(Film film) {
        Long id = createObject(CREATE_FILM_QUERY,
                film.getName(),
                film.getDescription(),
                film.getReleaseDate(),
                film.getDuration(),
                film.getMpa().getId());
        film.setId(id);
        List<Long> genreIds = film.getGenre().stream().map(Genre::getId).toList();
        for (Long genreId : genreIds) {
            updateObject(ADD_GENRE_QUERY, id, genreId);
        }
        return film;
    }

    @Override
    public Film update(long id, Film film) {
        updateObject(UPDATE_FILM_QUERY,
                film.getName(),
                film.getDescription(),
                film.getReleaseDate(),
                film.getDuration(),
                film.getMpa().getId(),
                id);
        updateObject(DELETE_GENRES_QUERY, id);
        List<Long> genreIds = film.getGenre().stream().map(Genre::getId).toList();
        for (Long genreId : genreIds) {
            updateObject(ADD_GENRE_QUERY, id, genreId);
        }
        return film;
    }

    @Override
    public Optional<Film> get(long id) {
        return getObject(GET_BY_ID_QUERY, id);
    }

    @Override
    public Collection<Film> getAll() {
        return getObjects(GET_ALL_QUERY);
    }

    @Override
    public boolean isExist(long id) {
        return isObjectExist(EXISTS_BY_ID_QUERY, id);
    }

    @Override
    public void addLike(long filmId, long userId) {
        updateObject(ADD_LIKE_QUERY, userId, filmId);
    }

    @Override
    public void removeLike(long filmId, long userId) {
        updateObject(REMOVE_LIKE_QUERY, userId, filmId);
    }

    @Override
    public List<Film> getMostPopular(long size) {
        return getObjects(GET_MOST_POPULAR_QUERY, size);
    }
}
