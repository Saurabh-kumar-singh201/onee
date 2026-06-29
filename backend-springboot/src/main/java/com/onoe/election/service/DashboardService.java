package com.onoe.election.service;

import com.onoe.election.model.Acs;
import com.onoe.election.model.Booths;
import com.onoe.election.model.MobilityBooths;
import com.onoe.election.model.Officer;
import com.onoe.election.model.Pcs;
import com.onoe.election.model.States;
import com.onoe.election.model.Voter;
import com.onoe.election.repository.AcsRepository;
import com.onoe.election.repository.BoothsRepository;
import com.onoe.election.repository.MobilityBoothsRepository;
import com.onoe.election.repository.OfficerRepository;
import com.onoe.election.repository.PcsRepository;
import com.onoe.election.repository.StatesRepository;
import com.onoe.election.repository.VoterRepository;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class DashboardService {

    private final VoterRepository voterRepository;
    private final OfficerRepository officerRepository;
    private final AcsRepository acsRepository;
    private final PcsRepository pcsRepository;
    private final StatesRepository statesRepository;
    private final BoothsRepository boothsRepository;
    private final MobilityBoothsRepository mobilityBoothsRepository;
    private final MongoTemplate mongoTemplate;

    public DashboardService(VoterRepository voterRepository,
                            OfficerRepository officerRepository,
                            AcsRepository acsRepository,
                            PcsRepository pcsRepository,
                            StatesRepository statesRepository,
                            BoothsRepository boothsRepository,
                            MobilityBoothsRepository mobilityBoothsRepository,
                            MongoTemplate mongoTemplate) {
        this.voterRepository = voterRepository;
        this.officerRepository = officerRepository;
        this.acsRepository = acsRepository;
        this.pcsRepository = pcsRepository;
        this.statesRepository = statesRepository;
        this.boothsRepository = boothsRepository;
        this.mobilityBoothsRepository = mobilityBoothsRepository;
        this.mongoTemplate = mongoTemplate;
    }

    public Map<String, Object> getEciStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalVoters", voterRepository.count());
        stats.put("totalCEO", countOfficersByRole("CEO"));
        stats.put("totalDEO", countOfficersByRole("DEO"));
        stats.put("totalERO", countOfficersByRole("ERO"));
        stats.put("totalBLO", countOfficersByRole("BLO"));
        stats.put("totalEC", countOfficersByRole("ECI_HQ"));
        stats.put("totalACs", acsRepository.count());
        stats.put("totalPCs", pcsRepository.count());
        stats.put("totalStates", statesRepository.count());
        stats.put("totalBooths", boothsRepository.count());
        stats.put("totalMobilityBooths", mobilityBoothsRepository.count());
        return stats;
    }

    public Map<String, Object> getCeoStats(String state) {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalVoters", countVotersByState(state));
        stats.put("totalDEO", countOfficersByRoleAndField("DEO", "postingAddress.state", state));
        stats.put("totalERO", countOfficersByRoleAndField("ERO", "postingAddress.state", state));
        stats.put("totalBLO", countOfficersByRoleAndField("BLO", "postingAddress.state", state));
        stats.put("totalPCs", countQuery(Pcs.class, "stateCode", state));
        stats.put("totalACs", countQuery(Acs.class, "stateCode", state));
        return stats;
    }

    public Map<String, Object> getDeoStats(String district, String state) {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalERO", countOfficersByRoleAndField("ERO", "postingAddress.district", district));
        stats.put("totalBLO", countOfficersByRoleAndField("BLO", "postingAddress.district", district));
        stats.put("totalBooths", countBoothsByDistrict(district));
        stats.put("totalVoters", countVotersByDistrictAndState(district, state));
        return stats;
    }

    public Map<String, Object> getEroStats(String assembly, String district, String state) {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalBLO", countOfficersByRoleAndFields("BLO",
                Map.of("postingAddress.assembley", assembly, "postingAddress.district", district)));
        stats.put("totalBooths", countBoothsByAssembly(assembly));
        stats.put("totalVoters", countVotersByAssemblyAndDistrictAndState(assembly, district, state));
        return stats;
    }

    public Map<String, Object> getBloStats(String boothNumber, String assembly, String district, String state) {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalVoters", countVotersByFilters(boothNumber, assembly, district, state));
        stats.put("pendingVerifications", countPendingVerificationsByBooth(boothNumber));
        return stats;
    }

    private long countOfficersByRole(String role) {
        return mongoTemplate.count(new Query(Criteria.where("role").is(role)), Officer.class);
    }

    private long countOfficersByRoleAndField(String role, String field, String value) {
        return mongoTemplate.count(
                new Query(Criteria.where("role").is(role).and(field).is(value)),
                Officer.class);
    }

    private long countOfficersByRoleAndFields(String role, Map<String, String> fields) {
        Criteria criteria = Criteria.where("role").is(role);
        for (Map.Entry<String, String> entry : fields.entrySet()) {
            criteria = criteria.and(entry.getKey()).is(entry.getValue());
        }
        return mongoTemplate.count(new Query(criteria), Officer.class);
    }

    private long countVotersByState(String state) {
        return mongoTemplate.count(new Query(Criteria.where("state").is(state).and("isDeleted").is(false)), Voter.class);
    }

    private long countVotersByDistrictAndState(String district, String state) {
        return mongoTemplate.count(
                new Query(Criteria.where("district").is(district).and("state").is(state).and("isDeleted").is(false)),
                Voter.class);
    }

    private long countVotersByAssemblyAndDistrictAndState(String assembly, String district, String state) {
        return mongoTemplate.count(
                new Query(Criteria.where("assembley").is(assembly)
                        .and("district").is(district)
                        .and("state").is(state)
                        .and("isDeleted").is(false)),
                Voter.class);
    }

    private long countVotersByFilters(String boothNumber, String assembly, String district, String state) {
        Criteria criteria = Criteria.where("isDeleted").is(false);
        if (boothNumber != null && !boothNumber.isEmpty()) criteria.and("boothNumber").is(boothNumber);
        if (assembly != null && !assembly.isEmpty()) criteria.and("assembley").is(assembly);
        if (district != null && !district.isEmpty()) criteria.and("district").is(district);
        if (state != null && !state.isEmpty()) criteria.and("state").is(state);
        return mongoTemplate.count(new Query(criteria), Voter.class);
    }

    private long countPendingVerificationsByBooth(String boothNumber) {
        return mongoTemplate.count(
                new Query(Criteria.where("boothNumber").is(boothNumber)
                        .and("isDeleted").is(false)),
                Voter.class);
    }

    private long countQuery(Class<?> entityClass, String field, String value) {
        return mongoTemplate.count(new Query(Criteria.where(field).is(value)), entityClass);
    }

    private long countBoothsByDistrict(String district) {
        return mongoTemplate.count(new Query(Criteria.where("acCode").regex(".*" + district + ".*")), Booths.class);
    }

    private long countBoothsByAssembly(String assembly) {
        return mongoTemplate.count(new Query(Criteria.where("acCode").is(assembly)), Booths.class);
    }
}
