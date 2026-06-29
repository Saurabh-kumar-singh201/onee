package com.onoe.election.controller;

import com.onoe.election.dto.request.VerifyRequest;
import com.onoe.election.model.Officer;
import com.onoe.election.service.OfficerDashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/officer-dashboard")
public class OfficerDashboardController {

    @Autowired
    private OfficerDashboardService officerDashboardService;

    @GetMapping("/pending-users")
    public ResponseEntity<Map<String, Object>> getPendingUsers() {
        Officer officer = getCurrentOfficer();
        var users = officerDashboardService.getPendingUsers(officer);
        return ResponseEntity.ok(Map.of("success", true, "data", users));
    }

    @PostMapping("/verify")
    public ResponseEntity<Map<String, Object>> verify(@RequestBody VerifyRequest request) {
        Officer officer = getCurrentOfficer();
        officerDashboardService.verifyUser(request, officer);
        return ResponseEntity.ok(Map.of("success", true, "message", "User verified successfully"));
    }

    @PostMapping("/reject")
    public ResponseEntity<Map<String, Object>> reject(@RequestBody VerifyRequest request) {
        Officer officer = getCurrentOfficer();
        officerDashboardService.rejectUser(request, officer);
        return ResponseEntity.ok(Map.of("success", true, "message", "User rejected"));
    }

    @PostMapping("/convert-to-voter")
    public ResponseEntity<Map<String, Object>> convertToVoter(@RequestBody Map<String, String> body) {
        Officer officer = getCurrentOfficer();
        String userId = body.get("userId");
        officerDashboardService.convertToVoter(userId, officer);
        return ResponseEntity.ok(Map.of("success", true, "message", "User converted to voter successfully"));
    }

    @PostMapping("/convert-all-to-voters")
    public ResponseEntity<Map<String, Object>> convertAllToVoters() {
        Officer officer = getCurrentOfficer();
        officerDashboardService.convertAllToVoters(officer);
        return ResponseEntity.ok(Map.of("success", true, "message", "All users converted to voters successfully"));
    }

    private Officer getCurrentOfficer() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return (Officer) auth.getPrincipal();
    }
}
