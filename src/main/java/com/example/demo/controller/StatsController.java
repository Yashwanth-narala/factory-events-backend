package com.example.demo.controller;

import com.example.demo.dto.StatsResponse;
import com.example.demo.service.EventService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;

@RestController
@RequestMapping("/stats")
@RequiredArgsConstructor
public class StatsController {

    private final EventService eventService;

    @GetMapping
    public StatsResponse getStats(
            @RequestParam String machineId,
            @RequestParam String start,
            @RequestParam String end
    ) {
        return eventService.getStats(
                machineId,
                Instant.parse(start.trim()),
                Instant.parse(end.trim())
        );
    }

}

