package com.jiaodian.jiaodian.controller;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.jiaodian.jiaodian.common.GlobalExceptionHandler;
import com.jiaodian.jiaodian.service.NotificationService;
import com.jiaodian.jiaodian.service.RentalService;
import com.jiaodian.jiaodian.service.ReservationService;
import com.jiaodian.jiaodian.service.UserService;

@ExtendWith(MockitoExtension.class)
class OtherRequestValidationTest {
    @Mock
    private RentalService rentalService;
    @Mock
    private NotificationService notificationService;
    @Mock
    private ReservationService reservationService;
    @Mock
    private UserService userService;

    @InjectMocks
    private RentalController rentalController;
    @InjectMocks
    private NotificationController notificationController;
    @InjectMocks
    private ReservationController reservationController;
    @InjectMocks
    private UserController userController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(
                        rentalController, notificationController, reservationController, userController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void rejectsNonPositiveRentalQuantity() throws Exception {
        mockMvc.perform(post("/rentals")
                        .requestAttr("userId", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"toolId\":1,\"quantity\":0,"
                                + "\"startTime\":\"2026-12-24T00:00:00.000Z\","
                                + "\"endTime\":\"2026-12-25T00:00:00.000Z\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("租借数量必须大于 0"));

        verifyNoInteractions(rentalService);
    }

    @Test
    void rejectsMissingRentalTimes() throws Exception {
        mockMvc.perform(post("/rentals")
                        .requestAttr("userId", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"toolId\":1,\"quantity\":1}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(rentalService);
    }

    @Test
    void rejectsBlankNotificationTitleAndContent() throws Exception {
        mockMvc.perform(post("/notifications")
                        .requestAttr("userId", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"   \",\"content\":\"Body\","
                                + "\"category\":\"COMPANY\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("通知标题不能为空"));

        mockMvc.perform(post("/notifications")
                        .requestAttr("userId", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Title\",\"content\":\"   \","
                                + "\"category\":\"COMPANY\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("通知内容不能为空"));

        mockMvc.perform(post("/notifications")
                        .requestAttr("userId", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Title\",\"content\":\"Body\","
                                + "\"category\":\"OTHER\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("新闻分类无效"));

        verifyNoInteractions(notificationService);
    }

    @Test
    void rejectsBlankReviewStatusForReservationsAndRentals() throws Exception {
        mockMvc.perform(put("/reservations/1/review")
                        .requestAttr("userId", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"   \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400));

        mockMvc.perform(put("/rentals/1/review")
                        .requestAttr("userId", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"   \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400));

        verifyNoInteractions(reservationService, rentalService);
    }

    @Test
    void rejectsInvalidAdminProfileUpdate() throws Exception {
        mockMvc.perform(put("/users/2")
                        .requestAttr("userId", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"phone\":\"not-a-phone\"}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(userService);
    }
}
