package ru.yandex.practicum.filmorate.repository.mpa;

import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import ru.yandex.practicum.filmorate.model.Mpa;
import ru.yandex.practicum.filmorate.repository.BaseRepository;

import java.util.List;
import java.util.Optional;

@Repository
@Primary
public class MpaDbStorage extends BaseRepository<Mpa> implements MpaStorage {
    public MpaDbStorage(JdbcTemplate jdbcTemplate, MpaRowMapper rowMapper) {
        super(jdbcTemplate, rowMapper);
    }

    public Optional<Mpa> getById(long mpaId) {
        String query = "SELECT * FROM mpas WHERE id = ?";
        return getObject(query, mpaId);
    }

    public List<Mpa> getAll() {
        String query = "SELECT * FROM mpas";
        return getObjects(query);
    }
}
