package ru.yandex.practicum.filmorate.repository.mpa;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.JdbcTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import ru.yandex.practicum.filmorate.model.Mpa;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@JdbcTest
@Import({MpaDbStorage.class, MpaRowMapper.class})
class MpaDbStorageTest {

    private final MpaDbStorage mpaDbStorage;

    @Autowired
    public MpaDbStorageTest(MpaDbStorage mpaDbStorage) {
        this.mpaDbStorage = mpaDbStorage;
    }

    @Test
    void getById_shouldReturnMpaById() {
        Optional<Mpa> found = mpaDbStorage.getById(1);

        assertThat(found).isPresent();
        assertThat(found.get().getId()).isEqualTo(1L);
        assertThat(found.get().getName()).isEqualTo("G");
    }

    @Test
    void getAll_shouldReturnAllMpa() {
        List<Mpa> mpas = mpaDbStorage.getAll();

        assertThat(mpas).hasSize(5);
    }
}
