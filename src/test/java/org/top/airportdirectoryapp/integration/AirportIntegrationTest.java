package org.top.airportdirectoryapp.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.top.airportdirectoryapp.model.Airport;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class AirportIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void testApiEndpoints() {
        // Test GET all airports
        ResponseEntity<Airport[]> response = restTemplate.getForEntity("/api/airport", Airport[].class);
        assertEquals(HttpStatus.OK, response.getStatusCode());

        // Test POST new airport
        Airport newAirport = new Airport("TEST", "Test Airport", 2);
        ResponseEntity<Void> postResponse = restTemplate.postForEntity("/api/airport", newAirport, Void.class);
        assertEquals(HttpStatus.CREATED, postResponse.getStatusCode());

        // Test GET by code
        ResponseEntity<Airport> getResponse = restTemplate.getForEntity("/api/airport/TEST", Airport.class);
        assertEquals(HttpStatus.OK, getResponse.getStatusCode());
        assertNotNull(getResponse.getBody());
        assertEquals("TEST", getResponse.getBody().getCode());

        // Test DELETE
        restTemplate.delete("/api/airport/TEST");

        // Verify deletion
        ResponseEntity<Airport> verifyResponse = restTemplate.getForEntity("/api/airport/TEST", Airport.class);
        assertEquals(HttpStatus.NOT_FOUND, verifyResponse.getStatusCode());
    }
}