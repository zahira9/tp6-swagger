package ma.uca.mlia.swagger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class OpenApiDocumentationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void leDocumentOpenApiEstExpose() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.openapi").exists())
                .andExpect(jsonPath("$.info.title").value("TP 6 — API Produits"))
                .andExpect(jsonPath("$.paths['/api/produits']").exists())
                .andExpect(jsonPath("$.paths['/api/produits/{id}']").exists());
    }

    @Test
    void leSchemaProduitEstDecrit() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(jsonPath("$.components.schemas.Produit.properties.prix").exists())
                .andExpect(jsonPath("$.components.schemas.Produit.properties.stock").exists());
    }

    @Test
    void laperationDeCreationEstDocumentee() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(jsonPath("$.paths['/api/produits'].post.summary").value("Creer un produit"))
                .andExpect(jsonPath("$.paths['/api/produits'].post.responses['201']").exists());
    }

    @Test
    void lInterfaceSwaggerUiEstAccessible() throws Exception {
        mockMvc.perform(get("/swagger-ui/index.html"))
                .andExpect(status().isOk());
    }

    @Test
    void lApiMetierFonctionne() throws Exception {
        mockMvc.perform(get("/api/produits/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("Clavier mechanisme"));
        mockMvc.perform(get("/api/produits/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void leFiltrePrixMaxAgit() throws Exception {
        String body = mockMvc.perform(get("/api/produits").param("prixMax", "20"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertThat(body).contains("Souris sans fil").doesNotContain("Clavier mechanisme");
    }
}
