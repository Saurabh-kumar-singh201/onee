package com.onoe.election.service;

import com.onoe.election.exception.ApiRequestException;
import com.onoe.election.model.Acs;
import com.onoe.election.repository.AcsRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AcsService {

    private final AcsRepository acsRepository;
    private final MongoTemplate mongoTemplate;

    public AcsService(AcsRepository acsRepository, MongoTemplate mongoTemplate) {
        this.acsRepository = acsRepository;
        this.mongoTemplate = mongoTemplate;
    }

    public List<Acs> getByPcCode(String pcCode) {
        return acsRepository.findByPcCode(pcCode);
    }

    public List<Acs> getAllAcs() {
        return acsRepository.findAll();
    }

    public List<Acs> getAllAcsPaged(int page, int limit, String stateCode, String pcCode) {
        Query query = new Query();

        if (pcCode != null && !pcCode.isEmpty()) {
            query.addCriteria(Criteria.where("pcCode").is(pcCode));
        } else if (stateCode != null && !stateCode.isEmpty()) {
            query.addCriteria(Criteria.where("stateCode").is(stateCode));
        }

        query.with(PageRequest.of(page, limit));
        return mongoTemplate.find(query, Acs.class);
    }

    public Acs createAc(Acs data) {
        if (acsRepository.findByAssemblyCode(data.getAssemblyCode()).isPresent()) {
            throw new ApiRequestException(HttpStatus.BAD_REQUEST.value(),
                    "AC with code " + data.getAssemblyCode() + " already exists");
        }
        return acsRepository.save(data);
    }

    public Acs updateAc(String id, Acs data) {
        Acs existing = acsRepository.findById(id)
                .orElseThrow(() -> new ApiRequestException(HttpStatus.NOT_FOUND.value(), "AC not found"));

        if (data.getAssemblyCode() != null) existing.setAssemblyCode(data.getAssemblyCode());
        if (data.getAssemblyName() != null) existing.setAssemblyName(data.getAssemblyName());
        if (data.getPcCode() != null) existing.setPcCode(data.getPcCode());
        if (data.getStateCode() != null) existing.setStateCode(data.getStateCode());

        return acsRepository.save(existing);
    }

    public void deleteAc(String id) {
        if (!acsRepository.existsById(id)) {
            throw new ApiRequestException(HttpStatus.NOT_FOUND.value(), "AC not found");
        }
        acsRepository.deleteById(id);
    }
}
