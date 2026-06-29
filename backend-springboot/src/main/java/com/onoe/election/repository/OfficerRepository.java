package com.onoe.election.repository;

import com.onoe.election.model.Officer;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OfficerRepository extends MongoRepository<Officer, String> {

    Optional<Officer> findByEmailAndRole(String email, String role);

    List<Officer> findByRole(String role);
}
