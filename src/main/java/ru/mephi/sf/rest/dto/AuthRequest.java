package ru.mephi.sf.rest.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Запрос на аутентификацию пользователя")
public class AuthRequest {
    @Schema(description = "Имя пользователя для аутентификации", example = "test_user")
    private String username;

    @Schema(description = "Пароль для аутентификации", example = "secret123")
    private String password;
}
