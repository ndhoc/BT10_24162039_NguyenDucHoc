package com.nguyenduchoc.bt10.mapper;

import com.nguyenduchoc.bt10.dto.UserResponse;
import com.nguyenduchoc.bt10.entity.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {
    public UserResponse toResponse(User user) {
        return new UserResponse(user.getEmail(), user.getFullName(), user.getRole().getName());
    }
}
