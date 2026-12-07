package tn.esprit.backend.config;

import org.junit.jupiter.api.Test;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class CorsConfigTest {

    /** Exposes the protected configurations map for assertions. */
    static class TestCorsRegistry extends CorsRegistry {
        Map<String, CorsConfiguration> configs() {
            return getCorsConfigurations();
        }
    }

    @Test
    void addCorsMappings_restrictsToConfiguredOrigins() {
        CorsConfig config = new CorsConfig(new String[]{"http://localhost:4200"});
        TestCorsRegistry registry = new TestCorsRegistry();

        config.addCorsMappings(registry);

        CorsConfiguration cors = registry.configs().get("/**");
        assertNotNull(cors);
        assertEquals(List.of("http://localhost:4200"), cors.getAllowedOrigins());
        assertTrue(cors.getAllowedMethods().contains("PUT"));
        assertFalse(cors.getAllowedOrigins().contains("*"));
    }
}
