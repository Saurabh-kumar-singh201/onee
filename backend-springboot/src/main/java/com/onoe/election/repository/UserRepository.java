package com.onoe.election.repository;

import com.onoe.election.model.User;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends MongoRepository<User, String> {

    Optional<User> findByEmail(String email);

    Optional<User> findByAadharNumber(String aadharNumber);

    Optional<User> findByPhoneNumber(String phoneNumber);

    List<User> findByVerification_LevelAndVerification_Status(String level, String status);
}
