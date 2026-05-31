package ru.mephi.sf.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.mephi.sf.dao.OtpConfigurationDao;
import ru.mephi.sf.exception.InvalidConfigurationException;
import ru.mephi.sf.model.OtpConfiguration;

import java.time.OffsetDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class OtpConfigurationService {

    private final OtpConfigurationDao otpConfigurationDao;

    public Optional<OtpConfiguration> getConfiguration() {
        return otpConfigurationDao.findFirst();
    }

    public OtpConfiguration updateConfiguration(Integer codeLength, Integer expiryMinutes) {
        if (codeLength < 4 || codeLength > 10) {
            throw new InvalidConfigurationException("Code length must be between 4 and 10");
        }

        if (expiryMinutes < 1 || expiryMinutes > 60) {
            throw new InvalidConfigurationException("Expiry minutes must be between 1 and 60");
        }

        OtpConfiguration config = new OtpConfiguration();
        config.setCodeLength(codeLength);
        config.setExpiryMinutes(expiryMinutes);
        config.setUpdatedAt(OffsetDateTime.now());

        return otpConfigurationDao.save(config);
    }
}
