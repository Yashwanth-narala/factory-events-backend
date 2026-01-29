package com.example.demo.repository;

import com.example.demo.model.MachineEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface MachineEventRepository
        extends JpaRepository<MachineEvent, String> {

    // =========================
    // 1️⃣ Stats endpoint query
    // =========================
    @Query("""
        SELECT e FROM MachineEvent e
        WHERE e.machineId = :machineId
          AND e.eventTime >= :start
          AND e.eventTime < :end
    """)
    List<MachineEvent> findEventsInWindow(
            @Param("machineId") String machineId,
            @Param("start") Instant start,
            @Param("end") Instant end
    );

    // =================================
    // 2️⃣ Top Defect Lines query
    // =================================
    @Query("""
        SELECT e FROM MachineEvent e
        WHERE e.factoryId = :factoryId
          AND e.eventTime >= :from
          AND e.eventTime < :to
          AND e.defectCount IS NOT NULL
          AND e.defectCount <> -1
          AND e.lineId IS NOT NULL
    """)
    List<MachineEvent> findForTopDefectLines(
            @Param("factoryId") String factoryId,
            @Param("from") Instant from,
            @Param("to") Instant to
    );
}
