package mephi.ormfinalnew;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@DisplayName("Application Context Tests")
class OrmFinalNewApplicationTests extends BaseIntegrationTest {
    @Test
    @DisplayName("Should load application context successfully")
    void contextLoads() {
        assertNotNull(this);
    }
}
