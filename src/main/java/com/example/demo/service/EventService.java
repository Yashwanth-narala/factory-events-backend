package com.example.demo.service;

import com.example.demo.dto.BatchResponse;
import com.example.demo.dto.EventRequest;
import com.example.demo.dto.StatsResponse;
import com.example.demo.dto.TopDefectLineResponse;
import com.example.demo.exception.ValidationError;
import com.example.demo.model.MachineEvent;
import com.example.demo.repository.MachineEventRepository;
import com.example.demo.util.PayloadHashUtil;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EventService {

    private final MachineEventRepository repository;

    private static final long MAX_DURATION_MS = 6 * 60 * 60 * 1000; // 6 hours

    // =========================
    // 1️⃣ BATCH INGEST ENDPOINT
    // =========================
    @Transactional
    public BatchResponse ingestBatch(List<EventRequest> requests) {

        int accepted = 0;
        int rejected = 0;
        int deduped = 0;
        int updated = 0;

        List<BatchResponse.Rejection> rejections = new ArrayList<>();

        Instant now = Instant.now();

        for (EventRequest req : requests) {

            // Validate duration
            if (req.getDurationMs() < 0 || req.getDurationMs() > MAX_DURATION_MS) {
                rejected++;
                rejections.add(new BatchResponse.Rejection(
                        req.getEventId(),
                        ValidationError.INVALID_DURATION.name()
                ));
                continue;
            }

            // Validate future eventTime (15 mins)
            if (req.getEventTime().isAfter(now.plus(15, ChronoUnit.MINUTES))) {
                rejected++;
                rejections.add(new BatchResponse.Rejection(
                        req.getEventId(),
                        ValidationError.EVENT_TIME_IN_FUTURE.name()
                ));
                continue;
            }

            // Build payload hash
            String payload =
                    req.getEventId() + "|" +
                            req.getEventTime() + "|" +
                            req.getMachineId() + "|" +
                            req.getDurationMs() + "|" +
                            req.getDefectCount() + "|" +
                            req.getFactoryId() + "|" +
                            req.getLineId();

            String newHash = PayloadHashUtil.hash(payload);

            Optional<MachineEvent> existingOpt =
                    repository.findById(req.getEventId());

            // Dedup / Update logic
            if (existingOpt.isPresent()) {

                MachineEvent existing = existingOpt.get();

                // Same payload → DEDUPE
                if (existing.getPayloadHash().equals(newHash)) {
                    deduped++;
                    continue;
                }

                // Different payload + newer receivedTime → UPDATE
                if (now.isAfter(existing.getReceivedTime())) {
                    existing.setEventTime(req.getEventTime());
                    existing.setMachineId(req.getMachineId());
                    existing.setDurationMs(req.getDurationMs());
                    existing.setDefectCount(req.getDefectCount());
                    existing.setFactoryId(req.getFactoryId());
                    existing.setLineId(req.getLineId());
                    existing.setPayloadHash(newHash);
                    existing.setReceivedTime(now);

                    repository.save(existing);
                    updated++;
                }

                continue; // older event ignored
            }

            // New event → INSERT
            MachineEvent event = new MachineEvent();
            event.setEventId(req.getEventId());
            event.setEventTime(req.getEventTime());
            event.setReceivedTime(now);
            event.setMachineId(req.getMachineId());
            event.setDurationMs(req.getDurationMs());
            event.setDefectCount(req.getDefectCount());
            event.setFactoryId(req.getFactoryId());
            event.setLineId(req.getLineId());
            event.setPayloadHash(newHash);

            repository.save(event);
            accepted++;
        }

        return BatchResponse.builder()
                .accepted(accepted)
                .rejected(rejected)
                .deduped(deduped)
                .updated(updated)
                .rejections(rejections)
                .build();
    }

    // =========================
    // 2️⃣ STATS ENDPOINT
    // =========================
    public StatsResponse getStats(String machineId, Instant start, Instant end) {

        List<MachineEvent> events =
                repository.findEventsInWindow(machineId, start, end);

        long eventsCount = events.size();

        long defectsCount = events.stream()
                .filter(e -> e.getDefectCount() != null && e.getDefectCount() != -1)
                .mapToLong(MachineEvent::getDefectCount)
                .sum();

        double windowHours =
                (end.getEpochSecond() - start.getEpochSecond()) / 3600.0;

        double avgDefectRate =
                windowHours > 0 ? defectsCount / windowHours : 0.0;

        String status =
                avgDefectRate < 2.0 ? "Healthy" : "Warning";

        return StatsResponse.builder()
                .machineId(machineId)
                .start(start)
                .end(end)
                .eventsCount(eventsCount)
                .defectsCount(defectsCount)
                .avgDefectRate(avgDefectRate)
                .status(status)
                .build();
    }

    // =========================
    // 3️⃣ TOP DEFECT LINES
    // =========================
    public List<TopDefectLineResponse> getTopDefectLines(
            String factoryId,
            Instant from,
            Instant to,
            int limit
    ) {

        List<MachineEvent> events =
                repository.findForTopDefectLines(factoryId, from, to);

        Map<String, List<MachineEvent>> byLine =
                events.stream()
                        .collect(Collectors.groupingBy(MachineEvent::getLineId));

        List<TopDefectLineResponse> result = new ArrayList<>();

        for (Map.Entry<String, List<MachineEvent>> entry : byLine.entrySet()) {

            String lineId = entry.getKey();
            List<MachineEvent> lineEvents = entry.getValue();

            long eventCount = lineEvents.size();

            long totalDefects = lineEvents.stream()
                    .mapToLong(MachineEvent::getDefectCount)
                    .sum();

            double defectsPercent =
                    eventCount > 0
                            ? Math.round((totalDefects * 100.0 / eventCount) * 100.0) / 100.0
                            : 0.0;

            result.add(new TopDefectLineResponse(
                    lineId,
                    totalDefects,
                    eventCount,
                    defectsPercent
            ));
        }

        return result.stream()
                .sorted(Comparator.comparingLong(TopDefectLineResponse::getTotalDefects)
                        .reversed())
                .limit(limit)
                .toList();
    }
}
