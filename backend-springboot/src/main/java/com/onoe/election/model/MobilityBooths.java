package com.onoe.election.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import org.springframework.data.mongodb.core.index.GeoSpatialIndexType;
import org.springframework.data.mongodb.core.index.GeoSpatialIndexed;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Document(collection = "mobility_booths")
public class MobilityBooths {

    @Id
    private String id;

    @Indexed(unique = true)
    private String boothId;

    private String boothName;
    private String areaName;
    private String address;
    private String contactPerson;
    private String contactPhone;

    @GeoSpatialIndexed(type = GeoSpatialIndexType.GEO_2DSPHERE)
    private GeoJsonPoint location;

    private int totalCapacity;
    private int currentQueue = 0;

    private boolean isActive = true;
}
