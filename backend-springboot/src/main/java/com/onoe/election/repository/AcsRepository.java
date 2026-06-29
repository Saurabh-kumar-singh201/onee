package com.onoe.election.repository;

import com.onoe.election.model.Acs;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AcsRepository extends MongoRepository<Acs, String> {

    List<Acs> findByPcCode(String pcCode);

    List<Acs> findByStateCode(String stateCode);

    Optional<Acs> findByAssemblyCode(String assemblyCode);
}
