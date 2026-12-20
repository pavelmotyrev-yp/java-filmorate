package ru.yandex.practicum.filmorate.repository.genre;

import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import ru.yandex.practicum.filmorate.model.Genre;
import ru.yandex.practicum.filmorate.repository.BaseRepository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
@Primary
public class GenreDbStorage extends BaseRepository<Genre> implements GenreStorage {
    public GenreDbStorage(JdbcTemplate jdbcTemplate, GenreRowMapper rowMapper) {
        super(jdbcTemplate, rowMapper);
    }

    public Optional<Genre> getById(long genreId) {
        String query = "SELECT * FROM genres WHERE id = ?";
        return getObject(query, genreId);
    }

    public List<Genre> getAll() {
        String query = "SELECT * FROM genres";
        return getObjects(query);
    }

    public List<Genre> getByIds(List<Long> listGenreId) {
        String placeholders = listGenreId.stream()
                .map(id -> "?")
                .collect(Collectors.joining(","));
        String query = String.format("SELECT * FROM genres WHERE id IN (%s)", placeholders);
        return getObjects(query, listGenreId.toArray());
    }
}
