package ru.yandex.practicum.filmorate.service.film;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.yandex.practicum.filmorate.dto.film.FilmMapper;
import ru.yandex.practicum.filmorate.dto.film.FilmResponseDto;
import ru.yandex.practicum.filmorate.dto.film.NewFilmDto;
import ru.yandex.practicum.filmorate.dto.film.UpdateFilmDto;
import ru.yandex.practicum.filmorate.dto.genre.GenreDto;
import ru.yandex.practicum.filmorate.dto.mpa.MpaDto;
import ru.yandex.practicum.filmorate.exception.BadRequestException;
import ru.yandex.practicum.filmorate.exception.NotFoundException;
import ru.yandex.practicum.filmorate.model.Director;
import ru.yandex.practicum.filmorate.model.DirectorFilmSort;
import ru.yandex.practicum.filmorate.model.Film;
import ru.yandex.practicum.filmorate.model.FilmSearchField;
import ru.yandex.practicum.filmorate.model.Genre;
import ru.yandex.practicum.filmorate.model.Mpa;
import ru.yandex.practicum.filmorate.repository.film.FilmStorage;
import ru.yandex.practicum.filmorate.repository.genre.GenreStorage;
import ru.yandex.practicum.filmorate.repository.mpa.MpaStorage;
import ru.yandex.practicum.filmorate.repository.user.UserStorage;
import ru.yandex.practicum.filmorate.service.director.DirectorService;

