package com.onoe.election.repository;

import com.onoe.election.model.Pcs;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PcsRepository extends MongoRepository<Pcs, String> {

    List<Pcs> findByStateCode(String stateCode);

    Optional<Pcs> findByPcCode(String pcCode);
}
