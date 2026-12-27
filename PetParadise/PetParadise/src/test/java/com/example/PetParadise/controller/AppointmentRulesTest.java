package com.example.PetParadise.controller;

import com.example.PetParadise.security.JwtUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Appointment 1 is a seeded VET visit of customer 2 on 15 December 2026, which is in the past. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AppointmentRulesTest {

    private static final LocalDate NEXT_MONTH = LocalDate.now().plusMonths(1);

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtUtil jwtUtil;

    private ResultActions sendAsStaff(HttpMethod method, String url, String json) throws Exception {
        String token = jwtUtil.generateToken(1L, "staff@petparadise.com", "STAFF");
        return mockMvc.perform(request(method, url)
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json));
    }

    private String appointment(String type, LocalDate day, String time) {
        return "{\"appointmentType\":\"" + type + "\",\"customerId\":2,\"timeOfAppointment\":\"" + day + "T" + time + ":00\"}";
    }

    private ResultActions book(String type, LocalDate day, String time) throws Exception {
        return sendAsStaff(HttpMethod.POST, "/appointments/appointments", appointment(type, day, time));
    }

    private ResultActions move(String type, LocalDate day, String time) throws Exception {
        return sendAsStaff(HttpMethod.PUT, "/appointments/1", appointment(type, day, time));
    }

    @Test
    void bookingsMustFitInOpeningHours() throws Exception {
        book("GROOMING", NEXT_MONTH, "16:00").andExpect(status().isBadRequest());
        book("GROOMING", NEXT_MONTH, "23:30").andExpect(status().isBadRequest());
        book("VET", NEXT_MONTH, "08:00").andExpect(status().isBadRequest());

        book("GROOMING", NEXT_MONTH, "15:30").andExpect(status().isOk());
        book("VET", NEXT_MONTH, "09:00").andExpect(status().isOk());
    }

    @Test
    void bookingsMustBeInTheFuture() throws Exception {
        book("VET", LocalDate.now().minusDays(1), "10:00").andExpect(status().isBadRequest());
    }

    @Test
    void movesFollowTheSameRules() throws Exception {
        move("VET", NEXT_MONTH, "16:30").andExpect(status().isBadRequest());
        move("GROOMING", NEXT_MONTH, "16:00").andExpect(status().isBadRequest());
        move("VET", LocalDate.of(2026, 12, 14), "10:00").andExpect(status().isBadRequest());

        move("VET", NEXT_MONTH, "16:00")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.timeOfAppointment").value(NEXT_MONTH + "T16:00:00"));
    }

    @Test
    void aPastAppointmentCanStillBeSavedWithoutMovingIt() throws Exception {
        move("VET", LocalDate.of(2026, 12, 15), "10:00").andExpect(status().isOk());
    }
}
