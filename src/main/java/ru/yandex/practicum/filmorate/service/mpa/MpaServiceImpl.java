package ru.yandex.practicum.filmorate.service.mpa;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.yandex.practicum.filmorate.dto.mpa.MpaDto;
import ru.yandex.practicum.filmorate.dto.mpa.MpaMapper;
import ru.yandex.practicum.filmorate.exception.NotFoundException;
import ru.yandex.practicum.filmorate.model.Mpa;
import ru.yandex.practicum.filmorate.repository.mpa.MpaStorage;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class MpaServiceImpl implements MpaService {
    private final MpaStorage mpaStorage;

    @Override
    public List<MpaDto> getAll() {
        log.info("Получение всех рейтингов");
        List<Mpa> listMpa = mpaStorage.getAll();
        log.info("Получен список size={}", listMpa.size());
        return listMpa.stream().map(MpaMapper::toDto).toList();
    }

    @Override
    public MpaDto getById(Long id) {
        log.info("Получение рейтинга по ID={}", id);
        Optional<Mpa> optionalMpa = mpaStorage.getById(id);
        Mpa mpa = optionalMpa.orElseThrow(() -> new NotFoundException("Рейтинг не найден по ID=" + id));
        log.info("Найден рейтинг по ID={}", mpa.getId());
        return MpaMapper.toDto(mpa);
    }
}
