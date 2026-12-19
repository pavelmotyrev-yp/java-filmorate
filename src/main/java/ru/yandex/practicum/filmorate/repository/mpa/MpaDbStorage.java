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
public class MpaDbStorage extends BaseRepository {
    private static final String GET_BY_ID_QUERY = "SELECT * FROM mpa WHERE id = ?";
    private static final String GET_ALL_QUERY = "SELECT * FROM mpa";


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
