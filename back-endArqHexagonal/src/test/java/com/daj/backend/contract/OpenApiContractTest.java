package com.daj.backend.contract;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

/**
 * openapi.yaml es el contrato con el front. Si el codigo deja de cumplirlo, este test falla.
 * Para aceptar un cambio: mvn test -Dtest=OpenApiContractTest -Dopenapi.update=true
 */
@SpringBootTest
@AutoConfigureMockMvc
class OpenApiContractTest {

    private static final Path CONTRACT = Path.of("src/main/resources/openapi.yaml");

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("La API real coincide con el contrato openapi.yaml")
    void apiMatchesContract() throws Exception {
        String actual = mockMvc.perform(get("/v3/api-docs.yaml")).andReturn()
                .getResponse().getContentAsString(StandardCharsets.UTF_8).replace("\r\n", "\n");

        if (Boolean.getBoolean("openapi.update")) {
            Files.writeString(CONTRACT, actual);
        }
        assertThat(actual).contains("/v1/articles");
        assertThat(actual).isEqualTo(Files.readString(CONTRACT).replace("\r\n", "\n"));
    }
}
