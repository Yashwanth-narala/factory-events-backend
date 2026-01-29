package com.example.demo.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(
        name = "machine_event",
        indexes = {
                @Index(name = "idx_machine_time", columnList = "machineId,eventTime")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MachineEvent {

    @Id
    private String eventId;

    private Instant eventTime;

    private Instant receivedTime;

    private String machineId;

    private Long durationMs;

    private Integer defectCount;

    private String factoryId;

    private String lineId;

    private String payloadHash;
}
