package com.onoe.election.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class PagedResponse<T> {

    private List<T> content;
    private int page;
    private int limit;
    private long total;
    private int totalPages;
}
