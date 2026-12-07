package com.example.elearning;

import com.example.elearning.service.AdminStatisticsService;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class ElearningApplicationTests {

    @Autowired
    private AdminStatisticsService statisticsService;

    @Test
    void contextLoads() {
    }

    @Test
    void generatesStatisticsInBackground() throws Exception {
        Future<?> reportTask = statisticsService.generateReport();
        assertNotNull(reportTask);

        // Wait up to ten seconds so a stuck background task fails the test.
        reportTask.get(10, TimeUnit.SECONDS);

        assertFalse(statisticsService.isRunning());
        assertTrue(statisticsService.getStatus().contains("successfully"));
        assertTrue(statisticsService.getReport().contains("Students:"));
        assertTrue(statisticsService.getReport().contains("Enrollments:"));
    }
}
