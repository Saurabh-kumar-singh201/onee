package com.onoe.election.controller;

import com.onoe.election.model.Pcs;
import com.onoe.election.service.PcsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/pcs")
public class PcsController {

    @Autowired
    private PcsService pcsService;

    @GetMapping("/list")
    public ResponseEntity<Map<String, Object>> getAllPcs() {
        var list = pcsService.getAllPcs();
        return ResponseEntity.ok(Map.of("success", true, "data", list));
    }

    @GetMapping("/all")
    public ResponseEntity<Map<String, Object>> getAllPcsPaged(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(required = false) String stateCode) {
        var result = pcsService.getAllPcsPaged(page, limit, stateCode);
        return ResponseEntity.ok(Map.of("success", true, "data", result));
    }

    @GetMapping("/by-state/{stateCode}")
    public ResponseEntity<Map<String, Object>> getByStateCode(@PathVariable String stateCode) {
        var list = pcsService.getByStateCode(stateCode);
        return ResponseEntity.ok(Map.of("success", true, "data", list));
    }

    @PostMapping("/create")
    public ResponseEntity<Map<String, Object>> createPc(@RequestBody Pcs data) {
        var pc = pcsService.createPc(data);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("success", true, "data", pc));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updatePc(@PathVariable String id, @RequestBody Pcs data) {
        var pc = pcsService.updatePc(id, data);
        return ResponseEntity.ok(Map.of("success", true, "data", pc));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deletePc(@PathVariable String id) {
        pcsService.deletePc(id);
        return ResponseEntity.ok(Map.of("success", true, "message", "PC deleted successfully"));
    }
}
