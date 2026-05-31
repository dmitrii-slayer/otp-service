package ru.mephi.sf.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.mephi.sf.dao.OtpCodeDao;
import ru.mephi.sf.dao.OtpConfigurationDao;
import ru.mephi.sf.exception.ExpiredOtpException;
import ru.mephi.sf.exception.InvalidConfigurationException;
import ru.mephi.sf.exception.InvalidOtpException;
import ru.mephi.sf.exception.UsedOtpException;
import ru.mephi.sf.model.OtpCode;
import ru.mephi.sf.model.OtpConfiguration;
import ru.mephi.sf.model.OtpStatus;

import java.security.SecureRandom;
import java.time.OffsetDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class OtpService {

    private final OtpCodeDao otpCodeDao;
    private final OtpConfigurationDao otpConfigurationDao;
    private final SecureRandom random = new SecureRandom();

    public OtpCode generateOtp(Long userId, String operationId) {
        OtpConfiguration config = otpConfigurationDao.findFirst()
                .orElseThrow(() -> new InvalidConfigurationException("OTP configuration not found"));

        String code = generateNumericCode(config.getCodeLength());

        OffsetDateTime now = OffsetDateTime.now();
        OffsetDateTime expiresAt = now.plusMinutes(config.getExpiryMinutes());

        OtpCode otpCode = new OtpCode();
        otpCode.setUserId(userId);
        otpCode.setCode(code);
        otpCode.setOperationId(operationId);
        otpCode.setStatus(OtpStatus.ACTIVE);
        otpCode.setCreatedAt(now);
        otpCode.setExpiresAt(expiresAt);

        return otpCodeDao.save(otpCode);
    }

    public Optional<OtpCode> validateOtp(String code, String operationId) {
        Optional<OtpCode> otpCodeOpt = otpCodeDao.findByCodeAndOperationId(code, operationId);

        if (otpCodeOpt.isEmpty()) {
            throw new InvalidOtpException("Invalid OTP code or operation ID");
        }

        OtpCode otpCode = otpCodeOpt.get();

        if (otpCode.getExpiresAt().isBefore(OffsetDateTime.now())) {
            otpCode.setStatus(OtpStatus.EXPIRED);
            otpCodeDao.updateStatus(otpCode.getId(), OtpStatus.EXPIRED);
            throw new ExpiredOtpException("OTP code has expired");
        }

        if (otpCode.getStatus() == OtpStatus.USED) {
            throw new UsedOtpException("OTP code has already been used");
        }

        otpCode.setStatus(OtpStatus.USED);
        otpCode.setUsedAt(OffsetDateTime.now());
        otpCodeDao.updateStatus(otpCode.getId(), OtpStatus.USED);
        otpCodeDao.updateUsedAt(otpCode.getId(), OffsetDateTime.now());

        return Optional.of(otpCode);
    }

    private String generateNumericCode(int length) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append(random.nextInt(10));
        }
        return sb.toString();
    }
}
