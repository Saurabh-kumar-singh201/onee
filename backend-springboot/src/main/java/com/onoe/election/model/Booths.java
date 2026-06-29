package com.onoe.election.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Document(collection = "booths")
public class Booths {

    @Id
    private String id;

    private String acCode;
    private String boothNo;
    private String boothName;
}
