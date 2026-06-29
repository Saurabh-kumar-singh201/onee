package com.onoe.election.controller;

import com.onoe.election.model.Officer;
import com.onoe.election.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @Autowired
    private DashboardService dashboardService;

    @GetMapping("/eci-stats")
    public ResponseEntity<Map<String, Object>> getEciStats() {
        var stats = dashboardService.getEciStats();
        return ResponseEntity.ok(Map.of("success", true, "data", stats));
    }

    @GetMapping("/ceo-stats")
    public ResponseEntity<Map<String, Object>> getCeoStats() {
        Officer officer = getCurrentOfficer();
        String state = officer.getPostingAddress().getState();
        var stats = dashboardService.getCeoStats(state);
        return ResponseEntity.ok(Map.of("success", true, "data", stats));
    }

    @GetMapping("/deo-stats")
    public ResponseEntity<Map<String, Object>> getDeoStats() {
        Officer officer = getCurrentOfficer();
        String district = officer.getPostingAddress().getDistrict();
        String state = officer.getPostingAddress().getState();
        var stats = dashboardService.getDeoStats(district, state);
        return ResponseEntity.ok(Map.of("success", true, "data", stats));
    }

    @GetMapping("/ero-stats")
    public ResponseEntity<Map<String, Object>> getEroStats() {
        Officer officer = getCurrentOfficer();
        String assembly = officer.getPostingAddress().getAssembly();
        String district = officer.getPostingAddress().getDistrict();
        String state = officer.getPostingAddress().getState();
        var stats = dashboardService.getEroStats(assembly, district, state);
        return ResponseEntity.ok(Map.of("success", true, "data", stats));
    }

    @GetMapping("/blo-stats")
    public ResponseEntity<Map<String, Object>> getBloStats() {
        Officer officer = getCurrentOfficer();
        String boothNumber = officer.getPostingAddress().getBoothNumber();
        String assembly = officer.getPostingAddress().getAssembly();
        String district = officer.getPostingAddress().getDistrict();
        String state = officer.getPostingAddress().getState();
        var stats = dashboardService.getBloStats(boothNumber, assembly, district, state);
        return ResponseEntity.ok(Map.of("success", true, "data", stats));
    }

    private Officer getCurrentOfficer() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return (Officer) auth.getPrincipal();
    }
}
