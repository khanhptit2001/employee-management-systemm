//package com.example.employee_management.Controller;
//
//import com.example.employee_management.DTO.Request.WeeklySubmitRequest;
//import com.example.employee_management.DTO.Response.WeeklySubmitResponse;
//import com.example.employee_management.Service.WeeklySubmitService;
//import com.fasterxml.jackson.databind.ObjectMapper;
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
//import org.springframework.cache.CacheManager;
//import org.springframework.http.MediaType;
//import org.springframework.security.test.context.support.WithMockUser;
//import org.springframework.test.context.bean.override.mockito.MockitoBean;
//import org.springframework.test.web.servlet.MockMvc;
//
//import java.time.LocalDate;
//import java.util.UUID;
//
//import static org.mockito.ArgumentMatchers.any;
//import static org.mockito.Mockito.*;
//import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
//import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
//
//@WebMvcTest(WeeklySubmitController.class)
//class WeeklySubmitControllerTest {
//
//    @Autowired
//    private MockMvc mockMvc;
//
//    @Autowired
//    private ObjectMapper objectMapper;
//
//    @MockitoBean
//    private WeeklySubmitService weeklySubmitService;
//
//    @MockitoBean
//    private CacheManager cacheManager;
//
//    @Test
//    @WithMockUser
//    void createWeeklySubmit_Success() throws Exception {
//
//        UUID employeeId = UUID.randomUUID();
//
//        WeeklySubmitRequest request = WeeklySubmitRequest.builder()
//                .employeeId(employeeId)
//                .startDate(LocalDate.of(2026, 7, 13))
//                .endDate(LocalDate.of(2026, 7, 19))
//                .build();
//
//        WeeklySubmitResponse response = WeeklySubmitResponse.builder()
//                .employeeId(employeeId)
//                .employeeName("Hung")
//                .build();
//
//        when(weeklySubmitService.submitWeek(any(WeeklySubmitRequest.class)))
//                .thenReturn(response);
//
//        mockMvc.perform(post("/weekly-submit")
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(objectMapper.writeValueAsString(request)))
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("$.code").value(201))
//                .andExpect(jsonPath("$.message").value("Tao weekly submit thanh cong!"))
//                .andExpect(jsonPath("$.data.employeeName").value("Hung"));
//
//        verify(weeklySubmitService).submitWeek(any(WeeklySubmitRequest.class));
//    }
//}