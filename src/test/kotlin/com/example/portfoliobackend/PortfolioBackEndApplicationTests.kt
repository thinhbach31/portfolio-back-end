package com.example.portfoliobackend

import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.SpringBootTest

@SpringBootTest
class PortfolioBackEndApplicationTests {

    @Test
    fun contextLoads() {
        // Verifies the full Spring context starts without errors.
        // Uses H2 in-memory DB (configured in src/test/resources/application.yaml).
    }

}
