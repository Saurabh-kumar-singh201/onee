package com.onoe.election.repository;

import com.onoe.election.model.PollingBoothOfficer;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PollingBoothOfficerRepository extends MongoRepository<PollingBoothOfficer, String> {

    Optional<PollingBoothOfficer> findByEmail(String email);

    List<PollingBoothOfficer> findByEro(String eroId);
}
