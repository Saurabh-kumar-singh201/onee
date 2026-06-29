package com.onoe.election.dto.request;

import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class CreateUserRequest {

    private String state;
    private String district;
    private String assembley;
    private String boothNumber;
    private String consituency;
    private String firstName;
    private String lastName;
    private String imageUrl;
    private String password;
    private RelativeRequest relative;
    private String phoneNumber;
    private String email;
    private String aadharNumber;
    private String gender;
    private Date dob;
    private AddressRequest address;
    private DisabilityRequest disability;
    private List<VerificationRequest> verification;
    private String referenceId;

    @Data
    public static class RelativeRequest {
        private String type;
        private String name;
        private String aadharNumber;
    }

    @Data
    public static class AddressRequest {
        private String houseNumber;
        private String village;
        private String tehsil;
        private String postOffice;
        private String policeStation;
        private String district;
        private String state;
        private String pincode;
    }

    @Data
    public static class DisabilityRequest {
        private String type;
        private String certificate;
    }

    @Data
    public static class VerificationRequest {
        private String level;
        private String status;
        private String remarks;
    }
}
