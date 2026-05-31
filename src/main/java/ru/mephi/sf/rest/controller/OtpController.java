package ru.mephi.sf.rest.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RestController;
import ru.mephi.sf.mapper.OtpCodeMapper;
import ru.mephi.sf.model.OtpCode;
import ru.mephi.sf.model.User;
import ru.mephi.sf.rest.api.OtpApi;
import ru.mephi.sf.rest.dto.OtpCodeResponse;
import ru.mephi.sf.rest.dto.ValidateOtpResponse;
import ru.mephi.sf.service.EmailNotificationService;
import ru.mephi.sf.service.FileNotificationService;
import ru.mephi.sf.service.OtpService;
import ru.mephi.sf.service.SmsNotificationService;
import ru.mephi.sf.service.TelegramNotificationService;
import ru.mephi.sf.service.UserService;

import java.security.Principal;

@Slf4j
@RestController
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class OtpController implements OtpApi {

    private final OtpService otpService;
    private final EmailNotificationService emailNotificationService;
    private final SmsNotificationService smsNotificationService;
    private final TelegramNotificationService telegramNotificationService;
    private final FileNotificationService fileNotificationService;
    private final OtpCodeMapper otpCodeMapper;
    private final UserService userService;

    @Override
    public ResponseEntity<OtpCodeResponse> generateOtp(
            String operationId,
            String email,
            String phone,
            String telegram,
            Principal principal) {

        String username = principal.getName();
        log.info("OTP generation request for user: {} with operationId: {}", username, operationId);

        User user = userService.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));

        OtpCode otpCode = otpService.generateOtp(user.getId(), operationId);

        if (email != null && !email.isEmpty()) {
            emailNotificationService.sendCode(email, otpCode.getCode());
            log.info("OTP code sent to email: {}", email);
        }

        if (phone != null && !phone.isEmpty()) {
            smsNotificationService.sendCode(phone, otpCode.getCode());
            log.info("OTP code sent to phone: {}", phone);
        }

        if (telegram != null && !telegram.isEmpty()) {
            telegramNotificationService.sendCode(telegram, otpCode.getCode());
            log.info("OTP code sent to telegram: {}", telegram);
        }

        fileNotificationService.saveCode(username, otpCode.getCode());
        log.info("OTP code saved to file for user: {}", username);

        OtpCodeResponse response = otpCodeMapper.toResponse(otpCode);
        log.info("OTP code generated successfully for user: {}", username);
        return ResponseEntity.ok(response);
    }

    @Override
    public ResponseEntity<ValidateOtpResponse> validateOtp(String code, String operationId) {
        log.info("OTP validation request for operationId: {}", operationId);
        boolean isValid = otpService.validateOtp(code, operationId).isPresent();
        if (isValid) {
            log.info("OTP validation successful for operationId: {}", operationId);
        } else {
            log.warn("OTP validation failed for operationId: {}", operationId);
        }
        return ResponseEntity.ok(new ValidateOtpResponse(isValid));
    }
}
