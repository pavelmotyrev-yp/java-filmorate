package ru.yandex.practicum.filmorate.service.genre;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.yandex.practicum.filmorate.dto.genre.GenreDto;
import ru.yandex.practicum.filmorate.dto.genre.GenreMapper;
import ru.yandex.practicum.filmorate.exception.NotFoundException;
import ru.yandex.practicum.filmorate.model.Genre;
import ru.yandex.practicum.filmorate.repository.genre.GenreStorage;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class GenreServiceImpl implements GenreService {
    private final GenreStorage genreStorage;

    public List<GenreDto> getAll() {
        log.info("Получение списка жанров");
        List<Genre> genres = genreStorage.getAll();
        log.info("Получен список жанров size={}", genres.size());
        return GenreMapper.toDto(genres);
    }

    public GenreDto getById(long id) {
        log.info("Получение жанра по ID={}", id);
        Optional<Genre> genreOptional = genreStorage.getById(id);
        Genre genre = genreOptional.orElseThrow(() -> new NotFoundException("Жанр не найден по ID=" + id));
        log.info("Жанр найден по ID={}", id);
        return GenreMapper.toDto(genre);
    }
}
