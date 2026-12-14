package com.example.completetddtestspringboot;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LeaveRequestServiceTest {

    @Mock
    private LeaveRequestRepository repository;

    @InjectMocks
    private LeaveRequestService service;

    @Test
    void shouldThrowWhenEndDateIsBeforeStartDate() {
        var request = new CreateLeaveRequest("emp-1", LocalDate.of(2026, 6, 15),
                LocalDate.of(2026, 6, 10));

        assertThrows(IllegalArgumentException.class, () -> service.submitLeave(request));
        verifyNoInteractions(repository);
    }

    @Test
    void shouldThrowWhenOverlappingLeaveExistsInDatabase() {
        var request = new CreateLeaveRequest("emp-1", LocalDate.of(2026, 6, 10),
                LocalDate.of(2026, 6, 12));
        when(repository.existsOverlappingLeave("emp-1", request.startDate(), request.endDate())).thenReturn(true);

        assertThrows(OverlappingLeaveException.class, () -> service.submitLeave(request));
        verify(repository, never()).save(any());
    }

    @Test
    void shouldSaveAndReturnPendingLeaveWhenValid() {
        var request = new CreateLeaveRequest("emp-1", LocalDate.of(2026, 6, 10),
                LocalDate.of(2026, 6, 12));
        when(repository.existsOverlappingLeave("emp-1", request.startDate(), request.endDate())).thenReturn(false);
        when(repository.save(any(LeaveRequestEntity.class))).thenAnswer(inv -> {
            LeaveRequestEntity entity = inv.getArgument(0);
            entity.setId(42L);
            return entity;
        });

        LeaveRequestResponse response = service.submitLeave(request);

        assertEquals(42L, response.id());
        assertEquals("PENDING", response.status());
    }

}
