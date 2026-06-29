package com.onoe.election.repository;

import com.onoe.election.model.States;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface StatesRepository extends MongoRepository<States, String> {

    Optional<States> findByStateCode(String stateCode);
}
