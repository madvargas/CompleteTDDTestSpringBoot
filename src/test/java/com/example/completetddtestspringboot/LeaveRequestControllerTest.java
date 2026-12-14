package com.example.completetddtestspringboot;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(LeaveRequestController.class)
class LeaveRequestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private LeaveRequestService leaveRequestService;

    @Test
    void shouldReturn201WhenLeaveRequestIsValid() throws Exception {
        var saved = new LeaveRequestResponse(1L, "emp-1",
                LocalDate.of(2026, 6, 10),
                LocalDate.of(2026, 6, 12), "PENDING");
        when(leaveRequestService.submitLeave(any())).thenReturn(saved);

        mockMvc.perform(post("/api/v1/leave-requests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                    {
                      "employeeId": "emp-1",
                      "startDate": "2026-06-10",
                      "endDate": "2026-06-12"
                    }
                    """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    void shouldReturn409WhenLeaveOverlaps() throws Exception {
        when(leaveRequestService.submitLeave(any()))
                .thenThrow(new OverlappingLeaveException("Leave dates overlap with an existing request"));

        mockMvc.perform(post("/api/v1/leave-requests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                    {
                      "employeeId": "emp-1",
                      "startDate": "2026-06-10",
                      "endDate": "2026-06-12"
                    }
                    """))
                .andExpect(status().isConflict());
    }
}
