package com.devconnect.DevConnect.dto.developer;

import com.devconnect.DevConnect.model.Developer;

public class DeveloperSummaryResponse {
    private Long id;
    private String name;

    public DeveloperSummaryResponse() {}

    public static DeveloperSummaryResponse from(Developer developer) {
        DeveloperSummaryResponse response = new DeveloperSummaryResponse();
        response.id = developer.getDeveloperId();
        response.name = developer.getName();
        return response;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
}
