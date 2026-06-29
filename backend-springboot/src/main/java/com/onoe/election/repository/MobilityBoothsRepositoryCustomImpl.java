package com.onoe.election.repository;

import com.onoe.election.model.MobilityBooths;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import org.springframework.data.mongodb.core.query.NearQuery;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class MobilityBoothsRepositoryCustomImpl implements MobilityBoothsRepositoryCustom {

    @Autowired
    private MongoTemplate mongoTemplate;

    @Override
    public List<MobilityBooths> findNearest(double longitude, double latitude, double maxDistance) {
        GeoJsonPoint point = new GeoJsonPoint(longitude, latitude);
        NearQuery nearQuery = NearQuery.near(point)
                .maxDistance(maxDistance)
                .spherical(true);
        return mongoTemplate.geoNear(nearQuery, MobilityBooths.class)
                .getContent()
                .stream()
                .map(geoResult -> geoResult.getContent())
                .toList();
    }
}
