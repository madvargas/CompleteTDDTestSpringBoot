package com.example.completetddtestspringboot;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LeaveRequestService {

    private final LeaveRequestRepository repository;

    public LeaveRequestService(LeaveRequestRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public LeaveRequestResponse submitLeave(CreateLeaveRequest request) {
        if (request.endDate().isBefore(request.startDate())) {
            throw new IllegalArgumentException("End date cannot be before start date");
        }

        if (repository.existsOverlappingLeave(request.employeeId(), request.startDate(), request.endDate())) {
            throw new OverlappingLeaveException("Employee already has an active leave request in this date range");
        }

        LeaveRequestEntity entity = new LeaveRequestEntity(
                request.employeeId(),
                request.startDate(),
                request.endDate(),
                LeaveStatus.PENDING
        );

        LeaveRequestEntity saved = repository.save(entity);
        return new LeaveRequestResponse(
                saved.getId(),
                saved.getEmployeeId(),
                saved.getStartDate(),
                saved.getEndDate(),
                saved.getStatus().name()
        );
    }

}
