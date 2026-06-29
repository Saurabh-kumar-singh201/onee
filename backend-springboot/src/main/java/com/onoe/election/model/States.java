package com.onoe.election.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Document(collection = "states")
public class States {

    @Id
    private String id;

    private String stateCode;
    private String stateName;
    private String stateType;
}
