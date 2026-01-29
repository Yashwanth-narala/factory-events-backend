
package com.example.demo;

import com.example.demo.model.MachineEvent;

import java.sql.*;
        import java.time.Instant;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ConcurrencyDemo {

    private static final String URL =
            "jdbc:mysql://localhost:3306/factory_events_db";
    private static final String USER = "root";
    private static final String PASS = "root";

    public static void main(String[] args) throws InterruptedException {

        int threads = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threads);
        CountDownLatch latch = new CountDownLatch(threads);

        String eventId = "CONCURRENT-MANUAL-1";

        for (int i = 0; i < threads; i++) {
            executor.submit(() -> {
                try {
                    insertEvent(eventId);
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await();
        executor.shutdown();

        long count = countEvents(eventId);

        System.out.println("=================================");
        System.out.println("Concurrency test finished");
        System.out.println("Threads fired: " + threads);
        System.out.println("Rows in DB for eventId '" + eventId + "': " + count);
        System.out.println("=================================");
    }

    private static void insertEvent(String eventId) {
        try (Connection con = DriverManager.getConnection(URL, USER, PASS)) {

            PreparedStatement ps = con.prepareStatement(
                    "INSERT IGNORE INTO machine_event " +
                            "(event_id, event_time, received_time, machine_id, duration_ms, defect_count, factory_id, line_id, payload_hash) " +
                            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)");

            ps.setString(1, eventId);
            ps.setTimestamp(2, Timestamp.from(Instant.now()));
            ps.setTimestamp(3, Timestamp.from(Instant.now()));
            ps.setString(4, "M-CONCURRENT");
            ps.setLong(5, 1000);
            ps.setInt(6, 1);
            ps.setString(7, "F01");
            ps.setString(8, "L01");
            ps.setString(9, "hash");

            ps.executeUpdate();

        } catch (SQLException e) {
            // duplicate ignored
        }
    }

    private static long countEvents(String eventId) {
        try (Connection con = DriverManager.getConnection(URL, USER, PASS)) {

            PreparedStatement ps =
                    con.prepareStatement(
                            "SELECT COUNT(*) FROM machine_event WHERE event_id = ?");
            ps.setString(1, eventId);

            ResultSet rs = ps.executeQuery();
            rs.next();
            return rs.getLong(1);

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
