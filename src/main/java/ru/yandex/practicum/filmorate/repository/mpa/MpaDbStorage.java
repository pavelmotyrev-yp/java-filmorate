package ru.yandex.practicum.filmorate.repository.mpa;

import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import ru.yandex.practicum.filmorate.model.Mpa;
import ru.yandex.practicum.filmorate.repository.BaseRepository;
import ru.yandex.practicum.filmorate.repository.MpaStorage;

import java.util.List;
import java.util.Optional;

@Repository
@Primary
public class MpaDbStorage extends BaseRepository<Mpa> implements MpaStorage {
    private static final String GET_BY_ID_QUERY = "SELECT * FROM mpas WHERE id = ?";
    private static final String GET_ALL_QUERY = "SELECT * FROM mpas";


    public MpaDbStorage(JdbcTemplate jdbcTemplate, MpaRowMapper rowMapper) {
        super(jdbcTemplate, rowMapper);
    }

    public Optional<Mpa> getById(long mpaId) {
        return getObject(GET_BY_ID_QUERY, mpaId);
    }

    public List<Mpa> getAll() {
        return getObjects(GET_ALL_QUERY);
    }
}
