package ru.mephi.sf.rest.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@Schema(description = "Ответ, содержащий результат валидации OTP")
public class ValidateOtpResponse {
    @Schema(description = "Указывает, является ли OTP код валидным", example = "true")
    private boolean valid;

    public ValidateOtpResponse(boolean valid) {
        this.valid = valid;
    }
}
