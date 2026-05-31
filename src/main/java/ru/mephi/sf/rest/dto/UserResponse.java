package ru.mephi.sf.rest.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

@Data
@NoArgsConstructor
@Schema(description = "Ответ, содержащий информацию о пользователе")
public class UserResponse {
    @Schema(description = "Уникальный идентификатор пользователя", example = "1")
    private Long id;

    @Schema(description = "Имя пользователя", example = "test_user")
    private String username;

    @Schema(description = "Роль пользователя", example = "USER")
    private String role;

    @Schema(description = "Временная метка создания пользователя")
    private OffsetDateTime createdAt;

    public UserResponse(Long id, String username, String role, OffsetDateTime createdAt) {
        this.id = id;
        this.username = username;
        this.role = role;
        this.createdAt = createdAt;
    }
}