import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class FilmServiceImpl implements FilmService {

    private final FilmStorage filmStorage;
    private final UserStorage userStorage;
    private final MpaStorage mpaStorage;
    private final GenreStorage genreStorage;
    private final DirectorService directorService;

    @Override
    @Transactional
    public FilmResponseDto save(NewFilmDto newFilmDto) {
        log.info("Создание фильма, name: {}", newFilmDto.getName());

        Mpa mpa = getMpaById(newFilmDto.getMpa());
        List<Genre> genres = getGenresByIds(newFilmDto.getGenres());

        List<Director> directors = directorService.getDirectorsByIds(
                newFilmDto.getDirectors()
        );

        Film film = FilmMapper.toFilm(
                newFilmDto, genres, mpa, directors
        );

        Film savedFilm = filmStorage.create(film);

        log.info("Фильм сохранен с ID: {}", savedFilm.getId());

        return FilmMapper.toFilmResponseDto(savedFilm);
    }

    @Override
    @Transactional
    public FilmResponseDto update(UpdateFilmDto updateFilmDto) {
        log.info("Обновление фильма по ID={}", updateFilmDto.getId());

        Optional<Film> filmOptional = filmStorage.get(updateFilmDto.getId());

        Film film = filmOptional.orElseThrow(() ->
                new NotFoundException(
                        "Не найден фильм по ID=" + updateFilmDto.getId()
                ));

        Mpa mpa = updateFilmDto.getMpa() == null
                ? null : getMpaById(updateFilmDto.getMpa());

        List<Genre> genres = updateFilmDto.getGenres() == null
                ? null : getGenresByIds(updateFilmDto.getGenres());

        List<Director> directors = updateFilmDto.getDirectors() == null
                ? null
                : directorService.getDirectorsByIds(
                updateFilmDto.getDirectors()
        );

        Film updatedFilm = FilmMapper.toFilm(
                film, updateFilmDto, genres, mpa, directors
        );

        Film savedFilm = filmStorage.update(
                updatedFilm.getId(), updatedFilm
        );

        log.info("Фильм обновлен по ID: {}", savedFilm.getId());

        return FilmMapper.toFilmResponseDto(savedFilm);
    }

    @Override
    public List<FilmResponseDto> getAll() {
        log.info("Получение списка фильмов");

        Collection<Film> films = filmStorage.getAll();

        log.info("Список фильмов получен size={}", films.size());

        return films.stream()
                .map(FilmMapper::toFilmResponseDto)
                .toList();
    }

    @Override
    public FilmResponseDto getById(long filmId) {
        log.info("Получение фильма по ID={}", filmId);

        Optional<Film> optionalFilm = filmStorage.get(filmId);

        Film film = optionalFilm.orElseThrow(() ->
                new NotFoundException("Фильм не найден по ID=" + filmId));

        log.info("Фильм получен по ID={}", filmId);

        return FilmMapper.toFilmResponseDto(film);
    }

    @Override
    public List<FilmResponseDto> getCommonFilms(long userId,
                                                long friendId) {
        checkUserId(userId);
        checkUserId(friendId);

        return filmStorage.getCommonFilms(userId, friendId)
                .stream()
                .map(FilmMapper::toFilmResponseDto)
                .toList();
    }

    @Override
    public void addLike(long filmId, long userId) {
        log.info("Добавление лайка filmId={} от userId={}", filmId, userId);

        checkUserId(userId);
        checkFilmId(filmId);

        filmStorage.addLike(filmId, userId);

        log.info("Лайк filmId={} от userId={} добавлен", filmId, userId);
    }

    @Override
    public void removeLike(long filmId, long userId) {
        log.info("Удаление лайка filmId={} от userId={}", filmId, userId);

        checkUserId(userId);
        checkFilmId(filmId);

        filmStorage.removeLike(filmId, userId);

        log.info("Лайк filmId={} от userId={} удален", filmId, userId);
    }

    @Override
    public List<FilmResponseDto> getMostPopular(long size) {
        log.info("Получение {} самых популярных фильмов", size);

        List<Film> films = filmStorage.getMostPopular(size);

        log.info("Получено {} самых популярных фильмов", films.size());

        return films.stream()
                .map(FilmMapper::toFilmResponseDto)
                .toList();
    }

    @Override
    public List<FilmResponseDto> getFilmsByDirector(long directorId,
                                                    String sortBy) {
        DirectorFilmSort sort = switch (sortBy == null ? "" : sortBy) {

            case "year" -> DirectorFilmSort.YEAR;

            case "likes" -> DirectorFilmSort.LIKES;

            default -> throw new BadRequestException(
                    "Параметр sortBy должен быть year или likes"
            );
        };

        directorService.getById(directorId);

        return filmStorage.getFilmsByDirector(directorId, sort)
                .stream()
                .map(FilmMapper::toFilmResponseDto)
                .toList();
    }

    @Override
    public List<FilmResponseDto> search(String query, String by) {
        if (query == null || query.isBlank()) {
            throw new BadRequestException(
                    "Поисковый запрос не должен быть пустым"
            );
        }

        if (by == null || by.isBlank()) {
            throw new BadRequestException(
                    "Укажите направление поиска"
            );
        }

        EnumSet<FilmSearchField> fields =
                EnumSet.noneOf(FilmSearchField.class);

        for (String field : by.split(",", -1)) {
            switch (field.trim()) {
                case "title" -> fields.add(FilmSearchField.TITLE);
                case "director" -> fields.add(FilmSearchField.DIRECTOR);
                default -> throw new BadRequestException(
                        "Допустимые направления поиска: title, director"
                );
            }
        }

        log.info("Поиск фильмов по полям: {}", fields);

        return filmStorage.search(query, fields)
                .stream()
                .map(FilmMapper::toFilmResponseDto)
                .toList();
    }

    private void checkFilmId(long filmId) {
        if (!filmStorage.isExist(filmId)) {
            throw new NotFoundException("Фильм не найден по ID=" + filmId);
        }
    }

    private void checkUserId(long userId) {
        if (!userStorage.isExist(userId)) {
            throw new NotFoundException(
                    "Пользователь не найден по ID=" + userId
            );
        }
    }

    private Mpa getMpaById(MpaDto mpa) {
        if (mpa == null) {
            throw new NotFoundException(
                    "рейтинг фильма должен быть указан"
            );
        }

        Optional<Mpa> optionalMpa = mpaStorage.getById(mpa.getId());

        return optionalMpa.orElseThrow(() ->
                new NotFoundException(
                        "не найден рейтинг по ID: " + mpa.getId()
                ));
    }

    private List<Genre> getGenresByIds(List<GenreDto> genresDto) {
        if (genresDto == null || genresDto.isEmpty()) {
            return new ArrayList<>();
        }

        List<Long> genresId = genresDto.stream()
                .map(GenreDto::getId)
                .toList();

        List<Genre> genres = genreStorage.getByIds(genresId);

        if (genres.isEmpty()) {
            throw new NotFoundException("жанр не найден");
        }

        return genres;
    }
}