package com.example.restaurant.management;

import jakarta.persistence.EntityManagerFactory;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.data.jpa.JpaRepositoriesAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.test.context.TestPropertySource;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest(
        classes = MappingValidationTest.MappingOnlyConfig.class,
        webEnvironment = SpringBootTest.WebEnvironment.NONE
)
@TestPropertySource(properties = {
        "spring.jpa.hibernate.ddl-auto=validate"
})
class MappingValidationTest {

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    @Test
    void entityMappingsShouldMatchDatabase() {
        assertNotNull(entityManagerFactory);
    }

    @Configuration(proxyBeanMethods = false)
    @EnableAutoConfiguration(
            exclude = JpaRepositoriesAutoConfiguration.class
    )
    @EntityScan(basePackages = "com.example.restaurant.management.Entity")
    static class MappingOnlyConfig {
    }
}
