package ru.mephi.sf.rest.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

@Data
@NoArgsConstructor
@Schema(description = "Ответ, содержащий параметры конфигурации OTP")
public class OtpConfigurationResponse {
    @Schema(description = "Длина сгенерированного OTP кода", example = "6")
    private Integer codeLength;

    @Schema(description = "Время истечения срока действия в минутах", example = "5")
    private Integer expiryMinutes;

    @Schema(description = "Временная метка последнего обновления")
    private OffsetDateTime updatedAt;

    public OtpConfigurationResponse(Integer codeLength, Integer expiryMinutes, OffsetDateTime updatedAt) {
        this.codeLength = codeLength;
        this.expiryMinutes = expiryMinutes;
        this.updatedAt = updatedAt;
    }
}
