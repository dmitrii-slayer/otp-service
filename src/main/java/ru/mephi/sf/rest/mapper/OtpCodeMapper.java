package ru.mephi.sf.mapper;

import org.springframework.stereotype.Component;
import ru.mephi.sf.model.OtpCode;
import ru.mephi.sf.rest.dto.OtpCodeResponse;

@Component
public class OtpCodeMapper {

    public OtpCodeResponse toResponse(OtpCode otpCode) {
        if (otpCode == null) {
            return null;
        }

        return new OtpCodeResponse(
                otpCode.getCode(),
                otpCode.getOperationId(),
                otpCode.getExpiresAt()
        );
    }
}
