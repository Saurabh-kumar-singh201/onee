package com.onoe.election.repository;

import com.onoe.election.model.Voter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

@Repository
public class VoterRepositoryCustomImpl implements VoterRepositoryCustom {

    @Autowired
    private MongoTemplate mongoTemplate;

    @Override
    public Page<Voter> searchVoters(String phoneNumber, String aadharNumber, String uniqueVoterId, String name, Pageable pageable) {
        List<Criteria> criteriaList = new ArrayList<>();

        if (phoneNumber != null && !phoneNumber.isEmpty()) {
            criteriaList.add(Criteria.where("phoneNumber").regex(Pattern.quote(phoneNumber), "i"));
        }
        if (aadharNumber != null && !aadharNumber.isEmpty()) {
            criteriaList.add(Criteria.where("aadharNumber").regex(Pattern.quote(aadharNumber), "i"));
        }
        if (uniqueVoterId != null && !uniqueVoterId.isEmpty()) {
            criteriaList.add(Criteria.where("uniqueVoterId").regex(Pattern.quote(uniqueVoterId), "i"));
        }
        if (name != null && !name.isEmpty()) {
            criteriaList.add(new Criteria().orOperator(
                    Criteria.where("firstName").regex(Pattern.quote(name), "i"),
                    Criteria.where("lastName").regex(Pattern.quote(name), "i")
            ));
        }

        if (pageable == null) {
            pageable = Pageable.unpaged();
        }

        Query query = new Query();
        if (!criteriaList.isEmpty()) {
            query.addCriteria(new Criteria().andOperator(criteriaList.toArray(new Criteria[0])));
        }

        long total = mongoTemplate.count(query, Voter.class);
        query.with(pageable);
        List<Voter> voters = mongoTemplate.find(query, Voter.class);

        return new PageImpl<>(voters, pageable, total);
    }
}
