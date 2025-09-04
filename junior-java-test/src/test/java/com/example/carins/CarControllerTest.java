package com.example.carins;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class CarControllerTest {

    @Autowired
    private MockMvc mockMvc;


    @Test
    void testInsuranceValid_invalidCarId_returns404() throws Exception {
        mockMvc.perform(get("/api/cars/999/insurance-valid?date=2025-01-01"))
                .andExpect(status().isNotFound());
    }


    @Test
    void testInsuranceValid_invalidDateFormat_returns400() throws Exception {
        mockMvc.perform(get("/api/cars/1/insurance-valid?date=01-01-2025"))
                .andExpect(status().isBadRequest());
    }


    @Test
    void testInsuranceValid_impossibleDate_returns400() throws Exception {
        mockMvc.perform(get("/api/cars/1/insurance-valid?date=1500-01-01"))
                .andExpect(status().isBadRequest());
    }


    @Test
    void testInsuranceValid_validCase_returns200() throws Exception {

        LocalDate testDate = LocalDate.of(2025, 3, 1);

        mockMvc.perform(get("/api/cars/1/insurance-valid?date=" + testDate))
                .andExpect(status().isOk());
    }
}
