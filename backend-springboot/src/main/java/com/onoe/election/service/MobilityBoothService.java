package com.onoe.election.service;

import com.onoe.election.exception.ApiRequestException;
import com.onoe.election.model.MobilityBooths;
import com.onoe.election.repository.MobilityBoothsRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.regex.Pattern;

@Service
public class MobilityBoothService {

    private final MobilityBoothsRepository mobilityBoothsRepository;
    private final MongoTemplate mongoTemplate;

    public MobilityBoothService(MobilityBoothsRepository mobilityBoothsRepository,
                                MongoTemplate mongoTemplate) {
        this.mobilityBoothsRepository = mobilityBoothsRepository;
        this.mongoTemplate = mongoTemplate;
    }

    public List<MobilityBooths> getNearest(double lat, double lon) {
        return mobilityBoothsRepository.findNearest(lon, lat, 50_000);
    }

    public Page<MobilityBooths> getAllPaged(int page, int limit, String search, Boolean isActive) {
        Pageable pageable = PageRequest.of(page, limit, Sort.by(Sort.Direction.ASC, "boothName"));

        if (search != null && !search.isEmpty()) {
            Query query = new Query(Criteria.where("boothName").regex(Pattern.quote(search), "i"));
            query.with(pageable);
            long total = mongoTemplate.count(query, MobilityBooths.class);
            List<MobilityBooths> booths = mongoTemplate.find(query, MobilityBooths.class);
            return new org.springframework.data.domain.PageImpl<>(booths, pageable, total);
        }

        if (isActive != null) {
            Query query = new Query(Criteria.where("isActive").is(isActive));
            query.with(pageable);
            long total = mongoTemplate.count(query, MobilityBooths.class);
            List<MobilityBooths> booths = mongoTemplate.find(query, MobilityBooths.class);
            return new org.springframework.data.domain.PageImpl<>(booths, pageable, total);
        }

        return mobilityBoothsRepository.findAll(pageable);
    }

    public MobilityBooths create(MobilityBooths data) {
        if (mobilityBoothsRepository.findByBoothId(data.getBoothId()).isPresent()) {
            throw new ApiRequestException(HttpStatus.BAD_REQUEST.value(),
                    "Mobility booth with ID " + data.getBoothId() + " already exists");
        }
        return mobilityBoothsRepository.save(data);
    }

    public MobilityBooths update(String id, MobilityBooths data) {
        MobilityBooths existing = mobilityBoothsRepository.findById(id)
                .orElseThrow(() -> new ApiRequestException(HttpStatus.NOT_FOUND.value(), "Mobility booth not found"));

        if (data.getBoothId() != null) existing.setBoothId(data.getBoothId());
        if (data.getBoothName() != null) existing.setBoothName(data.getBoothName());
        if (data.getAddress() != null) existing.setAddress(data.getAddress());
        if (data.getLocation() != null) existing.setLocation(data.getLocation());
        if (data.getContactPerson() != null) existing.setContactPerson(data.getContactPerson());
        if (data.getContactPhone() != null) existing.setContactPhone(data.getContactPhone());
        if (data.getTotalCapacity() > 0) existing.setTotalCapacity(data.getTotalCapacity());

        return mobilityBoothsRepository.save(existing);
    }

    public void delete(String id) {
        if (!mobilityBoothsRepository.existsById(id)) {
            throw new ApiRequestException(HttpStatus.NOT_FOUND.value(), "Mobility booth not found");
        }
        mobilityBoothsRepository.deleteById(id);
    }
}
