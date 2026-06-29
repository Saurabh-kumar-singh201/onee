package com.onoe.election.model;

import lombok.Data;

import java.util.Date;

@Data
public class Verification {
    private VerificationLevel level;
    private VerificationStatus status = VerificationStatus.PENDING;
    private String remarks = "";
    private Date verifiedAt;
}
