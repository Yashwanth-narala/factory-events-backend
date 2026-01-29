package com.example.demo.dto;

import lombok.*;

import java.time.Instant;

@Getter
@Setter
public class EventRequest {

    private String eventId;
    private Instant eventTime;
    private String machineId;
    private Long durationMs;
    private Integer defectCount;
    private String factoryId;
    private String lineId;
}
