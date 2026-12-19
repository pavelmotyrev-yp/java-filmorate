package ru.yandex.practicum.filmorate.repository.user;

import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import ru.yandex.practicum.filmorate.model.User;
import ru.yandex.practicum.filmorate.repository.BaseRepository;
import ru.yandex.practicum.filmorate.repository.UserStorage;

import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
@Primary
public class UserDbStorage extends BaseRepository<User> implements UserStorage {
    private static final String FIND_BY_ID_QUERY = "SELECT u.*, " +
            "(SELECT GROUP_CONCAT(uf.friend_id) FROM user_friends uf WHERE uf.user_id = u.id) AS friends " +
            "FROM users u " +
            "WHERE u.id = ?";
    private static final String FIND_ALL_QUERY = "SELECT u.*, " +
            "(SELECT GROUP_CONCAT(uf.friend_id) FROM user_friends uf WHERE uf.user_id = u.id) AS friends " +
            "FROM users u";
    private static final String EXISTS_BY_ID = "SELECT EXISTS (SELECT 1 FROM users WHERE id = ?)";
    private static final String REMOVE_FRIEND_QUERY = "DELETE FROM user_friends WHERE user_id = ? AND friend_id = ?";
    private static final String GET_COMMON_FRIENDS_QUERY = "SELECT u.*, " +
            "(SELECT GROUP_CONCAT(uf.friend_id) FROM user_friends uf WHERE uf.user_id = u.id) AS friends " +
            "FROM users u " +
            "WHERE u.id IN (" +
            "SELECT f1.friend_id " +
            "FROM user_friends f1 " +
            "INNER JOIN user_friends f2 ON f2.friend_id = f1.friend_id " +
            "WHERE f1.user_id = ? AND f2.user_id = ?)";
    private static final String GET_USER_FRIENDS_QUERY = "SELECT u.*, " +
            "(SELECT GROUP_CONCAT(uf.friend_id) FROM user_friends uf WHERE uf.user_id = u.id) AS friends " +
            "FROM users u WHERE u.id IN (" +
            "SELECT friend_id " +
            "FROM user_friends " +
            "WHERE user_id = ?)";
    private static final String ADD_FRIEND_QUERY = "INSERT INTO user_friends (user_id, friend_id) VALUES (?, ?);";
    private static final String CREATE_USER_QUERY = "INSERT INTO users (email, login, name, birthday) VALUES (?, ?, ?, ?)";
    private static final String UPDATE_USER_QUERY = "UPDATE users SET email = ?, login = ?, name = ?, birthday = ? WHERE id = ?";
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public UserDbStorage(JdbcTemplate jdbcTemplate, UserRowMapper rowMapper) {
        super(jdbcTemplate, rowMapper);
    }

    @Override
    public User create(User user) {
        Long id = createObject(CREATE_USER_QUERY, user.getEmail(), user.getLogin(),
                user.getName(), user.getBirthday().format(formatter));
        user.setId(id);
        return user;
    }

    @Override
    public User update(long id, User user) {
        updateObject(UPDATE_USER_QUERY, user.getEmail(), user.getLogin(), user.getName(),
                user.getBirthday().format(formatter), String.valueOf(id));
        return user;
    }

    @Override
    public Optional<User> get(long id) {
        return getObject(FIND_BY_ID_QUERY, id);
    }

    @Override
    public Collection<User> getAll() {
        return getObjects(FIND_ALL_QUERY);
    }

    @Override
    public boolean isExist(long id) {
        return isObjectExist(EXISTS_BY_ID, id);
    }

    @Override
    public void addFriend(long userId, long friendId) {
        updateObject(ADD_FRIEND_QUERY, String.valueOf(userId), String.valueOf(friendId));
    }

    @Override
    public void removeFriend(long userId, long friendId) {
        updateObject(REMOVE_FRIEND_QUERY, String.valueOf(userId), String.valueOf(friendId));
    }

    @Override
    public List<User> getCommonFriend(long userId, long friendId) {
        return getObjects(GET_COMMON_FRIENDS_QUERY, String.valueOf(userId), String.valueOf(friendId));
    }

    @Override
    public List<User> getUserFriends(long id) {
        return getObjects(GET_USER_FRIENDS_QUERY, String.valueOf(id));
    }
}