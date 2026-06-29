package com.onoe.election.controller;

import com.onoe.election.dto.request.CreateOfficerRequest;
import com.onoe.election.dto.request.LoginRequest;
import com.onoe.election.model.Officer;
import com.onoe.election.service.OfficerService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/officers")
public class OfficerController {

    @Autowired
    private OfficerService officerService;

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody @Valid LoginRequest request,
                                                      HttpServletResponse response) {
        Map<String, Object> result = officerService.loginOfficer(request);
        String token = (String) result.get("token");

        Cookie cookie = new Cookie("token", token);
        cookie.setHttpOnly(true);
        cookie.setSecure(false);
        cookie.setPath("/");
        cookie.setMaxAge(24 * 60 * 60);
        cookie.setAttribute("SameSite", "Lax");
        response.addCookie(cookie);

        result.remove("token");
        return ResponseEntity.ok(Map.of("success", true, "data", result));
    }

    @PostMapping("/create")
    public ResponseEntity<Map<String, Object>> create(@RequestBody @Valid CreateOfficerRequest request) {
        Officer officer = officerService.createOfficer(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("success", true, "data", officer));
    }

    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> me() {
        Officer officer = getCurrentOfficer();
        return ResponseEntity.ok(Map.of("success", true, "data", officer));
    }

    @GetMapping("/my-officers")
    public ResponseEntity<Map<String, Object>> myOfficers() {
        Officer current = getCurrentOfficer();
        var officers = officerService.getMyOfficers(current);
        return ResponseEntity.ok(Map.of("success", true, "data", officers));
    }

    @GetMapping("/role/{role}")
    public ResponseEntity<Map<String, Object>> getByRole(@PathVariable String role) {
        var officers = officerService.getOfficersByRole(role);
        return ResponseEntity.ok(Map.of("success", true, "data", officers));
    }

    private Officer getCurrentOfficer() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return (Officer) auth.getPrincipal();
    }
}
