package com.onoe.election.dto.request;

import lombok.Data;

@Data
public class CreateOfficerRequest {

    private String role;
    private String name;
    private String email;
    private String password;
    private String phoneNumber;
    private String state;
    private String district;
    private String assembly;
    private String constituency;
}
