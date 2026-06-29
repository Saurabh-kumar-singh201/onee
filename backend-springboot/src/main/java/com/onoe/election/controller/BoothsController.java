package com.onoe.election.controller;

import com.onoe.election.model.Booths;
import com.onoe.election.model.Officer;
import com.onoe.election.service.BoothService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/booths")
public class BoothsController {

    @Autowired
    private BoothService boothService;

    @GetMapping("/all")
    public ResponseEntity<Map<String, Object>> getAllBooths(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(required = false) String stateCode,
            @RequestParam(required = false) String pcCode,
            @RequestParam(required = false) String acCode) {
        var result = boothService.getAllBooths(page, limit, stateCode, pcCode, acCode);
        return ResponseEntity.ok(Map.of("success", true, "data", result));
    }

    @PostMapping("/create")
    public ResponseEntity<Map<String, Object>> createBooth(@RequestBody Booths data) {
        var booth = boothService.createBooth(data);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("success", true, "data", booth));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateBooth(@PathVariable String id, @RequestBody Booths data) {
        var booth = boothService.updateBooth(id, data);
        return ResponseEntity.ok(Map.of("success", true, "data", booth));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteBooth(@PathVariable String id) {
        boothService.deleteBooth(id);
        return ResponseEntity.ok(Map.of("success", true, "message", "Booth deleted successfully"));
    }

    @GetMapping("/{acsCode}")
    public ResponseEntity<Map<String, Object>> getByAcsCode(@PathVariable String acsCode) {
        var booths = boothService.getByAcsCode(acsCode);
        return ResponseEntity.ok(Map.of("success", true, "data", booths));
    }

    private Officer getCurrentOfficer() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return (Officer) auth.getPrincipal();
    }
}
