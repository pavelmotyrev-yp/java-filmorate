package ru.yandex.practicum.filmorate.service.director;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.yandex.practicum.filmorate.dto.director.DirectorDto;
import ru.yandex.practicum.filmorate.exception.BadRequestException;
import ru.yandex.practicum.filmorate.exception.NotFoundException;
import ru.yandex.practicum.filmorate.model.Director;
import ru.yandex.practicum.filmorate.repository.director.DirectorStorage;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DirectorServiceImpl implements DirectorService {

    private final DirectorStorage directorStorage;

    @Override
    public DirectorDto create(DirectorDto director) {
        Director newDirector = new Director(
                null,
                director.getName().trim()
        );

        return toDto(directorStorage.create(newDirector));
    }

    @Override
    public DirectorDto update(DirectorDto director) {
        if (director.getId() == null) {
            throw new BadRequestException("Укажите ID режиссёра");
        }

        Director updatedDirector = new Director(
                director.getId(),
                director.getName().trim()
        );

        return toDto(directorStorage.update(updatedDirector));
    }

    @Override
    public DirectorDto getById(long id) {
        Director director = directorStorage.getById(id)
                .orElseThrow(() -> new NotFoundException(
                        "Режиссёр не найден по ID=" + id
                ));

        return toDto(director);
    }

    @Override
    public List<DirectorDto> getAll() {
        return directorStorage.getAll()
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    public void delete(long id) {
        directorStorage.delete(id);
    }

    private DirectorDto toDto(Director director) {
        return new DirectorDto(
                director.getId(),
                director.getName()
        );
    }
}