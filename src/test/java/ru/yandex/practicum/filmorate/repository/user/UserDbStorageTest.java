package ru.yandex.practicum.filmorate.repository.user;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.JdbcTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import ru.yandex.practicum.filmorate.model.User;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@JdbcTest
@Import({UserDbStorage.class, UserRowMapper.class})
class UserDbStorageTest {

    private final UserDbStorage userDbStorage;
    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public UserDbStorageTest(UserDbStorage userDbStorage, JdbcTemplate jdbcTemplate) {
        this.userDbStorage = userDbStorage;
        this.jdbcTemplate = jdbcTemplate;
    }

    @AfterEach
    void tearDown() {
        jdbcTemplate.execute("DELETE FROM user_friends");
        jdbcTemplate.execute("DELETE FROM users");
    }

    @Test
    void create_shouldSaveUser() {
        User user = User.builder()
                .email("test@test.ru")
                .login("testLogin")
                .name("Test Name")
                .birthday(LocalDate.of(2000, 1, 1))
                .build();

        User created = userDbStorage.create(user);

        assertThat(created).isNotNull();
        assertThat(created.getId()).isNotNull();
        assertThat(created.getEmail()).isEqualTo("test@test.ru");
        assertThat(created.getLogin()).isEqualTo("testLogin");
    }

    @Test
    void update_shouldUpdateUser() {
        User user = User.builder()
                .email("test@test.ru")
                .login("testLogin")
                .name("Test Name")
                .birthday(LocalDate.of(2000, 1, 1))
                .build();

        User created = userDbStorage.create(user);

        User updated = User.builder()
                .id(created.getId())
                .email("updated@test.ru")
                .login("updatedLogin")
                .name("Updated Name")
                .birthday(LocalDate.of(2001, 1, 1))
                .build();

        User result = userDbStorage.update(created.getId(), updated);

        assertThat(result).isNotNull();
        assertThat(result.getEmail()).isEqualTo("updated@test.ru");
        assertThat(result.getLogin()).isEqualTo("updatedLogin");
    }

    @Test
    void get_shouldReturnUserById() {
        User user = User.builder()
                .email("test@test.ru")
                .login("testLogin")
                .name("Test Name")
                .birthday(LocalDate.of(2000, 1, 1))
                .build();

        User created = userDbStorage.create(user);

        Optional<User> found = userDbStorage.get(created.getId());

        assertThat(found).isPresent();
        assertThat(found.get().getId()).isEqualTo(created.getId());
        assertThat(found.get().getEmail()).isEqualTo("test@test.ru");
    }

    @Test
    void getAll_shouldReturnAllUsers() {
        User user1 = User.builder()
                .email("test1@test.ru")
                .login("testLogin1")
                .name("Test Name 1")
                .birthday(LocalDate.of(2000, 1, 1))
                .build();
        User user2 = User.builder()
                .email("test2@test.ru")
                .login("testLogin2")
                .name("Test Name 2")
                .birthday(LocalDate.of(2001, 1, 1))
                .build();

        userDbStorage.create(user1);
        userDbStorage.create(user2);

        List<User> users = userDbStorage.getAll().stream().toList();

        assertThat(users).hasSize(2);
    }

    @Test
    void isExist_shouldReturnTrueForExistingUser() {
        User user = User.builder()
                .email("test@test.ru")
                .login("testLogin")
                .name("Test Name")
                .birthday(LocalDate.of(2000, 1, 1))
                .build();

        User created = userDbStorage.create(user);

        boolean exists = userDbStorage.isExist(created.getId());

        assertThat(exists).isTrue();
    }

    @Test
    void isExist_shouldReturnFalseForNonExistingUser() {
        boolean exists = userDbStorage.isExist(999L);

        assertThat(exists).isFalse();
    }

