package com.onoe.election.dto.request;

import lombok.Data;

@Data
public class VerifyMobilityBoothRequest {
    private String voterId;
    private Boolean verified;
}
