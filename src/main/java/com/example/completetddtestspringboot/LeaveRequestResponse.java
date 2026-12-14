package com.example.completetddtestspringboot;

import java.time.LocalDate;

public record LeaveRequestResponse(
        Long id,
        String employeeId,
        LocalDate startDate,
        LocalDate endDate,
        String status
) {}