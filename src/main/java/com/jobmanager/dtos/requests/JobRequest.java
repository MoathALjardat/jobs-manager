package com.jobmanager.dtos.requests;

import lombok.Data;

@Data
public class JobRequest {
    private String title;
    private String payload;
}