package com.onoe.election.controller;

import com.onoe.election.model.Acs;
import com.onoe.election.service.AcsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/acs")
public class AcsController {

    @Autowired
    private AcsService acsService;

    @GetMapping("/list")
    public ResponseEntity<Map<String, Object>> getAllAcs() {
        var list = acsService.getAllAcs();
        return ResponseEntity.ok(Map.of("success", true, "data", list));
    }

    @GetMapping("/all")
    public ResponseEntity<Map<String, Object>> getAllAcsPaged(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(required = false) String stateCode,
            @RequestParam(required = false) String pcCode) {
        var result = acsService.getAllAcsPaged(page, limit, stateCode, pcCode);
        return ResponseEntity.ok(Map.of("success", true, "data", result));
    }

    @GetMapping("/by-pc/{pcCode}")
    public ResponseEntity<Map<String, Object>> getByPcCode(@PathVariable String pcCode) {
        var list = acsService.getByPcCode(pcCode);
        return ResponseEntity.ok(Map.of("success", true, "data", list));
    }

    @PostMapping("/create")
    public ResponseEntity<Map<String, Object>> createAc(@RequestBody Acs data) {
        var ac = acsService.createAc(data);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("success", true, "data", ac));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateAc(@PathVariable String id, @RequestBody Acs data) {
        var ac = acsService.updateAc(id, data);
        return ResponseEntity.ok(Map.of("success", true, "data", ac));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteAc(@PathVariable String id) {
        acsService.deleteAc(id);
        return ResponseEntity.ok(Map.of("success", true, "message", "AC deleted successfully"));
    }
}
