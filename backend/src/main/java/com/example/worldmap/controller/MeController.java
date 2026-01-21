package com.example.worldmap.controller;

import com.example.worldmap.dto.UserResponse;
import com.example.worldmap.dto.UserUpdateDto;
import com.example.worldmap.model.User;
import com.example.worldmap.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/me")
@RequiredArgsConstructor
public class MeController {

    private final UserService userService;

    @GetMapping
    public ResponseEntity<UserResponse> getMe(@AuthenticationPrincipal UserDetails principal) {
        User user = userService.getByUsername(principal.getUsername());
        UserResponse resp = new UserResponse();
        resp.setId(user.getId());
        resp.setUsername(user.getUsername());
        resp.setHomeCountry(user.getHomeCountry());
        resp.setThemeColor(user.getThemeColor());
        return ResponseEntity.ok(resp);
    }

    @PatchMapping
    public ResponseEntity<UserResponse> updateMe(@AuthenticationPrincipal UserDetails principal,
                                                 @Valid @RequestBody UserUpdateDto dto) {
        User user = userService.getByUsername(principal.getUsername());
        user = userService.updateUser(user, dto);
        UserResponse resp = new UserResponse();
        resp.setId(user.getId());
        resp.setUsername(user.getUsername());
        resp.setHomeCountry(user.getHomeCountry());
        resp.setThemeColor(user.getThemeColor());
        return ResponseEntity.ok(resp);
    }
}