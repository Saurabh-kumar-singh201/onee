package com.onoe.election.controller;

import com.onoe.election.model.States;
import com.onoe.election.service.StateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/states")
public class StateController {

    @Autowired
    private StateService stateService;

    @GetMapping("/")
    public ResponseEntity<Map<String, Object>> getAllStates() {
        var states = stateService.getAllStates();
        return ResponseEntity.ok(Map.of("success", true, "data", states));
    }

    @GetMapping("/all")
    public ResponseEntity<Map<String, Object>> getAllStatesPaged(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(defaultValue = "") String search) {
        var result = stateService.getAllStatesPaged(page, limit, search);
        return ResponseEntity.ok(Map.of("success", true, "data", result));
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        long count = stateService.getStatesCount();
        return ResponseEntity.ok(Map.of("success", true, "data", Map.of("count", count)));
    }

    @PostMapping("/create")
    public ResponseEntity<Map<String, Object>> createState(@RequestBody States data) {
        var state = stateService.createState(data);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("success", true, "data", state));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateState(@PathVariable String id, @RequestBody States data) {
        var state = stateService.updateState(id, data);
        return ResponseEntity.ok(Map.of("success", true, "data", state));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteState(@PathVariable String id) {
        stateService.deleteState(id);
        return ResponseEntity.ok(Map.of("success", true, "message", "State deleted successfully"));
    }
}
