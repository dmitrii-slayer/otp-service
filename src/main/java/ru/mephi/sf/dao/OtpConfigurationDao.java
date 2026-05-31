package ru.mephi.sf.dao;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import ru.mephi.sf.model.OtpConfiguration;

import java.time.OffsetDateTime;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class OtpConfigurationDao {

    private final JdbcClient jdbcClient;

    private final RowMapper<OtpConfiguration> otpConfigurationRowMapper = (rs, rowNum) -> {
        OtpConfiguration config = new OtpConfiguration();
        config.setId(rs.getLong("id"));
        config.setCodeLength(rs.getInt("code_length"));
        config.setExpiryMinutes(rs.getInt("expiry_minutes"));
        config.setUpdatedAt(rs.getObject("updated_at", OffsetDateTime.class));
        return config;
    };

    public Optional<OtpConfiguration> findFirst() {
        String sql = "SELECT * FROM otp_configuration ORDER BY id LIMIT 1";
        return jdbcClient.sql(sql)
                .query(otpConfigurationRowMapper)
                .optional();
    }

    public OtpConfiguration save(OtpConfiguration config) {
        Optional<OtpConfiguration> existingConfig = findFirst();

        if (existingConfig.isPresent()) {
            String sql = "UPDATE otp_configuration SET code_length = ?, expiry_minutes = ?, updated_at = ? WHERE id = ?";
            jdbcClient.sql(sql)
                    .params(config.getCodeLength(), config.getExpiryMinutes(), config.getUpdatedAt(), existingConfig.get().getId())
                    .update();
            config.setId(existingConfig.get().getId());
        } else {
            String sql = "INSERT INTO otp_configuration (code_length, expiry_minutes, updated_at) VALUES (?, ?, ?)";
            KeyHolder keyHolder = new GeneratedKeyHolder();
            jdbcClient.sql(sql)
                    .params(config.getCodeLength(), config.getExpiryMinutes(), config.getUpdatedAt())
                    .update(keyHolder, "id");
            Long id = keyHolder.getKeyAs(Long.class);
            config.setId(id);
        }

        return config;
    }
}
