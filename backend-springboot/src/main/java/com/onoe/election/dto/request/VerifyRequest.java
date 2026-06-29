package com.onoe.election.dto.request;

import lombok.Data;

@Data
public class VerifyRequest {

    private String userId;
    private String remarks;
}
