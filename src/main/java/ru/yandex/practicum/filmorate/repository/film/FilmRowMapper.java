package ru.yandex.practicum.filmorate.repository.film;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;
import ru.yandex.practicum.filmorate.model.Film;
import ru.yandex.practicum.filmorate.model.Genre;
import ru.yandex.practicum.filmorate.model.Mpa;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;
import java.util.stream.Collectors;

@Component
public class FilmRowMapper implements RowMapper<Film> {

    @Override
    public Film mapRow(ResultSet rs, int rowNum) throws SQLException {
        Film.FilmBuilder builder = Film.builder()
                .id(rs.getLong("id"))
                .name(rs.getString("name"))
                .description(rs.getString("description"))
                .releaseDate(rs.getDate("release_date").toLocalDate())
                .duration(rs.getLong("duration"));

        // Парсим лайки
        String likesStr = rs.getString("likes");
        if (likesStr != null && !likesStr.isEmpty()) {
            Set<Long> likes = Arrays.stream(likesStr.split(","))
                    .map(String::trim)
                    .map(Long::parseLong)
                    .collect(Collectors.toSet());
            builder.likes(likes);
        } else {
            builder.likes(new HashSet<>());
        }

        String genreIdsStr = rs.getString("genre_ids");
        String genreNamesStr = rs.getString("genre_names");
        if (genreIdsStr != null && !genreIdsStr.isEmpty() && genreNamesStr != null && !genreNamesStr.isEmpty()) {
            List<Genre> genres = new ArrayList<>();
            String[] ids = genreIdsStr.split(",");
            String[] names = genreNamesStr.split(",");
            for (int i = 0; i < ids.length; i++) {
                genres.add(new Genre(Long.parseLong(ids[i].trim()), names[i].trim()));
            }
            builder.genre(genres);
        } else {
            builder.genre(new ArrayList<>());
        }

        Long mpaId = rs.getLong("mpa_id");
        String mpaName = rs.getString("mpa_name");
        if (mpaName != null && !mpaName.isEmpty()) {
            builder.mpa(new Mpa(mpaId, mpaName));
        } else {
            builder.mpa(null);
        }

        return builder.build();
    }
}
