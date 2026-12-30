package ru.yandex.practicum.filmorate.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.yandex.practicum.filmorate.dto.director.DirectorDto;
import ru.yandex.practicum.filmorate.dto.film.FilmResponseDto;
import ru.yandex.practicum.filmorate.service.director.DirectorService;
import ru.yandex.practicum.filmorate.service.film.FilmService;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class DirectorController {

    private final DirectorService directorService;
    private final FilmService filmService;

    @GetMapping("/directors")
    public ResponseEntity<List<DirectorDto>> getAll() {
        return ResponseEntity.ok(directorService.getAll());
    }

    @GetMapping("/directors/{id}")
    public ResponseEntity<DirectorDto> getById(@PathVariable long id) {
        return ResponseEntity.ok(directorService.getById(id));
    }

    @PostMapping("/directors")
    public ResponseEntity<DirectorDto> create(
            @RequestBody @Valid DirectorDto director) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(directorService.create(director));
    }

    @PutMapping("/directors")
    public ResponseEntity<DirectorDto> update(
            @RequestBody @Valid DirectorDto director) {
        return ResponseEntity.ok(directorService.update(director));
    }

    @DeleteMapping("/directors/{id}")
    public ResponseEntity<Void> delete(@PathVariable long id) {
        directorService.delete(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/films/director/{directorId}")
    public ResponseEntity<List<FilmResponseDto>> getFilmsByDirector(
            @PathVariable long directorId,
            @RequestParam(required = false) String sortBy) {
        return ResponseEntity.ok(
                filmService.getFilmsByDirector(directorId, sortBy)
        );
    }
}