package com.example.worldmap.controller;

import com.example.worldmap.dto.PinCreateRequest;
import com.example.worldmap.dto.PinResponse;
import com.example.worldmap.dto.PinUpdateRequest;
import com.example.worldmap.model.User;
import com.example.worldmap.service.PinService;
import com.example.worldmap.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pins")
@RequiredArgsConstructor
public class PinController {

    private final PinService pinService;
    private final UserService userService;

    @GetMapping
    public ResponseEntity<List<PinResponse>> listPins(@AuthenticationPrincipal UserDetails principal) {
        User user = userService.getByUsername(principal.getUsername());
        return ResponseEntity.ok(pinService.listPins(user));
    }

    @PostMapping
    public ResponseEntity<PinResponse> createPin(@AuthenticationPrincipal UserDetails principal,
                                                 @Valid @RequestBody PinCreateRequest request) {
        User user = userService.getByUsername(principal.getUsername());
        PinResponse resp = pinService.createPin(user, request);
        return ResponseEntity.ok(resp);
    }

    @PutMapping("/{id}")
    public ResponseEntity<PinResponse> updatePin(@AuthenticationPrincipal UserDetails principal,
                                                 @PathVariable Long id,
                                                 @Valid @RequestBody PinUpdateRequest request) {
        User user = userService.getByUsername(principal.getUsername());
        PinResponse resp = pinService.updatePin(user, id, request);
        return ResponseEntity.ok(resp);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletePin(@AuthenticationPrincipal UserDetails principal,
                                       @PathVariable Long id) {
        User user = userService.getByUsername(principal.getUsername());
        pinService.deletePin(user, id);
        return ResponseEntity.ok().body(java.util.Map.of("deleted", true));
    }
}