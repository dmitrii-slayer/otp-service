package ru.mephi.sf.rest.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import ru.mephi.sf.rest.dto.AuthRequest;
import ru.mephi.sf.rest.dto.AuthResponse;
import ru.mephi.sf.rest.dto.RegistrationRequest;
import ru.mephi.sf.rest.dto.UserResponse;

@RequestMapping("/api/auth")
@Tag(name = "Аутентификация", description = "Эндпоинты для аутентификации и регистрации пользователей")
public interface AuthApi {

    @PostMapping("/login")
    @Operation(
            summary = "Аутентификация пользователя",
            description = "Аутентифицирует пользователя и возвращает JWT токен",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Аутентификация успешна",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = AuthResponse.class)
                            )
                    ),
                    @ApiResponse(
                            responseCode = "401",
                            description = "Неверные учетные данные",
                            content = @Content()
                    )
            }
    )
    ResponseEntity<AuthResponse> authenticateUser(@Valid @RequestBody AuthRequest loginRequest);

    @PostMapping("/register")
    @Operation(
            summary = "Регистрация нового пользователя",
            description = "Регистрирует новую учетную запись пользователя",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Пользователь успешно зарегистрирован",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = UserResponse.class)
                            )
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Неверные данные запроса",
                            content = @Content()
                    ),
                    @ApiResponse(
                            responseCode = "409",
                            description = "Имя пользователя уже существует",
                            content = @Content()
                    )
            }
    )
    ResponseEntity<UserResponse> registerUser(@Valid @RequestBody RegistrationRequest request);
}
