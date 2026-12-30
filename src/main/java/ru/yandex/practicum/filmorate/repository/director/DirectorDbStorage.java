package ru.yandex.practicum.filmorate.repository.director;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import ru.yandex.practicum.filmorate.exception.DirectorNotFoundException;
import ru.yandex.practicum.filmorate.model.Director;
import ru.yandex.practicum.filmorate.repository.BaseRepository;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Repository
public class DirectorDbStorage extends BaseRepository<Director>
        implements DirectorStorage {

    public DirectorDbStorage(JdbcTemplate jdbcTemplate,
                             DirectorRowMapper rowMapper) {
        super(jdbcTemplate, rowMapper);
    }

    @Override
    public Director create(Director director) {
        long id = createObject(
                "INSERT INTO directors (name) VALUES (?)",
                director.getName()
        );

        return new Director(id, director.getName());
    }

    @Override
    public Director update(Director director) {
        int updated = getJdbcTemplate().update(
                "UPDATE directors SET name = ? WHERE id = ?",
                director.getName(),
                director.getId()
        );

        if (updated == 0) {
            throw new DirectorNotFoundException(
                    "Режиссёр не найден по ID=" + director.getId()
            );
        }

        return director;
    }

    @Override
    public Optional<Director> getById(long id) {
        return getObjects(
                "SELECT id, name FROM directors WHERE id = ?",
                id
        ).stream().findFirst();
    }

    @Override
    public List<Director> getByIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }

        String placeholders = String.join(
                ", ",
                Collections.nCopies(ids.size(), "?")
        );

        String query = """
                SELECT id, name
                FROM directors
                WHERE id IN (%s)
                ORDER BY id
                """.formatted(placeholders);

        return getObjects(query, ids.toArray());
    }

    @Override
    public List<Director> getAll() {
        return getObjects(
                "SELECT id, name FROM directors ORDER BY id"
        );
    }

    @Override
    public void delete(long id) {
        int deleted = getJdbcTemplate().update(
                "DELETE FROM directors WHERE id = ?",
                id
        );

        if (deleted == 0) {
            throw new DirectorNotFoundException(
                    "Режиссёр не найден по ID=" + id
            );
        }
    }
}