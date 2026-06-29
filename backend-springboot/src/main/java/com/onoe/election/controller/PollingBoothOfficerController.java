package com.onoe.election.controller;

import com.onoe.election.dto.request.LoginRequest;
import com.onoe.election.dto.request.CreatePollingBoothOfficerRequest;
import com.onoe.election.model.Officer;
import com.onoe.election.service.PollingBoothOfficerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/polling-booth-officers")
public class PollingBoothOfficerController {

    @Autowired
    private PollingBoothOfficerService pollingBoothOfficerService;

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody LoginRequest request) {
        var result = pollingBoothOfficerService.login(request);
        return ResponseEntity.ok(Map.of("success", true, "data", result));
    }

    @PostMapping("/create")
    public ResponseEntity<Map<String, Object>> create(@RequestBody CreatePollingBoothOfficerRequest request) {
        Officer current = getCurrentOfficer();
        var officer = pollingBoothOfficerService.create(request, current);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("success", true, "data", officer));
    }

    @GetMapping("/my-polling-booth-officers")
    public ResponseEntity<Map<String, Object>> getMyOfficers() {
        Officer current = getCurrentOfficer();
        var officers = pollingBoothOfficerService.getMyOfficers(current);
        return ResponseEntity.ok(Map.of("success", true, "data", officers));
    }

    @GetMapping("/booths")
    public ResponseEntity<Map<String, Object>> getBooths() {
        Officer current = getCurrentOfficer();
        var booths = pollingBoothOfficerService.getBooths(current);
        return ResponseEntity.ok(Map.of("success", true, "data", booths));
    }

    @GetMapping("/mobility-booths")
    public ResponseEntity<Map<String, Object>> getMobilityBooths() {
        Officer current = getCurrentOfficer();
        var booths = pollingBoothOfficerService.getMobilityBooths(current);
        return ResponseEntity.ok(Map.of("success", true, "data", booths));
    }

    @PostMapping("/assign-booth")
    public ResponseEntity<Map<String, Object>> assignBooth(@RequestBody Map<String, String> body) {
        String officerId = body.get("officerId");
        String boothId = body.get("boothId");
        pollingBoothOfficerService.assignBooth(officerId, boothId);
        return ResponseEntity.ok(Map.of("success", true, "message", "Booth assigned successfully"));
    }

    @PostMapping("/assign-mobility-booth")
    public ResponseEntity<Map<String, Object>> assignMobilityBooth(@RequestBody Map<String, String> body) {
        String officerId = body.get("officerId");
        String mobilityBoothId = body.get("mobilityBoothId");
        pollingBoothOfficerService.assignMobilityBooth(officerId, mobilityBoothId);
        return ResponseEntity.ok(Map.of("success", true, "message", "Mobility booth assigned successfully"));
    }

    private Officer getCurrentOfficer() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return (Officer) auth.getPrincipal();
    }
}
