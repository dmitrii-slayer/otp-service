package ru.mephi.sf.dao;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import ru.mephi.sf.model.Role;
import ru.mephi.sf.model.User;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class UserDao {

    private final JdbcClient jdbcClient;

    private final RowMapper<User> userRowMapper = (rs, rowNum) -> {
        User user = new User();
        user.setId(rs.getLong("id"));
        user.setUsername(rs.getString("username"));
        user.setPassword(rs.getString("password"));
        user.setRole(Role.valueOf(rs.getString("role")));
        user.setCreatedAt(rs.getObject("created_at", OffsetDateTime.class));
        return user;
    };

    public Optional<User> findByUsername(String username) {
        String sql = "SELECT * FROM users WHERE username = ?";
        return jdbcClient.sql(sql)
                .param(username)
                .query(userRowMapper)
                .optional();
    }

    public List<User> findAllUsers() {
        String sql = "SELECT * FROM users WHERE role = 'USER'";
        return jdbcClient.sql(sql)
                .query(userRowMapper)
                .list();
    }

    public User save(User user) {
        String sql = "INSERT INTO users (username, password, role, created_at) VALUES (?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcClient.sql(sql)
                .params(
                        user.getUsername(),
                        user.getPassword(),
                        user.getRole().name(),
                        user.getCreatedAt()
                ).update(keyHolder, "id");
        Long id = keyHolder.getKeyAs(Long.class);
        user.setId(id);
        return user;
    }

    public void deleteById(Long id) {
        String sql = "DELETE FROM users WHERE id = ?";
        jdbcClient.sql(sql)
                .param(id)
                .update();
    }

    public boolean existsByUsername(String username) {
        String sql = "SELECT COUNT(*) FROM users WHERE username = ?";
        return jdbcClient.sql(sql)
                .param(username)
                .query(Integer.class)
                .single() > 0;
    }

    public boolean existsAdmin() {
        String sql = "SELECT EXISTS(SELECT * FROM users WHERE role='ADMIN')";
        return jdbcClient.sql(sql)
                .query(Boolean.class)
                .single();
    }
}
