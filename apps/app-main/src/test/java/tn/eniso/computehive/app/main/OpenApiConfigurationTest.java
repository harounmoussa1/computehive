package tn.eniso.computehive.app.main;

import io.swagger.v3.oas.models.OpenAPI;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class OpenApiConfigurationTest {

    @Test
    void publishesApiMetadataAndBrowserSessionSecuritySchemes() {
        OpenAPI openAPI = new OpenApiConfiguration().computeHiveOpenAPI();

        assertThat(openAPI.getInfo().getTitle()).isEqualTo("ComputeHive REST API");
        assertThat(openAPI.getInfo().getVersion()).isEqualTo("v1");
        assertThat(openAPI.getComponents().getSecuritySchemes())
                .containsKeys("sessionCookie", "csrfHeader");
        assertThat(openAPI.getComponents().getSecuritySchemes().get("sessionCookie").getName())
                .isEqualTo("JSESSIONID");
        assertThat(openAPI.getComponents().getSecuritySchemes().get("csrfHeader").getName())
                .isEqualTo("X-XSRF-TOKEN");
    }
}
