package ru.yandex.practicum.filmorate.repository.film;

import org.springframework.stereotype.Component;
import ru.yandex.practicum.filmorate.model.DirectorFilmSort;
import ru.yandex.practicum.filmorate.model.Film;
import ru.yandex.practicum.filmorate.model.FilmSearchField;

import java.util.*;

@Component
public class InMemoryFilmStorage implements FilmStorage {
    private Map<Long, Film> films = new HashMap<>();

    public Film create(Film film) {
        Long id = generateId();
        film.setId(id);
        films.put(id, film);
        return film;
    }

    public Film update(long id, Film film) {
        films.put(id, film);
        return film;
    }

    public Optional<Film> get(long id) {
        return Optional.ofNullable(films.get(id));
    }

    public Collection<Film> getAll() {
        return films.values();
    }

    @Override
    public List<Film> getCommonFilms(long userId, long friendId) {
        return films.values().stream()
                .filter(film -> film.getLikes().contains(userId)
                        && film.getLikes().contains(friendId))
                .sorted(Comparator.comparingInt(
                                (Film film) -> film.getLikes().size())
                        .reversed()
                        .thenComparing(Film::getId))
                .toList();
    }

    public boolean isExist(long id) {
        Film film = films.getOrDefault(id, null);
        return film != null;
    }

    @Override
    public void addLike(long filmId, long userId) {
        Film film = films.get(filmId);
        Set<Long> likes = film.getLikes();
        likes.add(userId);
    }

    @Override
    public void removeLike(long filmId, long userId) {
        Film film = films.get(filmId);
        Set<Long> likes = film.getLikes();
        likes.remove(userId);
    }

    @Override
    public List<Film> getMostPopular(long size) {
        return films.values().stream()
                .sorted(Comparator.comparingInt(
                                (Film film) -> film.getLikes().size())
                        .reversed())
                .limit(size)
                .toList();
    }

    private Long generateId() {
        Long currentMaxId = films.keySet().stream()
                .mapToLong(id -> id)
                .max()
                .orElse(0L);
        return ++currentMaxId;
    }

    @Override
    public List<Film> getFilmsByDirector(long directorId,
                                         DirectorFilmSort sortBy) {
        Comparator<Film> comparator = sortBy == DirectorFilmSort.YEAR
                ? Comparator.comparing(Film::getReleaseDate)
                : Comparator.comparingInt(
                (Film film) -> film.getLikes() == null
                               ? 0 : film.getLikes().size()
        ).reversed();

        return films.values().stream()
                .filter(film -> film.getDirectors() != null
                        && film.getDirectors().stream()
                        .anyMatch(director ->
                                Objects.equals(director.getId(), directorId)))
                .sorted(comparator.thenComparing(Film::getId))
                .toList();
    }

    @Override
    public List<Film> search(String query, Set<FilmSearchField> fields) {
        String normalizedQuery = query.toLowerCase(Locale.ROOT);

        return films.values().stream()
                .filter(film -> {
                    boolean matchesTitle =
                            fields.contains(FilmSearchField.TITLE)
                                    && film.getName() != null
                                    && film.getName()
                                    .toLowerCase(Locale.ROOT)
                                    .contains(normalizedQuery);

                    boolean matchesDirector =
                            fields.contains(FilmSearchField.DIRECTOR)
                                    && film.getDirectors() != null
                                    && film.getDirectors().stream()
                                    .anyMatch(director ->
                                            director != null
                                                    && director.getName() != null
                                                    && director.getName()
                                                    .toLowerCase(Locale.ROOT)
                                                    .contains(normalizedQuery));

                    return matchesTitle || matchesDirector;
                })
                .sorted(Comparator.comparingInt(
                                (Film film) -> film.getLikes() == null
                                        ? 0 : film.getLikes().size())
                        .reversed()
                        .thenComparing(Film::getId))
                .toList();
    }
}