package ru.mephi.sf.rest.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import ru.mephi.sf.mapper.OtpConfigurationMapper;
import ru.mephi.sf.mapper.UserMapper;
import ru.mephi.sf.model.OtpConfiguration;
import ru.mephi.sf.model.User;
import ru.mephi.sf.rest.api.AdminApi;
import ru.mephi.sf.rest.dto.OtpConfigurationRequest;
import ru.mephi.sf.rest.dto.OtpConfigurationResponse;
import ru.mephi.sf.rest.dto.UserResponse;
import ru.mephi.sf.service.OtpConfigurationService;
import ru.mephi.sf.service.UserService;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@RestController
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class AdminController implements AdminApi {

    private final OtpConfigurationService otpConfigurationService;
    private final UserService userService;
    private final OtpConfigurationMapper otpConfigurationMapper;
    private final UserMapper userMapper;

    @Override
    public ResponseEntity<OtpConfigurationResponse> getConfiguration() {
        log.info("Admin request to get OTP configuration");
        return otpConfigurationService.getConfiguration()
                .map(config -> {
                    log.info("OTP configuration retrieved successfully");
                    return ResponseEntity.ok(otpConfigurationMapper.toResponse(config));
                })
                .orElseGet(() -> {
                    log.warn("OTP configuration not found");
                    return ResponseEntity.notFound().build();
                });
    }

    @Override
    public ResponseEntity<OtpConfigurationResponse> updateConfiguration(@RequestBody OtpConfigurationRequest config) {
        log.info("Admin request to update OTP configuration: codeLength={}, expiryMinutes={}",
                config.getCodeLength(), config.getExpiryMinutes());
        OtpConfiguration updatedConfig = otpConfigurationService.updateConfiguration(config.getCodeLength(), config.getExpiryMinutes());
        OtpConfigurationResponse response = otpConfigurationMapper.toResponse(updatedConfig);
        log.info("OTP configuration updated successfully");
        return ResponseEntity.ok(response);
    }

    @Override
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        log.info("Admin request to get all users");
        List<User> users = userService.getAllUsers();
        List<UserResponse> responses = users.stream()
                .map(userMapper::toResponse)
                .collect(Collectors.toList());
        log.info("Retrieved {} users", users.size());
        return ResponseEntity.ok(responses);
    }

    @Override
    public ResponseEntity<Void> deleteUser(@PathVariable Long userId) {
        log.info("Admin request to delete user with ID: {}", userId);
        userService.deleteUser(userId);
        log.info("User with ID {} deleted successfully", userId);
        return ResponseEntity.noContent().build();
    }
}
