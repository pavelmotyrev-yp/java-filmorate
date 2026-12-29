package ru.yandex.practicum.filmorate.repository.user;

import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import ru.yandex.practicum.filmorate.model.User;
import ru.yandex.practicum.filmorate.repository.BaseRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
@Primary
public class UserDbStorage extends BaseRepository<User> implements UserStorage {
    public UserDbStorage(JdbcTemplate jdbcTemplate, UserRowMapper rowMapper) {
        super(jdbcTemplate, rowMapper);
    }

    @Override
    public User create(User user) {
        String query = "INSERT INTO users (email, login, name, birthday) VALUES (?, ?, ?, ?)";
        Long id = createObject(query, user.getEmail(), user.getLogin(), user.getName(), user.getBirthday());
        user.setId(id);
        return user;
    }

    @Override
    public User update(long id, User user) {
        String query = "UPDATE users SET email = ?, login = ?, name = ?, birthday = ? WHERE id = ?";
        updateObject(query, user.getEmail(), user.getLogin(), user.getName(), user.getBirthday(), id);
        return user;
    }

    @Override
    public Optional<User> get(long id) {
        String query = "SELECT u.*, " +
                "(SELECT GROUP_CONCAT(uf.friend_id) FROM user_friends uf WHERE uf.user_id = u.id) AS friends " +
                "FROM users u " +
                "WHERE u.id = ?";
        return getObject(query, id);
    }

    @Override
    public Collection<User> getAll() {
        String query = "SELECT u.*, " +
                "(SELECT GROUP_CONCAT(uf.friend_id) FROM user_friends uf WHERE uf.user_id = u.id) AS friends " +
                "FROM users u";
        return getObjects(query);
    }

    @Override
    public boolean isExist(long id) {
        String query = "SELECT EXISTS (SELECT 1 FROM users WHERE id = ?)";
        return isObjectExist(query, id);
    }

    @Override
    public void addFriend(long userId, long friendId) {
        String query = "INSERT INTO user_friends (user_id, friend_id) VALUES (?, ?);";
        updateObject(query, userId, friendId);
    }

    @Override
    public void removeFriend(long userId, long friendId) {
        String query = "DELETE FROM user_friends WHERE user_id = ? AND friend_id = ?";
        updateObject(query, userId, friendId);
    }

    @Override
    public List<User> getCommonFriend(long userId, long friendId) {
        String query = "SELECT u.*, " +
                "(SELECT GROUP_CONCAT(uf.friend_id) FROM user_friends uf WHERE uf.user_id = u.id) AS friends " +
                "FROM users u " +
                "WHERE u.id IN (" +
                "SELECT f1.friend_id " +
                "FROM user_friends f1 " +
                "INNER JOIN user_friends f2 ON f2.friend_id = f1.friend_id " +
                "WHERE f1.user_id = ? AND f2.user_id = ?)";
        return getObjects(query, userId, friendId);
    }

    @Override
    public List<User> getUserFriends(long id) {
        String query = "SELECT u.*, " +
                "(SELECT GROUP_CONCAT(uf.friend_id) FROM user_friends uf WHERE uf.user_id = u.id) AS friends " +
                "FROM users u WHERE u.id IN (" +
                "SELECT friend_id " +
                "FROM user_friends " +
                "WHERE user_id = ?)";
        return getObjects(query, id);
    }

    @Override
    public void delete(long id) {
        String query = "DELETE FROM users WHERE id = ?";
        updateObject(query, id);
    }
}