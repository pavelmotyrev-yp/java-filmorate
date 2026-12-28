package ru.yandex.practicum.filmorate.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@Sql(statements = """
        INSERT INTO users (id, email, login, birthday) VALUES
            (1, 'a@example.org', 'anna', '2000-01-01'),
            (2, 'b@example.org', 'boris', '2000-01-02'),
            (3, 'c@example.org', 'chris', '2000-01-03');
        INSERT INTO films (id, name, release_date, duration, mpa_id) VALUES
            (10, 'First',  '2020-01-01', 100, 1),
            (20, 'Second', '2020-01-02', 110, 2),
            (30, 'Third',  '2020-01-03', 120, 1),
            (40, 'Fourth', '2020-01-04', 130, 1);
        INSERT INTO film_genres (film_id, genre_id) VALUES (10, 2), (10, 1);
        INSERT INTO film_likes (user_id, film_id) VALUES
            (1, 10), (2, 10),
            (1, 20), (2, 20), (3, 20),
            (1, 30), (2, 30),
            (1, 40);
        """)
class CommonFilmsTest {
    private final MockMvc mockMvc;

    @Autowired
    CommonFilmsTest(MockMvc mockMvc) {
        this.mockMvc = mockMvc;
    }

    @Test
    void returnsOnlySharedFilmsOrderedByTotalLikesThenId() throws Exception {
        mockMvc.perform(get("/films/common?userId=1&friendId=2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id", contains(20, 10, 30)))
                .andExpect(jsonPath("$[0].mpa.name").value("PG"))
                .andExpect(jsonPath("$[0].genres").isEmpty())
                .andExpect(jsonPath("$[1].genres[*].name", contains("Комедия", "Драма")));
    }

    @Test
    void returnsEmptyListAfterRemovingLastSharedLike() throws Exception {
        mockMvc.perform(delete("/films/20/like/3"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/films/common?userId=1&friendId=3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());
    }

    @ParameterizedTest
    @CsvSource({"999, 2", "1, 999"})
    void returnsNotFoundForUnknownUser(long userId, long friendId) throws Exception {
        mockMvc.perform(get("/films/common?userId={userId}&friendId={friendId}", userId, friendId))
                .andExpect(status().isNotFound());
    }
}
