package ma.uca.mlia.swagger;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;

@Schema(description = "Produit du catalogue")
public record Produit(
        @Schema(description = "Identifiant technique, genere par le serveur", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
        Long id,

        @Schema(description = "Libelle du produit", example = "Clavier mecanique")
        @NotBlank
        String nom,

        @Schema(description = "Prix unitaire en euros", example = "49.90", minimum = "0")
        @PositiveOrZero
        double prix,

        @Schema(description = "Stock disponible", example = "25", minimum = "0")
        @PositiveOrZero
        int stock) {
}
