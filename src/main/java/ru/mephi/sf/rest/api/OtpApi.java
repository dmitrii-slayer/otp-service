package ru.mephi.sf.rest.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import ru.mephi.sf.rest.dto.OtpCodeResponse;
import ru.mephi.sf.rest.dto.ValidateOtpResponse;

import java.security.Principal;

@RequestMapping("/api/otp")
@Tag(name = "OTP", description = "Эндпоинты для генерации и валидации OTP кодов")
public interface OtpApi {

    @PostMapping("/generate")
    @Operation(
            summary = "Генерация OTP кода",
            description = "Генерирует новый OTP код и отправляет его через указанные каналы",
            security = @SecurityRequirement(name = "bearerAuth"),
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "OTP код успешно сгенерирован",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = OtpCodeResponse.class)
                            )
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Неверные параметры запроса",
                            content = @Content()
                    )
            }
    )
    ResponseEntity<OtpCodeResponse> generateOtp(
            @RequestParam String operationId,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String telegram,
            @Parameter(hidden = true) Principal principal);

    @PostMapping("/validate")
    @Operation(
            summary = "Валидация OTP кода",
            description = "Проверяет валидность OTP кода для определенной операции",
            security = @SecurityRequirement(name = "bearerAuth"),
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Validation result",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = ValidateOtpResponse.class)
                            )
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Неверные параметры запроса",
                            content = @Content()
                    )
            }
    )
    ResponseEntity<ValidateOtpResponse> validateOtp(
            @RequestParam String code,
            @RequestParam String operationId);
}
