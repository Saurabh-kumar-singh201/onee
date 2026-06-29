package com.onoe.election.service;

import com.onoe.election.exception.ApiRequestException;
import com.onoe.election.model.Pcs;
import com.onoe.election.repository.PcsRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PcsService {

    private final PcsRepository pcsRepository;
    private final MongoTemplate mongoTemplate;

    public PcsService(PcsRepository pcsRepository, MongoTemplate mongoTemplate) {
        this.pcsRepository = pcsRepository;
        this.mongoTemplate = mongoTemplate;
    }

    public List<Pcs> getByStateCode(String stateCode) {
        return pcsRepository.findByStateCode(stateCode);
    }

    public List<Pcs> getAllPcs() {
        return pcsRepository.findAll();
    }

    public List<Pcs> getAllPcsPaged(int page, int limit, String stateCode) {
        Query query = new Query();

        if (stateCode != null && !stateCode.isEmpty()) {
            query.addCriteria(Criteria.where("stateCode").is(stateCode));
        }

        query.with(PageRequest.of(page, limit));
        return mongoTemplate.find(query, Pcs.class);
    }

    public Pcs createPc(Pcs data) {
        if (pcsRepository.findByPcCode(data.getPcCode()).isPresent()) {
            throw new ApiRequestException(HttpStatus.BAD_REQUEST.value(),
                    "PC with code " + data.getPcCode() + " already exists");
        }
        return pcsRepository.save(data);
    }

    public Pcs updatePc(String id, Pcs data) {
        Pcs existing = pcsRepository.findById(id)
                .orElseThrow(() -> new ApiRequestException(HttpStatus.NOT_FOUND.value(), "PC not found"));

        if (data.getPcCode() != null) existing.setPcCode(data.getPcCode());
        if (data.getPcName() != null) existing.setPcName(data.getPcName());
        if (data.getStateCode() != null) existing.setStateCode(data.getStateCode());

        return pcsRepository.save(existing);
    }

    public void deletePc(String id) {
        if (!pcsRepository.existsById(id)) {
            throw new ApiRequestException(HttpStatus.NOT_FOUND.value(), "PC not found");
        }
        pcsRepository.deleteById(id);
    }
}
