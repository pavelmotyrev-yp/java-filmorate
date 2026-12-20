package ru.yandex.practicum.filmorate.dto.genre;

import lombok.experimental.UtilityClass;
import ru.yandex.practicum.filmorate.model.Genre;

import java.util.List;

@UtilityClass
public class GenreMapper {
    public static List<GenreDto> toDto(List<Genre> genres) {
        return genres.stream().map(Genre::getId).map(id -> {
            GenreDto genreDto = new GenreDto();
            genreDto.setId(id);
            return genreDto;
        }).toList();

    }
}
