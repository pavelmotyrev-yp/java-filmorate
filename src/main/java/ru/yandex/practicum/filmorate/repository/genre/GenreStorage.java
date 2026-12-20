package ru.yandex.practicum.filmorate.repository.genre;

import ru.yandex.practicum.filmorate.model.Genre;

import java.util.List;
import java.util.Optional;

public interface GenreStorage {
    Optional<Genre> getById(long genreId);

    List<Genre> getAll();

    List<Genre> getByIds(List<Long> listGenreId);
}
