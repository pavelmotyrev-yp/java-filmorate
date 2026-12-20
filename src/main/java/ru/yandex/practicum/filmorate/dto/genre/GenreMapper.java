package ru.yandex.practicum.filmorate.dto.genre;

import lombok.experimental.UtilityClass;
import ru.yandex.practicum.filmorate.model.Genre;

import java.util.List;

@UtilityClass
public class GenreMapper {
    public static List<GenreDto> toDto(List<Genre> genres) {
        return genres.stream().map(genre -> {
            GenreDto genreDto = new GenreDto();
            genreDto.setId(genre.getId());
            genreDto.setName(genre.getName());
            return genreDto;
        }).toList();
    }

    public static GenreDto toDto(Genre genre) {
        GenreDto genreDto = new GenreDto();
        genreDto.setId(genre.getId());
        genreDto.setName(genre.getName());
        return genreDto;
    }
}
