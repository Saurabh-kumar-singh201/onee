package com.onoe.election.service;

import com.onoe.election.exception.ApiRequestException;
import com.onoe.election.model.Acs;
import com.onoe.election.model.Booths;
import com.onoe.election.repository.AcsRepository;
import com.onoe.election.repository.BoothsRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BoothService {

    private final BoothsRepository boothsRepository;
    private final AcsRepository acsRepository;
    private final MongoTemplate mongoTemplate;

    public BoothService(BoothsRepository boothsRepository,
                        AcsRepository acsRepository,
                        MongoTemplate mongoTemplate) {
        this.boothsRepository = boothsRepository;
        this.acsRepository = acsRepository;
        this.mongoTemplate = mongoTemplate;
    }

    public List<Booths> getByAcsCode(String acsCode) {
        return boothsRepository.findByAcCode(acsCode);
    }

    public Page<Booths> getAllBooths(int page, int limit, String stateCode, String pcCode, String acCode) {
        PageRequest pageRequest = PageRequest.of(page, limit);

        if (acCode != null && !acCode.isEmpty()) {
            Query query = new Query(Criteria.where("acCode").is(acCode));
            query.with(pageRequest);
            long total = mongoTemplate.count(query, Booths.class);
            List<Booths> booths = mongoTemplate.find(query, Booths.class);
            return new PageImpl<>(booths, pageRequest, total);
        }

        if ((pcCode != null && !pcCode.isEmpty()) || (stateCode != null && !stateCode.isEmpty())) {
            List<Acs> acList;
            if (pcCode != null && !pcCode.isEmpty()) {
                acList = acsRepository.findByPcCode(pcCode);
            } else {
                acList = acsRepository.findByStateCode(stateCode);
            }

            List<String> acCodes = acList.stream().map(Acs::getAssemblyCode).toList();
            if (acCodes.isEmpty()) {
                return Page.empty();
            }

            Query countQuery = new Query(Criteria.where("acCode").in(acCodes));
            long total = mongoTemplate.count(countQuery, Booths.class);
            Query pageQuery = new Query(Criteria.where("acCode").in(acCodes));
            pageQuery.with(pageRequest);
            List<Booths> booths = mongoTemplate.find(pageQuery, Booths.class);
            return new PageImpl<>(booths, pageRequest, total);
        }

        return boothsRepository.findAll(pageRequest);
    }

    public Booths createBooth(Booths data) {
        if (data.getAcCode() == null || data.getBoothNo() == null) {
            throw new ApiRequestException(HttpStatus.BAD_REQUEST.value(), "AC code and booth number are required");
        }

        if (boothsRepository.findByAcCodeAndBoothNo(data.getAcCode(), data.getBoothNo()).isPresent()) {
            throw new ApiRequestException(HttpStatus.BAD_REQUEST.value(),
                    "Booth " + data.getBoothNo() + " already exists in AC " + data.getAcCode());
        }

        return boothsRepository.save(data);
    }

    public Booths updateBooth(String id, Booths data) {
        Booths existing = boothsRepository.findById(id)
                .orElseThrow(() -> new ApiRequestException(HttpStatus.NOT_FOUND.value(), "Booth not found"));

        if (data.getAcCode() != null) existing.setAcCode(data.getAcCode());
        if (data.getBoothNo() != null) existing.setBoothNo(data.getBoothNo());
        if (data.getBoothName() != null) existing.setBoothName(data.getBoothName());

        return boothsRepository.save(existing);
    }

    public void deleteBooth(String id) {
        if (!boothsRepository.existsById(id)) {
            throw new ApiRequestException(HttpStatus.NOT_FOUND.value(), "Booth not found");
        }
        boothsRepository.deleteById(id);
    }
}
