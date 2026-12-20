package ru.yandex.practicum.filmorate.repository.genre;

import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import ru.yandex.practicum.filmorate.model.Genre;
import ru.yandex.practicum.filmorate.repository.BaseRepository;
import ru.yandex.practicum.filmorate.repository.GenreStorage;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
@Primary
public class GenreDbStorage extends BaseRepository<Genre> implements GenreStorage {
    private static final String GET_BY_ID_QUERY = "SELECT * FROM genres WHERE id = ?";
    private static final String GET_BY_MANY_ID_QUERY = "SELECT * FROM genres WHERE id IN (%s)";
    private static final String GET_ALL_QUERY = "SELECT * FROM genres";

    public GenreDbStorage(JdbcTemplate jdbcTemplate, GenreRowMapper rowMapper) {
        super(jdbcTemplate, rowMapper);
    }

    public Optional<Genre> getById(long genreId) {
        return getObject(GET_BY_ID_QUERY, genreId);
    }

    public List<Genre> getAll() {
        return getObjects(GET_ALL_QUERY);
    }

    public List<Genre> getByIds(List<Long> listGenreId) {
        String placeholders = listGenreId.stream()
                .map(id -> "?")
                .collect(Collectors.joining(","));
        String query = String.format(GET_BY_MANY_ID_QUERY, placeholders);
        System.out.println(query);
        return getObjects(query, listGenreId.toArray());
    }
}
