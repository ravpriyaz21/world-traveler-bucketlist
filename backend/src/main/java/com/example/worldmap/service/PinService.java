package com.example.worldmap.service;

import com.example.worldmap.dto.HeatmapEntryDto;
import com.example.worldmap.dto.PinCreateRequest;
import com.example.worldmap.dto.PinResponse;
import com.example.worldmap.dto.PinUpdateRequest;
import com.example.worldmap.model.Pin;
import com.example.worldmap.model.User;
import com.example.worldmap.repository.PinRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class PinService {

    private final PinRepository pinRepository;

    @Transactional
    public PinResponse createPin(User user, PinCreateRequest req) {
        int notesLen = (req.getNotes() == null ? 0 : req.getNotes().length());
        log.info("event=pin_create_attempt userId={} countryCode={} status={} priority={} notesLen={}",
                user.getId(),
                req.getCountryCode(),
                req.getStatus(),
                req.getPriority(),
                notesLen);
        Pin pin = Pin.builder()
                .user(user)
                .countryCode(req.getCountryCode())
                .status(req.getStatus())
                .priority(req.getPriority())
                .notes(req.getNotes())
                .build();
        pin = pinRepository.save(pin);
        log.info("event=pin_create_success userId={} pinId={} countryCode={}", user.getId(), pin.getId(), pin.getCountryCode());
        return toDto(pin);
    }

    public List<PinResponse> listPins(User user) {
        List<Pin> pins = pinRepository.findByUser(user);
        log.info("event=pin_list userId={} count={}", user.getId(), pins.size());
        List<PinResponse> result = new ArrayList<>();
        for (Pin p : pins) {
            result.add(toDto(p));
        }
        return result;
    }

    @Transactional
    public PinResponse updatePin(User user, Long pinId, PinUpdateRequest req) {
        int notesLen = (req.getNotes() == null ? 0 : req.getNotes().length());
        log.info("event=pin_update_attempt userId={} pinId={} status={} priority={} notesLen={}",
                user.getId(), pinId, req.getStatus(), req.getPriority(), notesLen);
        Pin pin = pinRepository.findById(pinId)
                .orElseThrow(() -> new IllegalArgumentException("Pin not found"));
        if (!pin.getUser().getId().equals(user.getId())) {
            log.warn("event=pin_update_forbidden userId={} pinId={} ownerId={}", user.getId(), pinId, pin.getUser().getId());
            throw new SecurityException("Forbidden");
        }
        pin.setStatus(req.getStatus());
        pin.setPriority(req.getPriority());
        pin.setNotes(req.getNotes());
        pin = pinRepository.save(pin);
        log.info("event=pin_update_success userId={} pinId={} countryCode={}", user.getId(), pin.getId(), pin.getCountryCode());
        return toDto(pin);
    }

    @Transactional
    public void deletePin(User user, Long id) {
        log.info("event=pin_delete_attempt userId={} pinId={}", user.getId(), id);
        Pin pin = pinRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Pin not found"));
        if (!pin.getUser().getId().equals(user.getId())) {
            log.warn("event=pin_delete_forbidden userId={} pinId={} ownerId={}", user.getId(), id, pin.getUser().getId());
            throw new SecurityException("Forbidden");
        }
        pinRepository.delete(pin);
        log.info("event=pin_delete_success userId={} pinId={} countryCode={}", user.getId(), id, pin.getCountryCode());
    }

    public List<HeatmapEntryDto> getHeatmap() {
        List<Object[]> raw = pinRepository.aggregateByCountry();
        log.info("event=heatmap_aggregate resultRows={}", raw.size());
        List<HeatmapEntryDto> list = new ArrayList<>();
        for (Object[] row : raw) {
            String code = (String) row[0];
            Long count = (row[1] instanceof Long) ? (Long) row[1] : ((Number) row[1]).longValue();
            list.add(new HeatmapEntryDto(code, count));
        }
        return list;
    }

    private PinResponse toDto(Pin pin) {
        PinResponse dto = new PinResponse();
        dto.setId(pin.getId());
        dto.setCountryCode(pin.getCountryCode());
        dto.setStatus(pin.getStatus());
        dto.setPriority(pin.getPriority());
        dto.setNotes(pin.getNotes());
        return dto;
    }
}