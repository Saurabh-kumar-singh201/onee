package com.onoe.election.dto.request;

import lombok.Data;

@Data
public class CreatePollingBoothOfficerRequest {
    private String email;
    private String password;
    private String name;
    private String phoneNumber;
    private String boothId;
    private String mobilityBoothId;
}
