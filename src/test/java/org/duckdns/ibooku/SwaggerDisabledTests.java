package org.duckdns.ibooku;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "SWAGGER_ENABLED=false")
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SwaggerDisabledTests {
    @Autowired
    private MockMvc mockMvc;

    @Test
    void 문서를_끄면_모두_404이고_API는_동작한다() throws Exception {
        for (String path : new String[]{"/v3/api-docs", "/v3/api-docs.yaml", "/v3/api-docs/swagger-config", "/swagger-ui.html", "/swagger-ui/index.html",
                "/webjars/swagger-ui/index.html", "/webjars/swagger-ui/swagger-ui-bundle.js"}) {
            mockMvc.perform(get(path)).andExpect(status().isNotFound());
        }
        mockMvc.perform(get("/user/email-check").param("email", "a@example.com")).andExpect(status().isOk());
    }
}
