package com.onoe.election.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;
import java.util.List;

@Data
@Document(collection = "voters")
public class Voter {

    @Id
    private String id;

    private String state;
    private String district;
    private String assembley;
    private String boothNumber;
    private String consituency;

    private String firstName;
    private String lastName;

    private String imageUrl = "";

    private String password;

    private Relative relative;

    private String phoneNumber;

    @Indexed(unique = true)
    private String email;

    @Indexed(unique = true)
    private String aadharNumber;

    private String gender;

    private Date dob;

    private Address address;

    private Disability disability;

    private List<Verification> verification;

    @Indexed(unique = true)
    private String referenceId;

    @Indexed(unique = true)
    private String uniqueVoterId;

    private String mobilityBoothId;

    private Boolean isVerifiedMobilityBoothId = false;

    private Boolean isDeleted = false;

    private Date deletedAt;

    private String deletionReason;

    private String deletedBy;

    public String generateAuthToken() {
        return null;
    }
}
