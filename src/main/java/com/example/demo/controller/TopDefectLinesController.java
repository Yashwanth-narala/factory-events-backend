package com.example.demo.controller;

import com.example.demo.dto.TopDefectLineResponse;
import com.example.demo.service.EventService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/stats")
@RequiredArgsConstructor
public class TopDefectLinesController {

    private final EventService eventService;

    @GetMapping("/top-defect-lines")
    public List<TopDefectLineResponse> topDefectLines(
            @RequestParam String factoryId,
            @RequestParam String from,
            @RequestParam String to,
            @RequestParam(defaultValue = "10") int limit
    ) {
        return eventService.getTopDefectLines(
                factoryId,
                Instant.parse(from.trim()),
                Instant.parse(to.trim()),
                limit
        );
    }
}
