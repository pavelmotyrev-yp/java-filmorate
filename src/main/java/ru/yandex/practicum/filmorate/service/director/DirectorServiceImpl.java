package ru.yandex.practicum.filmorate.service.director;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.yandex.practicum.filmorate.dto.director.DirectorDto;
import ru.yandex.practicum.filmorate.dto.director.DirectorMapper;
import ru.yandex.practicum.filmorate.exception.BadRequestException;
import ru.yandex.practicum.filmorate.exception.DirectorNotFoundException;
import ru.yandex.practicum.filmorate.model.Director;
import ru.yandex.practicum.filmorate.repository.director.DirectorStorage;

import java.util.List;
import java.util.TreeSet;

@Slf4j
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

        Director savedDirector = directorStorage.create(newDirector);
        log.info("Создан режиссёр с ID={}", savedDirector.getId());

        return DirectorMapper.toDto(savedDirector);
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

        Director savedDirector = directorStorage.update(updatedDirector);
        log.info("Обновлён режиссёр с ID={}", savedDirector.getId());

        return DirectorMapper.toDto(savedDirector);
    }

    @Override
    public DirectorDto getById(long id) {
        log.debug("Получение режиссёра с ID={}", id);

        Director director = directorStorage.getById(id)
                .orElseThrow(() -> new DirectorNotFoundException(
                        "Режиссёр не найден по ID=" + id
                ));

        return DirectorMapper.toDto(director);
    }

    @Override
    public List<DirectorDto> getAll() {
        log.debug("Получение списка всех режиссёров");

        return directorStorage.getAll()
                .stream()
                .map(DirectorMapper::toDto)
                .toList();
    }

    @Override
    public List<Director> getDirectorsByIds(
            List<DirectorDto> directorsDto) {

        if (directorsDto == null || directorsDto.isEmpty()) {
            return List.of();
        }

        TreeSet<Long> ids = new TreeSet<>();

        for (DirectorDto dto : directorsDto) {
            if (dto == null || dto.getId() == null || dto.getId() <= 0) {
                throw new BadRequestException(
                        "Укажите положительный ID каждого режиссёра"
                );
            }

            ids.add(dto.getId());
        }

        log.debug("Получение режиссёров по списку ID={}", ids);

        List<Director> directors = directorStorage.getByIds(
                List.copyOf(ids)
        );

        for (Director director : directors) {
            ids.remove(director.getId());
        }

        if (!ids.isEmpty()) {
            throw new DirectorNotFoundException(
                    "Режиссёр не найден по ID=" + ids.first()
            );
        }

        return directors;
    }

    @Override
    public void delete(long id) {
        directorStorage.delete(id);
        log.info("Удалён режиссёр с ID={}", id);
    }
}