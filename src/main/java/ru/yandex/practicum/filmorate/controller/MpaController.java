package ru.yandex.practicum.filmorate.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.yandex.practicum.filmorate.dto.mpa.MpaDto;
import ru.yandex.practicum.filmorate.service.mpa.MpaService;

import java.util.List;

@RestController
@RequestMapping("/mpa")
@RequiredArgsConstructor
public class MpaController {
    private final MpaService mpaService;

    @GetMapping
    public ResponseEntity<List<MpaDto>> getGenres() {
        return ResponseEntity.status(HttpStatus.OK).body(mpaService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<MpaDto> getGenreById(@PathVariable Long id) {
        return ResponseEntity.status(HttpStatus.OK).body(mpaService.getById(id));
    }
}