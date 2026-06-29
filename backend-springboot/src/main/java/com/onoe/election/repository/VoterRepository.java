package com.onoe.election.repository;

import com.onoe.election.model.Voter;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VoterRepository extends MongoRepository<Voter, String>, VoterRepositoryCustom {

    Optional<Voter> findByUniqueVoterId(String uniqueVoterId);

    Optional<Voter> findByAadharNumber(String aadharNumber);

    List<Voter> findByIsDeletedFalse();

    List<Voter> findByMobilityBoothIdAndIsVerifiedMobilityBoothIdFalseAndIsDeletedFalse(String mobilityBoothId);

    List<Voter> findByBoothNumberAndIsDeletedFalse(String boothNumber);

    List<Voter> findByMobilityBoothIdAndIsDeletedFalse(String mobilityBoothId);
}
