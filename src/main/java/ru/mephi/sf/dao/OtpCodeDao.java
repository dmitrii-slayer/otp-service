package ru.mephi.sf.dao;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import ru.mephi.sf.model.OtpCode;
import ru.mephi.sf.model.OtpStatus;

import java.time.OffsetDateTime;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class OtpCodeDao {

    private final JdbcClient jdbcClient;

    private final RowMapper<OtpCode> otpCodeRowMapper = (rs, rowNum) -> {
        OtpCode otpCode = new OtpCode();
        otpCode.setId(rs.getLong("id"));
        otpCode.setUserId(rs.getLong("user_id"));
        otpCode.setCode(rs.getString("code"));
        otpCode.setOperationId(rs.getString("operation_id"));
        otpCode.setStatus(OtpStatus.valueOf(rs.getString("status")));
        otpCode.setCreatedAt(rs.getObject("created_at", OffsetDateTime.class));
        otpCode.setExpiresAt(rs.getObject("expires_at", OffsetDateTime.class));
        otpCode.setUsedAt(rs.getObject("used_at", OffsetDateTime.class));
        return otpCode;
    };

    public Optional<OtpCode> findByCodeAndOperationId(String code, String operationId) {
        String sql = "SELECT * FROM otp_codes WHERE code = ? AND operation_id = ? AND status = 'ACTIVE'";
        return jdbcClient.sql(sql)
                .param(code)
                .param(operationId)
                .query(otpCodeRowMapper)
                .optional();
    }

    public OtpCode save(OtpCode otpCode) {
        String sql = """
                INSERT INTO otp_codes (user_id, code, operation_id, status, created_at, expires_at, used_at) \
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcClient.sql(sql)
                .params(
                        otpCode.getUserId(),
                        otpCode.getCode(),
                        otpCode.getOperationId(),
                        otpCode.getStatus().name(),
                        otpCode.getCreatedAt(),
                        otpCode.getExpiresAt(),
                        otpCode.getUsedAt()
                )
                .update(keyHolder, "id");

        Long id = keyHolder.getKeyAs(Long.class);
        otpCode.setId(id);
        return otpCode;
    }

    public void updateStatus(Long id, OtpStatus status) {
        String sql = "UPDATE otp_codes SET status = ? WHERE id = ?";
        jdbcClient.sql(sql)
                .param(status.name())
                .param(id)
                .update();
    }

    public int markExpiredOtpCodesAsExpired() {
        String sql = "UPDATE otp_codes SET status = 'EXPIRED' WHERE status = 'ACTIVE' AND expires_at <= ?";
        return jdbcClient.sql(sql)
                .param(OffsetDateTime.now())
                .update();
    }

    public void updateUsedAt(Long id, OffsetDateTime usedAt) {
        String sql = "UPDATE otp_codes SET used_at = ? WHERE id = ?";
        jdbcClient.sql(sql)
                .param(usedAt)
                .param(id)
                .update();
    }

    public void deleteByUserId(Long userId) {
        String sql = "DELETE FROM otp_codes WHERE user_id = ?";
        jdbcClient.sql(sql)
                .param(userId)
                .update();
    }
}
