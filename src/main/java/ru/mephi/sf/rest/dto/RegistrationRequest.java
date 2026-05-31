package ru.mephi.sf.rest.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@Schema(description = "Запрос на регистрацию пользователя")
public class RegistrationRequest {
    @Schema(description = "Имя пользователя для новой учетной записи", example = "test_user")
    @NotBlank(message = "Username is required")
    private String username;

    @Schema(description = "Пароль для новой учетной записи", example = "secret123")
    @NotBlank(message = "Password is required")
    private String password;

    @Schema(description = "Роль для нового пользователя", example = "USER", allowableValues = "USER, ADMIN")
    @NotNull(message = "Role is required")
    private String role;
}
