package ru.mephi.sf.rest.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import ru.mephi.sf.mapper.UserMapper;
import ru.mephi.sf.model.Role;
import ru.mephi.sf.model.User;
import ru.mephi.sf.rest.api.AuthApi;
import ru.mephi.sf.rest.dto.AuthRequest;
import ru.mephi.sf.rest.dto.AuthResponse;
import ru.mephi.sf.rest.dto.RegistrationRequest;
import ru.mephi.sf.rest.dto.UserResponse;
import ru.mephi.sf.service.AuthService;

@Slf4j
@RestController
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class AuthController implements AuthApi {

    private final AuthService authService;
    private final UserMapper userMapper;

    @Override
    public ResponseEntity<AuthResponse> authenticateUser(@Valid @RequestBody AuthRequest loginRequest) {
        log.info("Authentication attempt for user: {}", loginRequest.getUsername());
        String jwt = authService.authenticateUser(loginRequest.getUsername(), loginRequest.getPassword());
        log.info("Authentication successful for user: {}", loginRequest.getUsername());
        return ResponseEntity.ok(new AuthResponse(jwt));
    }

    @Override
    public ResponseEntity<UserResponse> registerUser(@Valid @RequestBody RegistrationRequest request) {
        log.info("Registration attempt for user: {} with role: {}", request.getUsername(), request.getRole());
        User result = authService.registerUser(request.getUsername(), request.getPassword(), Role.valueOf(request.getRole()));
        UserResponse response = userMapper.toResponse(result);
        log.info("Registration successful for user: {}", request.getUsername());
        return ResponseEntity.ok(response);
    }
}
