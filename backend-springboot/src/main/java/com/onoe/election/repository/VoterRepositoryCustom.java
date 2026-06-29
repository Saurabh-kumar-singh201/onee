package com.onoe.election.repository;

import com.onoe.election.model.Voter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface VoterRepositoryCustom {

    Page<Voter> searchVoters(String phoneNumber, String aadharNumber, String uniqueVoterId, String name, Pageable pageable);
}
