package ru.yandex.practicum.filmorate.repository;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import ru.yandex.practicum.filmorate.exception.InternalServerErrorException;
import ru.yandex.practicum.filmorate.exception.NotFoundException;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

public class BaseRepository<T> {

    private final JdbcTemplate jdbcTemplate;
    private final RowMapper<T> rowMapper;

    protected BaseRepository(JdbcTemplate jdbcTemplate, RowMapper<T> rowMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.rowMapper = rowMapper;
    }

    protected JdbcTemplate getJdbcTemplate() {
        return jdbcTemplate;
    }

    protected long createObject(String query, Object... args) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                    query, Statement.RETURN_GENERATED_KEYS
            );
            for (int i = 0; i < args.length; i++) {
                ps.setObject(i + 1, args[i]);
            }
            return ps;
        }, keyHolder);

        if (keyHolder.getKey() == null) {
            throw new InternalServerErrorException("Failed to create user");
        }

        return keyHolder.getKey().longValue();
    }

    protected void updateObject(String query, Object... args) {
        jdbcTemplate.update(query, args);
    }

    protected Optional<T> getObject(String query, long id) {
        try {
            T object = jdbcTemplate.queryForObject(query, rowMapper, id);
            return Optional.ofNullable(object);
        } catch (DataAccessException e) {
            throw new NotFoundException("Object with id=" + id + " not found");
        }
    }

    protected List<T> getObjects(String query, Object... args) {
        return jdbcTemplate.query(query, rowMapper, args);
    }

    public boolean isObjectExist(String query, long id) {
        Boolean present = jdbcTemplate.queryForObject(query, Boolean.class, id);
        return Boolean.TRUE.equals(present);
    }
}