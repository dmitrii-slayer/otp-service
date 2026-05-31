package ru.mephi.sf.mapper;

import org.springframework.stereotype.Component;
import ru.mephi.sf.model.OtpConfiguration;
import ru.mephi.sf.rest.dto.OtpConfigurationResponse;

@Component
public class OtpConfigurationMapper {

    public OtpConfigurationResponse toResponse(OtpConfiguration config) {
        if (config == null) {
            return null;
        }

        return new OtpConfigurationResponse(
                config.getCodeLength(),
                config.getExpiryMinutes(),
                config.getUpdatedAt()
        );
    }
}
