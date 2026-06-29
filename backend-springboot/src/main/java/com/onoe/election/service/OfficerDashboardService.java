package com.onoe.election.service;

import com.onoe.election.dto.request.VerifyRequest;
import com.onoe.election.exception.ApiRequestException;
import com.onoe.election.model.Officer;
import com.onoe.election.model.User;
import com.onoe.election.model.Verification;
import com.onoe.election.model.VerificationLevel;
import com.onoe.election.model.VerificationStatus;
import com.onoe.election.repository.UserRepository;
import com.onoe.election.repository.VoterRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class OfficerDashboardService {

    private final UserRepository userRepository;
    private final VoterRepository voterRepository;
    private final VoterService voterService;

    public OfficerDashboardService(UserRepository userRepository,
                                   VoterRepository voterRepository,
                                   VoterService voterService) {
        this.userRepository = userRepository;
        this.voterRepository = voterRepository;
        this.voterService = voterService;
    }

    public List<User> getPendingUsers(Officer officer) {
        String role = officer.getRole();
        return switch (role) {
            case "BLO" -> userRepository.findByVerification_LevelAndVerification_Status(
                    VerificationLevel.BLO.name(), VerificationStatus.PENDING.name());
            case "ERO" -> userRepository.findByVerification_LevelAndVerification_Status(
                    VerificationLevel.ERO.name(), VerificationStatus.PENDING.name());
            case "DEO" -> userRepository.findByVerification_LevelAndVerification_Status(
                    VerificationLevel.DEO.name(), VerificationStatus.PENDING.name());
            default -> throw new ApiRequestException(HttpStatus.FORBIDDEN.value(), "Invalid role for viewing pending users");
        };
    }

    public void verifyUser(VerifyRequest request, Officer officer) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ApiRequestException(HttpStatus.NOT_FOUND.value(), "User not found"));

        String role = officer.getRole();
        updateVerification(user, VerificationLevel.valueOf(role), VerificationStatus.VERIFIED, request.getRemarks());
        userRepository.save(user);

        if ("DEO".equals(role)) {
            voterService.createVoter(user);
        }
    }

    public void rejectUser(VerifyRequest request, Officer officer) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ApiRequestException(HttpStatus.NOT_FOUND.value(), "User not found"));

        String role = officer.getRole();
        updateVerification(user, VerificationLevel.valueOf(role), VerificationStatus.REJECTED, request.getRemarks());
        userRepository.save(user);
    }

    public void convertToVoter(String userId, Officer officer) {
        if (!"DEO".equals(officer.getRole())) {
            throw new ApiRequestException(HttpStatus.FORBIDDEN.value(), "Only DEO can convert users to voters");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiRequestException(HttpStatus.NOT_FOUND.value(), "User not found"));

        boolean allVerified = user.getVerification().stream()
                .filter(v -> v.getLevel() != VerificationLevel.AI)
                .allMatch(v -> v.getStatus() == VerificationStatus.VERIFIED);

        if (!allVerified) {
            throw new ApiRequestException(HttpStatus.BAD_REQUEST.value(),
                    "All verifications (BLO, ERO, DEO) must be completed before converting to voter");
        }

        voterService.createVoter(user);
    }

    public void convertAllToVoters(Officer officer) {
        if (!"DEO".equals(officer.getRole())) {
            throw new ApiRequestException(HttpStatus.FORBIDDEN.value(), "Only DEO can convert users to voters");
        }

        List<User> users = userRepository.findAll();
        for (User user : users) {
            boolean allVerified = user.getVerification().stream()
                    .filter(v -> v.getLevel() != VerificationLevel.AI)
                    .allMatch(v -> v.getStatus() == VerificationStatus.VERIFIED);

            if (allVerified) {
                try {
                    voterService.createVoter(user);
                } catch (Exception e) {
                    // Skip and continue
                }
            }
        }
    }

    private void updateVerification(User user, VerificationLevel level, VerificationStatus status, String remarks) {
        user.getVerification().stream()
                .filter(v -> v.getLevel() == level)
                .findFirst()
                .ifPresent(v -> {
                    v.setStatus(status);
                    v.setRemarks(remarks != null ? remarks : "");
                    v.setVerifiedAt(new Date());
                });
    }
}
