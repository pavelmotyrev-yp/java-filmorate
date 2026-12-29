package ru.yandex.practicum.filmorate.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.yandex.practicum.filmorate.dto.director.DirectorDto;
import ru.yandex.practicum.filmorate.service.director.DirectorService;

import java.util.List;

@RestController
@RequestMapping("/directors")
@RequiredArgsConstructor
public class DirectorController {

    private final DirectorService directorService;

    @GetMapping
    public List<DirectorDto> getAll() {
        return directorService.getAll();
    }

    @GetMapping("/{id}")
    public DirectorDto getById(@PathVariable long id) {
        return directorService.getById(id);
    }

    @PostMapping
    public ResponseEntity<DirectorDto> create(
            @RequestBody @Valid DirectorDto director) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(directorService.create(director));
    }

    @PutMapping
    public DirectorDto update(
            @RequestBody @Valid DirectorDto director) {

        return directorService.update(director);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable long id) {
        directorService.delete(id);

        return ResponseEntity.ok().build();
    }
}