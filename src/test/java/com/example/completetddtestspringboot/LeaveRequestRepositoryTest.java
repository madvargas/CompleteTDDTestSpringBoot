package com.example.completetddtestspringboot;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers
class LeaveRequestRepositoryTest {

    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16-alpine");

    @Autowired
    private LeaveRequestRepository repository;

    @Test
    void shouldDetectOverlappingLeaveDatesExcludingRejectedRequests() {
        // Existing approved leave: June 10 - June 15
        repository.save(new LeaveRequestEntity("emp-1", LocalDate.of(2026, 6, 10),
                LocalDate.of(2026, 6, 15), LeaveStatus.APPROVED));
        // Existing rejected leave: July 1 - July 5 (should NOT block new requests)
        repository.save(new LeaveRequestEntity("emp-1", LocalDate.of(2026, 7, 1),
                LocalDate.of(2026, 7, 5), LeaveStatus.REJECTED));

        // Partial overlap at the end (June 14 - June 18) -> true
        assertTrue(repository.existsOverlappingLeave("emp-1", LocalDate.of(2026, 6, 14),
                LocalDate.of(2026, 6, 18)));
        // Adjacent dates (June 16 - June 20) -> false
        assertFalse(repository.existsOverlappingLeave("emp-1", LocalDate.of(2026, 6, 16),
                LocalDate.of(2026, 6, 20)));
        // Overlaps only with REJECTED leave (July 2 - July 3) -> false
        assertFalse(repository.existsOverlappingLeave("emp-1", LocalDate.of(2026, 7, 2),
                LocalDate.of(2026, 7, 3)));
    }
}
