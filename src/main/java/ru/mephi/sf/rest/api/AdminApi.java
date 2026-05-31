package ru.mephi.sf.rest.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.mephi.sf.rest.dto.OtpConfigurationRequest;
import ru.mephi.sf.rest.dto.OtpConfigurationResponse;
import ru.mephi.sf.rest.dto.UserResponse;

import java.util.List;

@RequestMapping("/api/admin")
@Tag(name = "Администрирование", description = "Административные эндпоинты для управления конфигурацией и пользователями")
public interface AdminApi {

    @GetMapping("/configuration")
    @Operation(
            summary = "Получение конфигурации OTP",
            description = "Получает текущую конфигурацию OTP",
            security = @SecurityRequirement(name = "bearerAuth"),
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Конфигурация успешно получена",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = OtpConfigurationResponse.class)
                            )
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "Конфигурация не найдена",
                            content = @Content()
                    )
            }
    )
    ResponseEntity<OtpConfigurationResponse> getConfiguration();

    @PutMapping("/configuration")
    @Operation(
            summary = "Обновление конфигурации OTP",
            description = "Обновляет параметры конфигурации OTP",
            security = @SecurityRequirement(name = "bearerAuth"),
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Конфигурация успешно обновлена",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = OtpConfigurationResponse.class)
                            )
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Неверные параметры конфигурации",
                            content = @Content()
                    )
            }
    )
    ResponseEntity<OtpConfigurationResponse> updateConfiguration(@RequestBody OtpConfigurationRequest config);

    @GetMapping("/users")
    @Operation(
            summary = "Получение всех пользователей",
            description = "Получает список всех пользователей",
            security = @SecurityRequirement(name = "bearerAuth"),
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Пользователи успешно получены",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = UserResponse.class)
                            )
                    )
            }
    )
    ResponseEntity<List<UserResponse>> getAllUsers();

    @DeleteMapping("/users/{userId}")
    @Operation(
            summary = "Удаление пользователя",
            description = "Удаляет пользователя по ID",
            security = @SecurityRequirement(name = "bearerAuth"),
            responses = {
                    @ApiResponse(
                            responseCode = "204",
                            description = "Пользователь успешно удален",
                            content = @Content()
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "Пользователь не найден",
                            content = @Content()
                    )
            }
    )
    ResponseEntity<Void> deleteUser(@PathVariable Long userId);
}