    @Test
    void addFriend_shouldAddFriend() {
        User user1 = User.builder()
                .email("user1@test.ru")
                .login("user1Login")
                .name("User 1")
                .birthday(LocalDate.of(2000, 1, 1))
                .build();
        User user2 = User.builder()
                .email("user2@test.ru")
                .login("user2Login")
                .name("User 2")
                .birthday(LocalDate.of(2001, 1, 1))
                .build();

        User created1 = userDbStorage.create(user1);
        User created2 = userDbStorage.create(user2);

        userDbStorage.addFriend(created1.getId(), created2.getId());

        List<User> friends = userDbStorage.getUserFriends(created1.getId());
        assertThat(friends).hasSize(1);
        assertThat(friends.get(0).getId()).isEqualTo(created2.getId());
    }

    @Test
    void removeFriend_shouldRemoveFriend() {
        User user1 = User.builder()
                .email("user1@test.ru")
                .login("user1Login")
                .name("User 1")
                .birthday(LocalDate.of(2000, 1, 1))
                .build();
        User user2 = User.builder()
                .email("user2@test.ru")
                .login("user2Login")
                .name("User 2")
                .birthday(LocalDate.of(2001, 1, 1))
                .build();

        User created1 = userDbStorage.create(user1);
        User created2 = userDbStorage.create(user2);

        userDbStorage.addFriend(created1.getId(), created2.getId());
        userDbStorage.removeFriend(created1.getId(), created2.getId());

        List<User> friends = userDbStorage.getUserFriends(created1.getId());
        assertThat(friends).isEmpty();
    }

    @Test
    void getCommonFriend_shouldReturnCommonFriends() {
        User user1 = User.builder()
                .email("user1@test.ru")
                .login("user1Login")
                .name("User 1")
                .birthday(LocalDate.of(2000, 1, 1))
                .build();
        User user2 = User.builder()
                .email("user2@test.ru")
                .login("user2Login")
                .name("User 2")
                .birthday(LocalDate.of(2001, 1, 1))
                .build();
        User user3 = User.builder()
                .email("user3@test.ru")
                .login("user3Login")
                .name("User 3")
                .birthday(LocalDate.of(2002, 1, 1))
                .build();

        User created1 = userDbStorage.create(user1);
        User created2 = userDbStorage.create(user2);
        User created3 = userDbStorage.create(user3);

        userDbStorage.addFriend(created1.getId(), created3.getId());
        userDbStorage.addFriend(created2.getId(), created3.getId());

        List<User> common = userDbStorage.getCommonFriend(created1.getId(), created2.getId());

        assertThat(common).hasSize(1);
        assertThat(common.get(0).getId()).isEqualTo(created3.getId());
    }

    @Test
    void getUserFriends_shouldReturnUserFriends() {
        User user1 = User.builder()
                .email("user1@test.ru")
                .login("user1Login")
                .name("User 1")
                .birthday(LocalDate.of(2000, 1, 1))
                .build();
        User user2 = User.builder()
                .email("user2@test.ru")
                .login("user2Login")
                .name("User 2")
                .birthday(LocalDate.of(2001, 1, 1))
                .build();

        User created1 = userDbStorage.create(user1);
        User created2 = userDbStorage.create(user2);

        userDbStorage.addFriend(created1.getId(), created2.getId());

        List<User> friends = userDbStorage.getUserFriends(created1.getId());

        assertThat(friends).hasSize(1);
        assertThat(friends.get(0).getId()).isEqualTo(created2.getId());
    }

    @Test
    void delete_shouldRemoveUserAndFriendships() {
        User user1 = User.builder()
                .email("user1@test.ru")
                .login("user1Login")
                .name("User 1")
                .birthday(LocalDate.of(2000, 1, 1))
                .build();
        User user2 = User.builder()
                .email("user2@test.ru")
                .login("user2Login")
                .name("User 2")
                .birthday(LocalDate.of(2001, 1, 1))
                .build();

        User created1 = userDbStorage.create(user1);
        User created2 = userDbStorage.create(user2);
        userDbStorage.addFriend(created1.getId(), created2.getId());

        userDbStorage.delete(created2.getId());

        assertThat(userDbStorage.isExist(created2.getId())).isFalse();
        assertThat(userDbStorage.getUserFriends(created1.getId())).isEmpty();
    }
}
