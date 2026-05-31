package ru.mephi.sf.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.mephi.sf.dao.OtpCodeDao;
import ru.mephi.sf.dao.UserDao;
import ru.mephi.sf.model.User;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserDao userDao;
    private final OtpCodeDao otpCodeDao;

    public Optional<User> findByUsername(String username) {
        return userDao.findByUsername(username);
    }

    public List<User> getAllUsers() {
        return userDao.findAllUsers();
    }

    @Transactional
    public void deleteUser(Long userId) {
        otpCodeDao.deleteByUserId(userId);
        userDao.deleteById(userId);
    }
}
