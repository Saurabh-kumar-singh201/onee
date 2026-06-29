package com.onoe.election.service;

import com.onoe.election.dto.request.AadharCheckRequest;
import com.onoe.election.dto.request.AssignMobilityBoothRequest;
import com.onoe.election.dto.request.MarkDeletedRequest;
import com.onoe.election.dto.request.VerifyMobilityBoothRequest;
import com.onoe.election.dto.request.VoterLoginRequest;
import com.onoe.election.exception.ApiRequestException;
import com.onoe.election.model.Officer;
import com.onoe.election.model.User;
import com.onoe.election.model.Voter;
import com.onoe.election.repository.UserRepository;
import com.onoe.election.repository.VoterRepository;
import com.onoe.election.security.JwtUtil;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class VoterService {

    private final VoterRepository voterRepository;
    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;
    private final MongoTemplate mongoTemplate;

    public VoterService(VoterRepository voterRepository,
                        UserRepository userRepository,
                        JwtUtil jwtUtil,
                        MongoTemplate mongoTemplate) {
        this.voterRepository = voterRepository;
        this.userRepository = userRepository;
        this.jwtUtil = jwtUtil;
        this.mongoTemplate = mongoTemplate;
    }

    public Voter createVoter(User user) {
        Voter voter = new Voter();
        voter.setFirstName(user.getFirstName());
        voter.setLastName(user.getLastName());
        voter.setAadharNumber(user.getAadharNumber());
        voter.setPhoneNumber(user.getPhoneNumber());
        voter.setEmail(user.getEmail());
        voter.setDob(user.getDob());
        voter.setAddress(user.getAddress());
        voter.setState(user.getState());
        voter.setDistrict(user.getDistrict());
        voter.setAssembley(user.getAssembley());
        voter.setBoothNumber(user.getBoothNumber());
        voter.setImageUrl(user.getImageUrl());
        voter.setGender(user.getGender());
        voter.setUniqueVoterId(generateUniqueVoterId());
        voter.setPassword(user.getAadharNumber());
        voter.setIsDeleted(false);

        return voterRepository.save(voter);
    }

    public Map<String, Object> login(VoterLoginRequest request) {
        Voter voter = voterRepository.findByUniqueVoterId(request.getUniqueVoterId())
                .orElseThrow(() -> new ApiRequestException(HttpStatus.UNAUTHORIZED.value(), "Invalid voter ID"));

        if (!request.getPassword().equals(voter.getPassword())) {
            throw new ApiRequestException(HttpStatus.UNAUTHORIZED.value(), "Invalid password");
        }

        Map<String, Object> claims = new HashMap<>();
        claims.put("voterId", voter.getUniqueVoterId());
        claims.put("role", "VOTER");
        String token = jwtUtil.generateToken(claims, voter.getId());

        Map<String, Object> result = new HashMap<>();
        result.put("voter", voter);
        result.put("token", token);
        return result;
    }

    public Map<String, Object> getAllVoters(Map<String, Object> params) {
        int page = Integer.parseInt(params.getOrDefault("page", "1").toString());
        int limit = Integer.parseInt(params.getOrDefault("limit", "10").toString());
        String state = params.getOrDefault("state", "").toString();
        String district = params.getOrDefault("district", "").toString();
        String assembly = params.getOrDefault("assembly", "").toString();
        String gender = params.getOrDefault("gender", "").toString();

        PageRequest pageRequest = PageRequest.of(page, limit, Sort.by(Sort.Direction.DESC, "id"));

        Query query = new Query();
        query.addCriteria(Criteria.where("isDeleted").is(false));

        if (!state.isEmpty()) query.addCriteria(Criteria.where("state").is(state));
        if (!district.isEmpty()) query.addCriteria(Criteria.where("district").is(district));
        if (!assembly.isEmpty()) query.addCriteria(Criteria.where("assembley").is(assembly));
        if (!gender.isEmpty()) query.addCriteria(Criteria.where("gender").is(gender));

        long total = mongoTemplate.count(query, Voter.class);
        query.with(pageRequest);
        List<Voter> voters = mongoTemplate.find(query, Voter.class);

        Map<String, Object> result = new HashMap<>();
        result.put("voters", voters);
        result.put("total", total);
        result.put("page", page);
        result.put("limit", limit);
        return result;
    }

    public List<Voter> getByState(String state, int page, int limit) {
        PageRequest pageRequest = PageRequest.of(page, limit);
        Query query = new Query(Criteria.where("state").is(state).and("isDeleted").is(false));
        query.with(pageRequest);
        return mongoTemplate.find(query, Voter.class);
    }

    public Map<String, Object> checkAadhar(AadharCheckRequest request) {
        String aadhar = request.getAadharNumber();
        boolean existsInUser = userRepository.findByAadharNumber(aadhar).isPresent();
        boolean existsInVoter = voterRepository.findByAadharNumber(aadhar).isPresent();

        Map<String, Object> result = new HashMap<>();
        result.put("exists", existsInUser || existsInVoter);
        result.put("inUser", existsInUser);
        result.put("inVoter", existsInVoter);
        return result;
    }

    public List<Voter> getByBooth(String boothId) {
        List<Voter> byMobility = mongoTemplate.find(
                new Query(Criteria.where("mobilityBoothId").is(boothId).and("isDeleted").is(false)),
                Voter.class);
        if (!byMobility.isEmpty()) {
            return byMobility;
        }
        return mongoTemplate.find(
                new Query(Criteria.where("boothNumber").is(boothId).and("isDeleted").is(false)),
                Voter.class);
    }

    public List<Voter> search(Map<String, Object> params) {
        String phoneNumber = params.getOrDefault("phoneNumber", "").toString();
        String aadharNumber = params.getOrDefault("aadharNumber", "").toString();
        String uniqueVoterId = params.getOrDefault("uniqueVoterId", "").toString();
        String name = params.getOrDefault("name", "").toString();

        return voterRepository.searchVoters(
                phoneNumber.isEmpty() ? null : phoneNumber,
                aadharNumber.isEmpty() ? null : aadharNumber,
                uniqueVoterId.isEmpty() ? null : uniqueVoterId,
                name.isEmpty() ? null : name,
                PageRequest.of(0, 20)
        ).getContent();
    }

    public Voter assignMobilityBooth(AssignMobilityBoothRequest request) {
        Voter voter = voterRepository.findById(request.getVoterId())
                .orElseThrow(() -> new ApiRequestException(HttpStatus.NOT_FOUND.value(), "Voter not found"));

        voter.setMobilityBoothId(request.getBoothId());
        voter.setIsVerifiedMobilityBoothId(false);
        return voterRepository.save(voter);
    }

    public Voter verifyMobilityBooth(VerifyMobilityBoothRequest request) {
        Voter voter = voterRepository.findById(request.getVoterId())
                .orElseThrow(() -> new ApiRequestException(HttpStatus.NOT_FOUND.value(), "Voter not found"));

        voter.setIsVerifiedMobilityBoothId(request.getVerified());
        return voterRepository.save(voter);
    }

    public List<Voter> getMobilityRequests() {
        Query query = new Query(Criteria.where("mobilityBoothId").ne(null)
                .and("isVerifiedMobilityBoothId").is(false)
                .and("isDeleted").is(false));
        return mongoTemplate.find(query, Voter.class);
    }

    public void markDeleted(MarkDeletedRequest request, Officer officer) {
        Voter voter = voterRepository.findById(request.getVoterId())
                .orElseThrow(() -> new ApiRequestException(HttpStatus.NOT_FOUND.value(), "Voter not found"));

        voter.setIsDeleted(true);
        voter.setDeletionReason(request.getReason());
        voter.setDeletedBy(officer.getName());
        voter.setDeletedAt(new Date());
        voterRepository.save(voter);
    }

    public Page<Voter> getDeletedVoters(int page, int limit) {
        PageRequest pageRequest = PageRequest.of(page, limit, Sort.by(Sort.Direction.DESC, "deletedAt"));
        Query query = new Query(Criteria.where("isDeleted").is(true));
        long total = mongoTemplate.count(query, Voter.class);
        query.with(pageRequest);
        List<Voter> voters = mongoTemplate.find(query, Voter.class);
        return new PageImpl<>(voters, pageRequest, total);
    }

    private String generateUniqueVoterId() {
        return "VOTER-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase();
    }
}
