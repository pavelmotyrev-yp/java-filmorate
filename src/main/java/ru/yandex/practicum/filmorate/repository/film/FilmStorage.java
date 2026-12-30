package ru.yandex.practicum.filmorate.repository.film;

import ru.yandex.practicum.filmorate.model.DirectorFilmSort;
import ru.yandex.practicum.filmorate.model.Film;
import ru.yandex.practicum.filmorate.model.FilmSearchField;
import java.util.Set;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * Интерфейс хранилища фильмов.
 * Предоставляет методы для CRUD-операций,
 * управления лайками и получения фильмов режиссёров.
 */
public interface FilmStorage {

    /**
     * Создаёт новый фильм и присваивает ему уникальный идентификатор.
     *
     * @param film фильм для создания
     * @return созданный фильм с присвоенным идентификатором
     */
    Film create(Film film);

    /**
     * Обновляет данные существующего фильма.
     *
     * @param id идентификатор фильма для обновления
     * @param film новые данные фильма
     * @return обновлённый фильм
     */
    Film update(long id, Film film);

    /**
     * Получает фильм по уникальному идентификатору.
     *
     * @param id идентификатор фильма
     * @return Optional с фильмом, если он найден
     */
    Optional<Film> get(long id);

    /**
     * Возвращает коллекцию всех фильмов.
     *
     * @return коллекция всех фильмов
     */
    Collection<Film> getAll();

    /**
     * Находит фильмы, которым оба пользователя поставили лайк.
     *
     * @param userId идентификатор первого пользователя
     * @param friendId идентификатор второго пользователя
     * @return общие фильмы по убыванию популярности, при равенстве лайков по возрастанию ID
     */
    List<Film> getCommonFilms(long userId, long friendId);

    /**
     * Проверяет существование фильма по идентификатору.
     *
     * @param id идентификатор фильма
     * @return true, если фильм существует
     */
    boolean isExist(long id);

    /**
     * Добавляет лайк фильму от пользователя.
     *
     * @param filmId идентификатор фильма
     * @param userId идентификатор пользователя
     */
    void addLike(long filmId, long userId);

    /**
     * Удаляет лайк фильма у пользователя.
     *
     * @param filmId идентификатор фильма
     * @param userId идентификатор пользователя
     */
    void removeLike(long filmId, long userId);

    /**
     * Возвращает список наиболее популярных фильмов.
     *
     * @param size количество возвращаемых фильмов
     * @return список фильмов по убыванию количества лайков
     */
    List<Film> getMostPopular(long size);

    /**
     * Возвращает фильмы указанного режиссёра,
     * отсортированные по дате выпуска или количеству лайков.
     *
     * @param directorId идентификатор режиссёра
     * @param sortBy критерий сортировки
     * @return отсортированный список фильмов режиссёра
     */
    List<Film> getFilmsByDirector(long directorId,
                                  DirectorFilmSort sortBy);

    /**
     * Выполняет поиск фильмов по названию или имени режиссёра.
     *
     * @param query текст для поиска
     * @param fields поля для поиска
     * @return фильмы, отсортированные по популярности
     */
    List<Film> search(String query, Set<FilmSearchField> fields);
}