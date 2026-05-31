package ru.mephi.sf.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import ru.mephi.sf.dao.UserDao;
import ru.mephi.sf.exception.AdminAlreadyExistsException;
import ru.mephi.sf.exception.UserAlreadyExistsException;
import ru.mephi.sf.model.Role;
import ru.mephi.sf.model.User;
import ru.mephi.sf.security.JwtTokenProvider;

import java.time.OffsetDateTime;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserDao userDao;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;

    public String authenticateUser(String username, String password) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(username, password)
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);

        return tokenProvider.generateToken(authentication);
    }

    public User registerUser(String username, String password, Role role) {
        if (userDao.existsByUsername(username)) {
            throw new UserAlreadyExistsException("Username is already taken!");
        }

        if (role == Role.ADMIN && userDao.existsAdmin()) {
            throw new AdminAlreadyExistsException("Admin user already exists!");
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(role);
        user.setCreatedAt(OffsetDateTime.now());

        return userDao.save(user);
    }
}
