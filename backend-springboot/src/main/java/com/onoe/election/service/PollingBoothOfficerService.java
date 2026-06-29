package com.onoe.election.service;

import com.onoe.election.dto.request.CreatePollingBoothOfficerRequest;
import com.onoe.election.dto.request.LoginRequest;
import com.onoe.election.exception.ApiRequestException;
import com.onoe.election.model.Booths;
import com.onoe.election.model.MobilityBooths;
import com.onoe.election.model.Officer;
import com.onoe.election.model.PollingBoothOfficer;
import com.onoe.election.repository.BoothsRepository;
import com.onoe.election.repository.MobilityBoothsRepository;
import com.onoe.election.repository.PollingBoothOfficerRepository;
import com.onoe.election.security.JwtUtil;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class PollingBoothOfficerService {

    private final PollingBoothOfficerRepository pollingBoothOfficerRepository;
    private final BoothsRepository boothsRepository;
    private final MobilityBoothsRepository mobilityBoothsRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public PollingBoothOfficerService(PollingBoothOfficerRepository pollingBoothOfficerRepository,
                                      BoothsRepository boothsRepository,
                                      MobilityBoothsRepository mobilityBoothsRepository,
                                      PasswordEncoder passwordEncoder,
                                      JwtUtil jwtUtil) {
        this.pollingBoothOfficerRepository = pollingBoothOfficerRepository;
        this.boothsRepository = boothsRepository;
        this.mobilityBoothsRepository = mobilityBoothsRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    public PollingBoothOfficer create(CreatePollingBoothOfficerRequest request, Officer ero) {
        if (!"ERO".equals(ero.getRole())) {
            throw new ApiRequestException(HttpStatus.FORBIDDEN.value(), "Only ERO can create polling booth officers");
        }

        if (pollingBoothOfficerRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new ApiRequestException(HttpStatus.BAD_REQUEST.value(), "Polling booth officer with this email already exists");
        }

        PollingBoothOfficer officer = new PollingBoothOfficer();
        officer.setEmail(request.getEmail());
        officer.setPassword(passwordEncoder.encode(request.getPassword()));
        officer.setName(request.getName());
        officer.setPhoneNumber(request.getPhoneNumber());
        officer.setEro(ero.getId());

        if (request.getBoothId() != null && !request.getBoothId().isEmpty()) {
            officer.setBooth(request.getBoothId());
            officer.setAssignmentType("BOOTH");
        } else if (request.getMobilityBoothId() != null && !request.getMobilityBoothId().isEmpty()) {
            officer.setMobilityBooth(request.getMobilityBoothId());
            officer.setAssignmentType("MOBILITY");
        }

        officer.setAssigned(true);
        return pollingBoothOfficerRepository.save(officer);
    }

    public Map<String, Object> login(LoginRequest request) {
        PollingBoothOfficer officer = pollingBoothOfficerRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ApiRequestException(HttpStatus.UNAUTHORIZED.value(), "Invalid credentials"));

        if (!passwordEncoder.matches(request.getPassword(), officer.getPassword())) {
            throw new ApiRequestException(HttpStatus.UNAUTHORIZED.value(), "Invalid credentials");
        }

        Map<String, Object> claims = new HashMap<>();
        claims.put("role", "POLLING_BOOTH_OFFICER");
        claims.put("name", officer.getName());

        String token = jwtUtil.generateToken(claims, officer.getId());

        Map<String, Object> result = new HashMap<>();
        result.put("officer", officer);
        result.put("token", token);
        return result;
    }

    public List<PollingBoothOfficer> getMyOfficers(Officer ero) {
        return pollingBoothOfficerRepository.findByEro(ero.getId());
    }

    public List<Booths> getBooths(Officer ero) {
        return boothsRepository.findAll();
    }

    public List<MobilityBooths> getMobilityBooths(Officer ero) {
        return mobilityBoothsRepository.findAll();
    }

    public void assignBooth(String officerId, String boothId) {
        PollingBoothOfficer officer = pollingBoothOfficerRepository.findById(officerId)
                .orElseThrow(() -> new ApiRequestException(HttpStatus.NOT_FOUND.value(), "Officer not found"));

        if (!boothsRepository.existsById(boothId)) {
            throw new ApiRequestException(HttpStatus.NOT_FOUND.value(), "Booth not found");
        }

        officer.setBooth(boothId);
        officer.setMobilityBooth(null);
        officer.setAssignmentType("BOOTH");
        officer.setAssigned(true);
        pollingBoothOfficerRepository.save(officer);
    }

    public void assignMobilityBooth(String officerId, String mobilityBoothId) {
        PollingBoothOfficer officer = pollingBoothOfficerRepository.findById(officerId)
                .orElseThrow(() -> new ApiRequestException(HttpStatus.NOT_FOUND.value(), "Officer not found"));

        if (!mobilityBoothsRepository.existsById(mobilityBoothId)) {
            throw new ApiRequestException(HttpStatus.NOT_FOUND.value(), "Mobility booth not found");
        }

        officer.setMobilityBooth(mobilityBoothId);
        officer.setBooth(null);
        officer.setAssignmentType("MOBILITY");
        officer.setAssigned(true);
        pollingBoothOfficerRepository.save(officer);
    }
}
