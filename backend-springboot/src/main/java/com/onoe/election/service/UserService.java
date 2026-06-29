package com.onoe.election.service;

import com.onoe.election.exception.ApiRequestException;
import com.onoe.election.model.Address;
import com.onoe.election.model.Relative;
import com.onoe.election.model.RelativeType;
import com.onoe.election.model.User;
import com.onoe.election.model.Verification;
import com.onoe.election.model.VerificationLevel;
import com.onoe.election.model.VerificationStatus;
import com.onoe.election.repository.UserRepository;
import com.onoe.election.repository.VoterRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final VoterRepository voterRepository;
    private final CloudinaryService cloudinaryService;

    public UserService(UserRepository userRepository,
                       VoterRepository voterRepository,
                       CloudinaryService cloudinaryService) {
        this.userRepository = userRepository;
        this.voterRepository = voterRepository;
        this.cloudinaryService = cloudinaryService;
    }

    public User createUser(MultipartFile file, Map<String, String> params) {
        String imageUrl = null;
        if (file != null && !file.isEmpty()) {
            imageUrl = cloudinaryService.uploadFile(file);
        }

        String aadhar = params.get("aadharNumber");

        if (userRepository.findByAadharNumber(aadhar).isPresent()) {
            throw new ApiRequestException(HttpStatus.BAD_REQUEST.value(), "User with this Aadhar already exists");
        }

        String phone = params.get("phoneNumber");
        if (userRepository.findByPhoneNumber(phone).isPresent()) {
            throw new ApiRequestException(HttpStatus.BAD_REQUEST.value(), "User with this phone already exists");
        }

        String email = params.get("email");
        if (userRepository.findByEmail(email).isPresent()) {
            throw new ApiRequestException(HttpStatus.BAD_REQUEST.value(), "User with this email already exists");
        }

        User user = new User();
        user.setFirstName(params.get("firstName"));
        user.setLastName(params.get("lastName"));
        user.setAadharNumber(aadhar);
        user.setPhoneNumber(phone);
        user.setEmail(email);
        user.setGender(params.get("gender"));
        user.setState(params.get("state"));
        user.setDistrict(params.get("district"));
        user.setAssembley(params.get("assembley"));
        user.setBoothNumber(params.get("boothNumber"));
        user.setConsituency(params.get("consituency"));
        user.setImageUrl(imageUrl);
        user.setPassword(params.get("password"));
        user.setReferenceId(generateReferenceId());

        if (params.containsKey("relativeType") || params.containsKey("relativeName") || params.containsKey("relativeAadhar")) {
            Relative relative = new Relative();
            if (params.containsKey("relativeType")) {
                relative.setType(RelativeType.valueOf(params.get("relativeType")));
            }
            if (params.containsKey("relativeName")) {
                relative.setName(params.get("relativeName"));
            }
            if (params.containsKey("relativeAadhar")) {
                relative.setAadharNumber(params.get("relativeAadhar"));
            }
            user.setRelative(relative);
        }

        List<Verification> verificationList = new ArrayList<>();
        for (VerificationLevel level : new VerificationLevel[]{VerificationLevel.BLO, VerificationLevel.ERO, VerificationLevel.DEO, VerificationLevel.AI}) {
            Verification v = new Verification();
            v.setLevel(level);
            v.setStatus(VerificationStatus.PENDING);
            v.setRemarks("");
            verificationList.add(v);
        }
        user.setVerification(verificationList);

        return userRepository.save(user);
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User getUserById(String id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ApiRequestException(HttpStatus.NOT_FOUND.value(), "User not found"));
    }

    private String generateReferenceId() {
        return "ONOE-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 8);
    }
}
