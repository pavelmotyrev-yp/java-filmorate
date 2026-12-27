package ru.yandex.practicum.filmorate.dto.film;

import lombok.experimental.UtilityClass;
import ru.yandex.practicum.filmorate.dto.genre.GenreMapper;
import ru.yandex.practicum.filmorate.dto.mpa.MpaMapper;
import ru.yandex.practicum.filmorate.model.Film;
import ru.yandex.practicum.filmorate.model.Genre;
import ru.yandex.practicum.filmorate.model.Mpa;

import java.util.HashSet;
import java.util.List;

@UtilityClass
public class FilmMapper {

    public static Film toFilm(NewFilmDto newFilm, List<Genre> genres, Mpa mpa) {
        return Film.builder()
                .name(newFilm.getName())
                .description(newFilm.getDescription())
                .releaseDate(newFilm.getReleaseDate())
                .duration(newFilm.getDuration())
                .likes(new HashSet<>())
                .mpa(mpa)
                .genre(genres)
                .build();
    }

    public static Film toFilm(Film film, UpdateFilmDto updateFilm, List<Genre> genres, Mpa mpa) {
        if (updateFilm.getName() != null) {
            film.setName(updateFilm.getName());
        }
        if (updateFilm.getDescription() != null) {
            film.setDescription(updateFilm.getDescription());
        }
        if (updateFilm.getReleaseDate() != null) {
            film.setReleaseDate(updateFilm.getReleaseDate());
        }
        if (updateFilm.getDuration() != null) {
            film.setDuration(updateFilm.getDuration());
        }
        if (genres != null) {
            film.setGenre(genres);
        }
        if (mpa != null) {
            film.setMpa(mpa);
        }
        return film;
    }

    public static FilmResponseDto toFilmResponseDto(Film film) {
        return FilmResponseDto.builder()
                .id(film.getId())
                .name(film.getName())
                .description(film.getDescription())
                .releaseDate(film.getReleaseDate())
                .duration(film.getDuration())
                .mpa(film.getMpa() == null ? null : MpaMapper.toDto(film.getMpa()))
                .genres(film.getGenre() == null ? null : GenreMapper.toDto(film.getGenre()))
                .build();
    }
}
