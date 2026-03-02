package com.campusnexus.service;

import com.campusnexus.dto.AuthResponse;
import com.campusnexus.dto.LoginRequest;
import com.campusnexus.entity.AppUser;
import com.campusnexus.exception.ApiException;
import com.campusnexus.repository.AppUserRepository;
import com.campusnexus.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final AppUserRepository userRepository;
    private final PasswordEncoder encoder;
    private final JwtService jwtService;

    public AuthService(AppUserRepository userRepository, PasswordEncoder encoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.encoder = encoder;
        this.jwtService = jwtService;
    }

    public AuthResponse login(LoginRequest request) {
        AppUser user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new ApiException("Invalid credentials"));
        if (!encoder.matches(request.getPassword(), user.getPassword())) {
            throw new ApiException("Invalid credentials");
        }
        return new AuthResponse(jwtService.generateToken(user), user.getRole().name(), user.getUsername());
    }
}
