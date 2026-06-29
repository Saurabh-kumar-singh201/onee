package com.onoe.election.service;

import com.onoe.election.exception.ApiRequestException;
import com.onoe.election.model.States;
import com.onoe.election.repository.StatesRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.regex.Pattern;

@Service
public class StateService {

    private final StatesRepository statesRepository;
    private final MongoTemplate mongoTemplate;

    public StateService(StatesRepository statesRepository, MongoTemplate mongoTemplate) {
        this.statesRepository = statesRepository;
        this.mongoTemplate = mongoTemplate;
    }

    public List<States> getAllStates() {
        return statesRepository.findAll();
    }

    public List<States> getAllStatesPaged(int page, int limit, String search) {
        Query query = new Query();

        if (search != null && !search.isEmpty()) {
            String regex = Pattern.quote(search);
            query.addCriteria(new Criteria().orOperator(
                    Criteria.where("stateName").regex(regex, "i"),
                    Criteria.where("stateCode").regex(regex, "i")
            ));
        }

        query.with(PageRequest.of(page, limit));
        return mongoTemplate.find(query, States.class);
    }

    public States createState(States data) {
        if (statesRepository.findByStateCode(data.getStateCode()).isPresent()) {
            throw new ApiRequestException(HttpStatus.BAD_REQUEST.value(),
                    "State with code " + data.getStateCode() + " already exists");
        }
        return statesRepository.save(data);
    }

    public States updateState(String id, States data) {
        States existing = statesRepository.findById(id)
                .orElseThrow(() -> new ApiRequestException(HttpStatus.NOT_FOUND.value(), "State not found"));

        if (data.getStateCode() != null) existing.setStateCode(data.getStateCode());
        if (data.getStateName() != null) existing.setStateName(data.getStateName());

        return statesRepository.save(existing);
    }

    public void deleteState(String id) {
        if (!statesRepository.existsById(id)) {
            throw new ApiRequestException(HttpStatus.NOT_FOUND.value(), "State not found");
        }
        statesRepository.deleteById(id);
    }

    public long getStatesCount() {
        return statesRepository.count();
    }
}
