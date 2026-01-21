package com.example.worldmap.controller;

import com.example.worldmap.dto.HeatmapEntryDto;
import com.example.worldmap.service.PinService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/heatmap")
@RequiredArgsConstructor
public class HeatmapController {

    private final PinService pinService;

    @GetMapping
    public ResponseEntity<List<HeatmapEntryDto>> getHeatmap() {
        return ResponseEntity.ok(pinService.getHeatmap());
    }
}
