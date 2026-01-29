package com.example.demo.controller;

import com.example.demo.dto.BatchResponse;
import com.example.demo.dto.EventRequest;
import com.example.demo.service.EventService;
import lombok.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;


@RestController
@RequestMapping("/events")
@RequiredArgsConstructor
public class EventController {

    private final EventService service;

    @PostMapping("/batch")
    public BatchResponse ingestBatch(
            @RequestBody List<EventRequest> requests) {
        return service.ingestBatch(requests);
    }
}
