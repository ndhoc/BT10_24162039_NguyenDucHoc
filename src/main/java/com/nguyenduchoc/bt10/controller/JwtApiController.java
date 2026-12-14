package com.nguyenduchoc.bt10.controller;

import com.nguyenduchoc.bt10.entity.Role;
import com.nguyenduchoc.bt10.entity.User;
import com.nguyenduchoc.bt10.repository.RoleRepository;
import com.nguyenduchoc.bt10.repository.UserRepository;
import com.nguyenduchoc.bt10.service.TokenManager;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping
public class JwtApiController {
    public record RegisterRequest(@NotBlank @Email @Size(max = 254) String email,
            @NotBlank @Size(max = 120) String fullName,
            @NotBlank @Size(min = 8, max = 100) String password) {}
    public record LoginRequest(@NotBlank String email, @NotBlank String password) {}
    public record TokenRequest(@NotBlank String refreshToken) {}
    public record UserResponse(String email, String fullName, String role) {}

    private final UserRepository users;
    private final RoleRepository roles;
    private final PasswordEncoder passwords;
    private final AuthenticationManager authenticationManager;
    private final TokenManager tokenManager;

    public JwtApiController(UserRepository users, RoleRepository roles, PasswordEncoder passwords,
            AuthenticationManager authenticationManager, TokenManager tokenManager) {
        this.users = users;
        this.roles = roles;
        this.passwords = passwords;
        this.authenticationManager = authenticationManager;
        this.tokenManager = tokenManager;
    }

    @PostMapping("/auth/signup")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@Valid @RequestBody RegisterRequest request) {
        if (users.findByEmailIgnoreCase(request.email().strip()).isPresent())
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");
        Role userRole = roles.findByName("USER")
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "USER role missing"));
        return response(users.save(new User(request.email().strip(), request.fullName().strip(),
                passwords.encode(request.password()), userRole)));
    }

    @PostMapping("/auth/login")
    public TokenManager.TokenPair login(@Valid @RequestBody LoginRequest request) {
        try {
            Authentication auth = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.email(), request.password()));
            return tokenManager.login(auth.getName());
        } catch (AuthenticationException ex) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        }
    }

    @PostMapping("/auth/refresh")
    public TokenManager.TokenPair refresh(@Valid @RequestBody TokenRequest request) {
        return tokenManager.refresh(request.refreshToken());
    }

    @PostMapping("/auth/revoke")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void revoke(@Valid @RequestBody TokenRequest request) {
        tokenManager.revoke(request.refreshToken());
    }

    @GetMapping("/users/me")
    public UserResponse me(Authentication authentication) {
        return response(users.findByEmailIgnoreCase(authentication.getName()).orElseThrow());
    }

    @GetMapping("/users")
    public List<UserResponse> all() {
        return users.findAll().stream().map(this::response).toList();
    }

    private UserResponse response(User user) {
        return new UserResponse(user.getEmail(), user.getFullName(), user.getRole().getName());
    }
}

