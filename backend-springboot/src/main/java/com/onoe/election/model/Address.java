package com.onoe.election.model;

import lombok.Data;

@Data
public class Address {
    private String houseNumber;
    private String village;
    private String tehsil;
    private String postOffice;
    private String policeStation;
    private String district;
    private String state;
    private String pincode;
}
