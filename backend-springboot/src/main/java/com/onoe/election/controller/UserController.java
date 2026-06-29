package com.onoe.election.controller;

import com.onoe.election.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/create")
    public ResponseEntity<Map<String, Object>> createUser(
            @RequestParam("imageUrl") MultipartFile file,
            @RequestParam Map<String, String> params) {
        var user = userService.createUser(file, params);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("success", true, "data", user));
    }

    @GetMapping("/")
    public ResponseEntity<Map<String, Object>> getAllUsers() {
        var users = userService.getAllUsers();
        return ResponseEntity.ok(Map.of("success", true, "data", users));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getUserById(@PathVariable String id) {
        var user = userService.getUserById(id);
        return ResponseEntity.ok(Map.of("success", true, "data", user));
    }
}
