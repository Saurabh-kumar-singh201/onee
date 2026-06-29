package com.onoe.election.service;

import com.onoe.election.dto.request.CreateOfficerRequest;
import com.onoe.election.dto.request.LoginRequest;
import com.onoe.election.exception.ApiRequestException;
import com.onoe.election.model.Officer;
import com.onoe.election.model.PostingAddress;
import com.onoe.election.repository.OfficerRepository;
import com.onoe.election.security.JwtUtil;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class OfficerService {

    private final OfficerRepository officerRepository;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;
    private final MongoTemplate mongoTemplate;

    public OfficerService(OfficerRepository officerRepository,
                          JwtUtil jwtUtil,
                          PasswordEncoder passwordEncoder,
                          MongoTemplate mongoTemplate) {
        this.officerRepository = officerRepository;
        this.jwtUtil = jwtUtil;
        this.passwordEncoder = passwordEncoder;
        this.mongoTemplate = mongoTemplate;
    }

    public Officer createOfficer(CreateOfficerRequest request) {
        Officer current = getCurrentOfficer();
        validateHierarchy(current, request.getRole());

        if (officerRepository.findByEmailAndRole(request.getEmail(), request.getRole()).isPresent()) {
            throw new ApiRequestException(HttpStatus.BAD_REQUEST.value(), "Officer with this email already exists");
        }

        Officer officer = new Officer();
        officer.setRole(request.getRole());
        officer.setName(request.getName());
        officer.setEmail(request.getEmail());
        officer.setPassword(passwordEncoder.encode(request.getPassword()));
        officer.setPhoneNumber(request.getPhoneNumber());

        PostingAddress postingAddress = new PostingAddress();
        postingAddress.setState(request.getState());
        postingAddress.setDistrict(request.getDistrict());
        postingAddress.setAssembley(request.getAssembly());
        postingAddress.setConsituency(request.getConstituency());
        officer.setPostingAddress(postingAddress);

        Officer saved = officerRepository.save(officer);
        saved.setPassword(null);
        return saved;
    }

    public Map<String, Object> loginOfficer(LoginRequest request) {
        Officer officer = officerRepository.findByEmailAndRole(request.getEmail(), request.getRole())
                .orElseThrow(() -> new ApiRequestException(HttpStatus.UNAUTHORIZED.value(), "Invalid credentials"));

        if (!passwordEncoder.matches(request.getPassword(), officer.getPassword())) {
            throw new ApiRequestException(HttpStatus.UNAUTHORIZED.value(), "Invalid credentials");
        }

        Map<String, Object> claims = new HashMap<>();
        claims.put("role", officer.getRole());
        claims.put("name", officer.getName());

        String token = jwtUtil.generateToken(claims, officer.getId());

        officer.setPassword(null);

        Map<String, Object> result = new HashMap<>();
        result.put("officer", officer);
        result.put("token", token);
        return result;
    }

    public List<Officer> getOfficersByRole(String role) {
        List<Officer> officers = officerRepository.findByRole(role);
        officers.forEach(o -> o.setPassword(null));
        return officers;
    }

    public List<Officer> getMyOfficers(Officer current) {
        String role = current.getRole();
        PostingAddress pa = current.getPostingAddress();
        List<Officer> officers;

        switch (role) {
            case "ECI_HQ" -> officers = officerRepository.findByRole("CEO");
            case "CEO" -> {
                Query query = new Query(Criteria.where("role").is("DEO")
                        .and("postingAddress.state").is(pa.getState()));
                officers = mongoTemplate.find(query, Officer.class);
            }
            case "DEO" -> {
                Query query = new Query(Criteria.where("role").is("ERO")
                        .and("postingAddress.district").is(pa.getDistrict()));
                officers = mongoTemplate.find(query, Officer.class);
            }
            case "ERO" -> {
                Query query = new Query(Criteria.where("role").is("BLO")
                        .and("postingAddress.assembley").is(pa.getAssembley())
                        .and("postingAddress.district").is(pa.getDistrict()));
                officers = mongoTemplate.find(query, Officer.class);
            }
            default -> throw new ApiRequestException(HttpStatus.FORBIDDEN.value(), "Invalid role for this operation");
        }

        officers.forEach(o -> o.setPassword(null));
        return officers;
    }

    private void validateHierarchy(Officer current, String targetRole) {
        String currentRole = current.getRole();
        boolean valid = switch (currentRole) {
            case "ECI_HQ" -> "CEO".equals(targetRole);
            case "CEO" -> "DEO".equals(targetRole);
            case "DEO" -> "ERO".equals(targetRole);
            case "ERO" -> "BLO".equals(targetRole);
            default -> false;
        };

        if (!valid) {
            throw new ApiRequestException(HttpStatus.FORBIDDEN.value(),
                    currentRole + " cannot create " + targetRole + " officers");
        }
    }

    private Officer getCurrentOfficer() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof Officer officer) {
            return officer;
        }
        throw new ApiRequestException(HttpStatus.UNAUTHORIZED.value(), "No authenticated officer");
    }
}
