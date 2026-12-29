package ru.yandex.practicum.filmorate.repository.director;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import ru.yandex.practicum.filmorate.exception.NotFoundException;
import ru.yandex.practicum.filmorate.model.Director;
import ru.yandex.practicum.filmorate.repository.BaseRepository;

import java.util.List;
import java.util.Optional;

@Repository
public class DirectorDbStorage extends BaseRepository<Director>
        implements DirectorStorage {

    private final JdbcTemplate jdbcTemplate;

    public DirectorDbStorage(JdbcTemplate jdbcTemplate,
                             DirectorRowMapper rowMapper) {
        super(jdbcTemplate, rowMapper);
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Director create(Director director) {
        String query = "INSERT INTO directors (name) VALUES (?)";

        long id = createObject(query, director.getName());

        return new Director(id, director.getName());
    }

    @Override
    public Director update(Director director) {
        String query = "UPDATE directors SET name = ? WHERE id = ?";

        int updated = jdbcTemplate.update(
                query,
                director.getName(),
                director.getId()
        );

        if (updated == 0) {
            throw new NotFoundException(
                    "Режиссёр не найден по ID=" + director.getId()
            );
        }

        return director;
    }

    @Override
    public Optional<Director> getById(long id) {
        String query = "SELECT id, name FROM directors WHERE id = ?";

        return getObjects(query, id)
                .stream()
                .findFirst();
    }

    @Override
    public List<Director> getAll() {
        String query = "SELECT id, name FROM directors ORDER BY id";

        return getObjects(query);
    }

    @Override
    public void delete(long id) {
        String query = "DELETE FROM directors WHERE id = ?";

        int deleted = jdbcTemplate.update(query, id);

        if (deleted == 0) {
            throw new NotFoundException(
                    "Режиссёр не найден по ID=" + id
            );
        }
    }
}