package com.example.completetddtestspringboot;

import java.time.LocalDate;

public record CreateLeaveRequest(
        String employeeId,
        LocalDate startDate,
        LocalDate endDate
) {}