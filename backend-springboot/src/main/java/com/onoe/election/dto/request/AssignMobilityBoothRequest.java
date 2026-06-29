package com.onoe.election.dto.request;

import lombok.Data;

@Data
public class AssignMobilityBoothRequest {
    private String voterId;
    private String boothId;
}
