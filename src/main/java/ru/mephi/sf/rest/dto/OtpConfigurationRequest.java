package ru.mephi.sf.rest.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@Schema(description = "Параметры конфигурации OTP")
public class OtpConfigurationRequest {
    @Schema(description = "Длина сгенерированного OTP кода", example = "6")
    private Integer codeLength;

    @Schema(description = "Время истечения срока действия в минутах", example = "5")
    private Integer expiryMinutes;
}
