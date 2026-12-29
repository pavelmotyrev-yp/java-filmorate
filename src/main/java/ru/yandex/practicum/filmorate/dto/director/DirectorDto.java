package ru.yandex.practicum.filmorate.dto.director;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DirectorDto {

    private Long id;

    @NotBlank(message = "Имя режиссёра не должно быть пустым")
    @Size(max = 255, message = "Имя режиссёра не должно превышать 255 символов")
    private String name;
}