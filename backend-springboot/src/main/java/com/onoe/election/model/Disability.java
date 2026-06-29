package com.onoe.election.model;

import lombok.Data;

@Data
public class Disability {
    private DisabilityType type = DisabilityType.NONE;
    private String certificate = "";
}
