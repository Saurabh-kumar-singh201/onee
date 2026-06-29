package com.onoe.election.repository;

import com.onoe.election.model.Booths;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BoothsRepository extends MongoRepository<Booths, String> {

    List<Booths> findByAcCode(String acCode);

    Optional<Booths> findByAcCodeAndBoothNo(String acCode, String boothNo);
}
