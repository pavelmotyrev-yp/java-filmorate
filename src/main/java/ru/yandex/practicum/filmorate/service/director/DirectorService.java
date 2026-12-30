package ru.yandex.practicum.filmorate.service.director;

import ru.yandex.practicum.filmorate.dto.director.DirectorDto;
import ru.yandex.practicum.filmorate.model.Director;

import java.util.List;

public interface DirectorService {

    DirectorDto create(DirectorDto director);

    DirectorDto update(DirectorDto director);

    DirectorDto getById(long id);

    List<DirectorDto> getAll();

    List<Director> getDirectorsByIds(List<DirectorDto> directorsDto);

    void delete(long id);
}