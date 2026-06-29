package com.onoe.election.model;

import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;

@Data
@Document(collection = "polling_booth_officers")
public class PollingBoothOfficer {

    @Id
    private String id;

    private String name;

    @Indexed(unique = true)
    private String email;

    private String password;
    private String phoneNumber;
    private String assignmentType;
    private String booth;
    private String mobilityBooth;
    private String state;
    private String district;
    private String assembly;
    private String constituency;

    private boolean isAssigned = false;

    private String ero;

    @CreatedDate
    private Date createdAt;

    @LastModifiedDate
    private Date updatedAt;

    public String generateAuthToken() {
        return null;
    }

    public boolean comparePassword(String rawPassword) {
        return false;
    }
}
