package com.example.worldmap.controller;

import com.example.worldmap.dto.*;
import com.example.worldmap.model.User;
import com.example.worldmap.security.JwtTokenProvider;
import com.example.worldmap.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final UserService userService;
    private final AuthenticationManager authManager;
    private final JwtTokenProvider jwtTokenProvider;

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        log.info("event=register_attempt username={} homeCountry={} themeColor={}",
                request.getUsername(),
                request.getHomeCountry(),
                request.getThemeColor());
        User user = userService.createUser(
                request.getUsername(),
                request.getPassword(),
                request.getHomeCountry(),
                request.getThemeColor()
        );
        Authentication authentication = authManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );
        String token = jwtTokenProvider.generateToken(authentication, user.getId());
        log.info("event=register_success userId={} username={}", user.getId(), user.getUsername());
        return ResponseEntity.ok(buildAuthResponse(user, token));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        log.info("event=login_attempt username={}", request.getUsername());
        Authentication authentication;
        try {
            authentication = authManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
        } catch (BadCredentialsException ex) {
            log.warn("event=login_failed username={} reason=bad_credentials", request.getUsername());
            throw new BadCredentialsException("Invalid username or password");
        }
        User user = userService.getByUsername(request.getUsername());
        String token = jwtTokenProvider.generateToken(authentication, user.getId());
        log.info("event=login_success userId={} username={}", user.getId(), user.getUsername());
        return ResponseEntity.ok(buildAuthResponse(user, token));
    }

    private AuthResponse buildAuthResponse(User user, String token) {
        UserResponse ur = new UserResponse();
        ur.setId(user.getId());
        ur.setUsername(user.getUsername());
        ur.setHomeCountry(user.getHomeCountry());
        ur.setThemeColor(user.getThemeColor());

        AuthResponse ar = new AuthResponse();
        ar.setToken(token);
        ar.setUser(ur);
        return ar;
    }
}