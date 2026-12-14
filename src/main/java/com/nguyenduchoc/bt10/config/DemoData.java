package com.nguyenduchoc.bt10.config;

import com.nguyenduchoc.bt10.entity.Role;
import com.nguyenduchoc.bt10.entity.User;
import com.nguyenduchoc.bt10.repository.RoleRepository;
import com.nguyenduchoc.bt10.repository.UserRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
class DemoData {
    @Bean
    CommandLineRunner seedUsers(RoleRepository roles, UserRepository users, PasswordEncoder encoder) {
        return args -> {
            Role admin = roles.findByName("ADMIN").orElseGet(() -> roles.save(new Role("ADMIN")));
            Role member = roles.findByName("USER").orElseGet(() -> roles.save(new Role("USER")));
            seed(users, encoder, admin, "admin@example.test", "Quản trị viên", "AdminDemo123!");
            seed(users, encoder, member, "user@example.test", "Người dùng mẫu", "UserDemo123!");
            seed(users, encoder, member, "an@example.test", "Nguyễn Minh An", "AnDemo123!");
            seed(users, encoder, member, "binh@example.test", "Trần Thanh Bình", "BinhDemo123!");
            seed(users, encoder, member, "chi@example.test", "Lê Mai Chi", "ChiDemo123!");
        };
    }

    private void seed(UserRepository users, PasswordEncoder encoder, Role role,
            String email, String fullName, String password) {
        if (users.findByEmailIgnoreCase(email).isEmpty()) {
            users.save(new User(email, fullName, encoder.encode(password), role));
        }
    }
}
