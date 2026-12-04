package com.finpro.backend.service;

import com.finpro.backend.dto.AuthResponse;
import com.finpro.backend.dto.LoginRequest;
import com.finpro.backend.dto.RegisterRequest;
import com.finpro.backend.model.User;
import com.finpro.backend.repository.UserRepository;
import com.finpro.backend.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AuthService(UserRepository users, PasswordEncoder encoder, JwtService jwt) {
        this.users = users;
        this.encoder = encoder;
        this.jwt = jwt;
    }

    public AuthResponse register(RegisterRequest req) {
        String username = req.username().trim();
        if (users.existsByUsername(username)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username sudah dipakai");
        }
        User saved = users.save(new User(username, encoder.encode(req.password())));
        return new AuthResponse(jwt.generateToken(saved.getUsername()), saved.getUsername());
    }

    public AuthResponse login(LoginRequest req) {
        User user = users.findByUsername(req.username().trim())
                .filter(u -> encoder.matches(req.password(), u.getPasswordHash()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Username atau password salah"));
        return new AuthResponse(jwt.generateToken(user.getUsername()), user.getUsername());
    }
}
