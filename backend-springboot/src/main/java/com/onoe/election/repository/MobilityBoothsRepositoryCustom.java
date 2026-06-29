package com.onoe.election.repository;

import com.onoe.election.model.MobilityBooths;

import java.util.List;

public interface MobilityBoothsRepositoryCustom {

    List<MobilityBooths> findNearest(double longitude, double latitude, double maxDistance);
}
