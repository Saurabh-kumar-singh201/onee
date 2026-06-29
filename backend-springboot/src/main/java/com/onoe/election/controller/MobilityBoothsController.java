package com.onoe.election.controller;

import com.onoe.election.model.MobilityBooths;
import com.onoe.election.service.MobilityBoothService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/mobility-booths")
public class MobilityBoothsController {

    @Autowired
    private MobilityBoothService mobilityBoothService;

    @GetMapping("/nearest")
    public ResponseEntity<Map<String, Object>> getNearest(
            @RequestParam double lat,
            @RequestParam double lon) {
        var booths = mobilityBoothService.getNearest(lat, lon);
        return ResponseEntity.ok(Map.of("success", true, "data", booths));
    }

    @GetMapping("/all")
    public ResponseEntity<Map<String, Object>> getAll(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(defaultValue = "") String search,
            @RequestParam(required = false) Boolean isActive) {
        var result = mobilityBoothService.getAllPaged(page, limit, search, isActive);
        return ResponseEntity.ok(Map.of("success", true, "data", result));
    }

    @PostMapping("/create")
    public ResponseEntity<Map<String, Object>> create(@RequestBody MobilityBooths data) {
        var booth = mobilityBoothService.create(data);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("success", true, "data", booth));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> update(@PathVariable String id, @RequestBody MobilityBooths data) {
        var booth = mobilityBoothService.update(id, data);
        return ResponseEntity.ok(Map.of("success", true, "data", booth));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> delete(@PathVariable String id) {
        mobilityBoothService.delete(id);
        return ResponseEntity.ok(Map.of("success", true, "message", "Mobility booth deleted successfully"));
    }
}
