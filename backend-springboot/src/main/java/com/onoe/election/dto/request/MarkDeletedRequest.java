package com.onoe.election.dto.request;

import lombok.Data;

@Data
public class MarkDeletedRequest {
    private String voterId;
    private String reason;
}
