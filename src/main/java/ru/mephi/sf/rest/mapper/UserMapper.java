package ru.mephi.sf.mapper;

import org.springframework.stereotype.Component;
import ru.mephi.sf.model.User;
import ru.mephi.sf.rest.dto.UserResponse;

@Component
public class UserMapper {

    public UserResponse toResponse(User user) {
        if (user == null) {
            return null;
        }

        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getRole().name(),
                user.getCreatedAt()
        );
    }
}
