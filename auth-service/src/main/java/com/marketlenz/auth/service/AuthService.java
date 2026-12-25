package com.marketlenz.auth.service;

import com.marketlenz.auth.dto.AuthDtos.*;
import com.marketlenz.auth.entity.User;
import com.marketlenz.auth.repository.UserRepository;
import com.marketlenz.auth.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {
    private final UserRepository repo;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AuthService(UserRepository r, PasswordEncoder e, JwtService j) {
        repo = r;
        encoder = e;
        jwt = j;
    }

    public UserResponse register(RegisterRequest req) {
        if (repo.existsByUserEmail(req.userEmail()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");
        User u = new User();
        u.setUserName(req.userName());
        u.setUserEmail(req.userEmail().toLowerCase());
        u.setUserPassword(encoder.encode(req.userPassword()));
        u = repo.save(u);
        return new UserResponse(u.getUserId(), u.getUserName(), u.getUserEmail());
    }

    public LoginResponse login(LoginRequest req) {
        User u = repo.findByUserEmail(req.email().toLowerCase()).orElseThrow(() -> new BadCredentialsException("Invalid email or password"));
        if (!encoder.matches(req.password(), u.getUserPassword()))
            throw new BadCredentialsException("Invalid email or password");
        return new LoginResponse(u.getUserId(), u.getUserName(), u.getUserEmail(), jwt.generateToken(u.getUserId(), u.getUserEmail()), "Bearer", jwt.getExpiration() / 1000);
    }
}
