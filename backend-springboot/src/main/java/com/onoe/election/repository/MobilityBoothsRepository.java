package com.onoe.election.repository;

import com.onoe.election.model.MobilityBooths;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MobilityBoothsRepository extends MongoRepository<MobilityBooths, String>, MobilityBoothsRepositoryCustom {

    Optional<MobilityBooths> findByBoothId(String boothId);
}
