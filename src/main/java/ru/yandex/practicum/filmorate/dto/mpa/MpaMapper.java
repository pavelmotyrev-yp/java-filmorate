package ru.yandex.practicum.filmorate.dto.mpa;

import lombok.experimental.UtilityClass;
import ru.yandex.practicum.filmorate.model.Mpa;

@UtilityClass
public class MpaMapper {
    public static MpaDto toDto(Mpa mpa) {
        MpaDto mpaDto = new MpaDto();
        mpaDto.setId(mpa.getId());
        mpaDto.setName(mpa.getName());
        return mpaDto;
    }
}
