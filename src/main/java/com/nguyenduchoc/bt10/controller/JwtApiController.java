package com.nguyenduchoc.bt10.controller;

import com.nguyenduchoc.bt10.entity.Role;
import com.nguyenduchoc.bt10.entity.User;
import com.nguyenduchoc.bt10.dto.LoginRequest;
import com.nguyenduchoc.bt10.dto.RegisterRequest;
import com.nguyenduchoc.bt10.dto.TokenPair;
import com.nguyenduchoc.bt10.dto.TokenRequest;
import com.nguyenduchoc.bt10.dto.UserResponse;
import com.nguyenduchoc.bt10.mapper.UserMapper;
import com.nguyenduchoc.bt10.repository.RoleRepository;
import com.nguyenduchoc.bt10.repository.UserRepository;
import com.nguyenduchoc.bt10.service.TokenManager;

import jakarta.validation.Valid;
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
    private final UserRepository users;
    private final RoleRepository roles;
    private final PasswordEncoder passwords;
    private final AuthenticationManager authenticationManager;
    private final TokenManager tokenManager;
    private final UserMapper mapper;

    public JwtApiController(UserRepository users, RoleRepository roles, PasswordEncoder passwords,
            AuthenticationManager authenticationManager, TokenManager tokenManager, UserMapper mapper) {
        this.users = users;
        this.roles = roles;
        this.passwords = passwords;
        this.authenticationManager = authenticationManager;
        this.tokenManager = tokenManager;
        this.mapper = mapper;
    }

    @PostMapping("/auth/signup")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@Valid @RequestBody RegisterRequest request) {
        if (users.findByEmailIgnoreCase(request.email().strip()).isPresent())
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");
        Role userRole = roles.findByName("USER")
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "USER role missing"));
        return mapper.toResponse(users.save(new User(request.email().strip(), request.fullName().strip(),
                passwords.encode(request.password()), userRole)));
    }

    @PostMapping("/auth/login")
    public TokenPair login(@Valid @RequestBody LoginRequest request) {
        try {
            Authentication auth = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.email(), request.password()));
            return tokenManager.login(auth.getName());
        } catch (AuthenticationException ex) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        }
    }

    @PostMapping("/auth/refresh")
    public TokenPair refresh(@Valid @RequestBody TokenRequest request) {
        return tokenManager.refresh(request.refreshToken());
    }

    @PostMapping("/auth/revoke")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void revoke(@Valid @RequestBody TokenRequest request) {
        tokenManager.revoke(request.refreshToken());
    }

    @GetMapping("/users/me")
    public UserResponse me(Authentication authentication) {
        return mapper.toResponse(users.findByEmailIgnoreCase(authentication.getName()).orElseThrow());
    }

    @GetMapping("/users")
    public List<UserResponse> all() {
        return users.findAll().stream().map(mapper::toResponse).toList();
    }
}

