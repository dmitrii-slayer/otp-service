package ru.mephi.sf.rest.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

@Data
@NoArgsConstructor
@Schema(description = "Ответ, содержащий детали OTP кода")
public class OtpCodeResponse {
    @Schema(description = "Сгенерированный OTP код", example = "123456")
    private String code;

    @Schema(description = "ID операции, связанной с OTP", example = "login")
    private String operationId;

    @Schema(description = "Временная метка истечения срока действия OTP кода")
    private OffsetDateTime expiresAt;

    public OtpCodeResponse(String code, String operationId, OffsetDateTime expiresAt) {
        this.code = code;
        this.operationId = operationId;
        this.expiresAt = expiresAt;
    }
}
