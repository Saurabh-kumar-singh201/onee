package com.onoe.election.model;

import lombok.Data;

@Data
public class PostingAddress {
    private String state;
    private String district;
    private String assembley;
    private String consituency;
    private String boothNumber;

    public String getAssembly() {
        return assembley;
    }

    public String getBoothNumber() {
        return boothNumber;
    }

    public void setAssembly(String assembly) {
        this.assembley = assembly;
    }

    public void setBoothNumber(String boothNumber) {
        this.boothNumber = boothNumber;
    }
}
