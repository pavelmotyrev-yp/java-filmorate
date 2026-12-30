package ru.yandex.practicum.filmorate.repository.director;

import ru.yandex.practicum.filmorate.model.Director;

import java.util.List;
import java.util.Optional;

public interface DirectorStorage {

    Director create(Director director);

    Director update(Director director);

    Optional<Director> getById(long id);

    List<Director> getByIds(List<Long> ids);

    List<Director> getAll();

    void delete(long id);
}