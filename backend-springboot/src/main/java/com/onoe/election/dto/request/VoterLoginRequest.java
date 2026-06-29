package com.onoe.election.dto.request;

import lombok.Data;

@Data
public class VoterLoginRequest {

    private String uniqueVoterId;
    private String password;
}
