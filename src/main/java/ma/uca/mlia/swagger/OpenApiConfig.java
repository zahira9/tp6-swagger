package ma.uca.mlia.swagger;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// Metadonnees globales de la documentation OpenAPI.
@Configuration
public class OpenApiConfig {

    @Value("${server.port:8080}")
    private int port;

    @Bean
    public OpenAPI tp6OpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("TP 6 — API Produits")
                        .version("1.0.0")
                        .description("Documentation generee par springdoc-openapi : "
                                + "contrat OpenAPI 3, interface Swagger UI et introspection JSON.")
                        .contact(new Contact().name("Etudiant TP6").email("etudiant@uca.ac.ma"))
                        .license(new License().name("TP pedagogique")))
                .addServersItem(new Server().url("http://localhost:" + port).description("Local"));
    }
}
