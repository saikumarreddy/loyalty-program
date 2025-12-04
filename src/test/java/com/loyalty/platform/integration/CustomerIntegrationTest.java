package com.loyalty.platform.integration;

import com.loyalty.platform.domain.customer.CustomerTier;
import com.loyalty.platform.dto.CustomerRegistrationRequest;
import com.loyalty.platform.dto.CustomerResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
class CustomerIntegrationTest {

    @Container
    static MongoDBContainer mongoDBContainer = new MongoDBContainer("mongo:7.0")
            .withExposedPorts(27017);

    @DynamicPropertySource
    static void setProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.data.mongodb.uri", mongoDBContainer::getReplicaSetUrl);
        registry.add("spring.kafka.bootstrap-servers", () -> "localhost:9999"); // Dummy Kafka for this test
    }

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void registerCustomer_Success() {
        // Arrange
        CustomerRegistrationRequest request = CustomerRegistrationRequest.builder()
                .firstName("Integration")
                .lastName("Test")
                .email("integration.test@example.com")
                .tier(CustomerTier.BRONZE)
                .build();

        // Act
        ResponseEntity<CustomerResponse> response = restTemplate.postForEntity(
                "/api/v1/customers",
                request,
                CustomerResponse.class);

        // Assert
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Integration", response.getBody().getFirstName());
        assertEquals("Test", response.getBody().getLastName());
        assertNotNull(response.getBody().getCustomerId());
    }

    @Test
    void getCustomer_Success() {
        // Arrange - First create a customer
        CustomerRegistrationRequest request = CustomerRegistrationRequest.builder()
                .firstName("Get")
                .lastName("Test")
                .email("get.test@example.com")
                .tier(CustomerTier.SILVER)
                .build();

        ResponseEntity<CustomerResponse> createResponse = restTemplate.postForEntity(
                "/api/v1/customers",
                request,
                CustomerResponse.class);

        String customerId = createResponse.getBody().getCustomerId();

        // Act
        ResponseEntity<CustomerResponse> getResponse = restTemplate.getForEntity(
                "/api/v1/customers/" + customerId,
                CustomerResponse.class);

        // Assert
        assertEquals(HttpStatus.OK, getResponse.getStatusCode());
        assertNotNull(getResponse.getBody());
        assertEquals(customerId, getResponse.getBody().getCustomerId());
        assertEquals("Get", getResponse.getBody().getFirstName());
    }
}
