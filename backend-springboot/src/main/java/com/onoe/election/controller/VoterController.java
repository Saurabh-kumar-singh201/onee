package com.onoe.election.controller;

import com.onoe.election.dto.request.AadharCheckRequest;
import com.onoe.election.dto.request.AssignMobilityBoothRequest;
import com.onoe.election.dto.request.MarkDeletedRequest;
import com.onoe.election.dto.request.VerifyMobilityBoothRequest;
import com.onoe.election.dto.request.VoterLoginRequest;
import com.onoe.election.model.Officer;
import com.onoe.election.service.VoterService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/voters")
public class VoterController {

    @Autowired
    private VoterService voterService;

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody VoterLoginRequest request) {
        var result = voterService.login(request);
        return ResponseEntity.ok(Map.of("success", true, "data", result));
    }

    @GetMapping("/all")
    public ResponseEntity<Map<String, Object>> getAllVoters(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(required = false) String state,
            @RequestParam(required = false) String district,
            @RequestParam(required = false) String assembly,
            @RequestParam(required = false) String gender) {
        Map<String, Object> params = new java.util.HashMap<>();
        params.put("page", page);
        params.put("limit", limit);
        params.put("state", state != null ? state : "");
        params.put("district", district != null ? district : "");
        params.put("assembly", assembly != null ? assembly : "");
        params.put("gender", gender != null ? gender : "");
        var result = voterService.getAllVoters(params);
        return ResponseEntity.ok(Map.of("success", true, "data", result));
    }

    @GetMapping("/by-state")
    public ResponseEntity<Map<String, Object>> getByState(
            @RequestParam String state,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit) {
        var result = voterService.getByState(state, page, limit);
        return ResponseEntity.ok(Map.of("success", true, "data", result));
    }

    @PostMapping("/check-aadhar")
    public ResponseEntity<Map<String, Object>> checkAadhar(@RequestBody AadharCheckRequest request) {
        var result = voterService.checkAadhar(request);
        return ResponseEntity.ok(Map.of("success", true, "data", result));
    }

    @GetMapping("/by-booth")
    public ResponseEntity<Map<String, Object>> getByBooth(@RequestParam String boothId) {
        var voters = voterService.getByBooth(boothId);
        return ResponseEntity.ok(Map.of("success", true, "data", voters));
    }

    @GetMapping("/search")
    public ResponseEntity<Map<String, Object>> search(
            @RequestParam(required = false) String phoneNumber,
            @RequestParam(required = false) String aadharNumber,
            @RequestParam(required = false) String uniqueVoterId,
            @RequestParam(required = false) String name) {
        Map<String, Object> params = new java.util.HashMap<>();
        params.put("phoneNumber", phoneNumber != null ? phoneNumber : "");
        params.put("aadharNumber", aadharNumber != null ? aadharNumber : "");
        params.put("uniqueVoterId", uniqueVoterId != null ? uniqueVoterId : "");
        params.put("name", name != null ? name : "");
        var voters = voterService.search(params);
        return ResponseEntity.ok(Map.of("success", true, "data", voters));
    }

    @PostMapping("/mobility/assign")
    public ResponseEntity<Map<String, Object>> assignMobilityBooth(@RequestBody AssignMobilityBoothRequest request) {
        var result = voterService.assignMobilityBooth(request);
        return ResponseEntity.ok(Map.of("success", true, "data", result));
    }

    @PostMapping("/mobility/verify")
    public ResponseEntity<Map<String, Object>> verifyMobilityBooth(@RequestBody VerifyMobilityBoothRequest request) {
        var result = voterService.verifyMobilityBooth(request);
        return ResponseEntity.ok(Map.of("success", true, "data", result));
    }

    @GetMapping("/mobility/requests")
    public ResponseEntity<Map<String, Object>> getMobilityRequests() {
        var requests = voterService.getMobilityRequests();
        return ResponseEntity.ok(Map.of("success", true, "data", requests));
    }

    @PostMapping("/mark-deleted")
    public ResponseEntity<Map<String, Object>> markDeleted(@RequestBody MarkDeletedRequest request) {
        Officer officer = getCurrentOfficer();
        voterService.markDeleted(request, officer);
        return ResponseEntity.ok(Map.of("success", true, "message", "Voter marked as deleted"));
    }

    @GetMapping("/deleted")
    public ResponseEntity<Map<String, Object>> getDeletedVoters(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit) {
        var result = voterService.getDeletedVoters(page, limit);
        return ResponseEntity.ok(Map.of("success", true, "data", result));
    }

    private Officer getCurrentOfficer() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return (Officer) auth.getPrincipal();
    }
}
