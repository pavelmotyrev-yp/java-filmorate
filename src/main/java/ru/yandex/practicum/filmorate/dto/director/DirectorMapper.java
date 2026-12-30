package ru.yandex.practicum.filmorate.dto.director;

import lombok.experimental.UtilityClass;
import ru.yandex.practicum.filmorate.model.Director;

@UtilityClass
public class DirectorMapper {

    public static DirectorDto toDto(Director director) {
        return new DirectorDto(
                director.getId(),
                director.getName()
        );
    }
}