package ma.uca.mlia.swagger;

import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

// TP 6 : les annotations springdoc decrivent l'API ; elles completent (ou
// remplacent) ce que l'introspection deduit des signatures Java.
@Tag(name = "Produits", description = "Catalogue de produits")
@RestController
@RequestMapping("/api/produits")
public class ProduitController {

    private final Map<Long, Produit> produits = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    public ProduitController() {
        produits.put(1L, new Produit(1L, "Clavier mechanisme", 49.90, 25));
        produits.put(2L, new Produit(2L, "Souris sans fil", 19.90, 40));
    }

    @Operation(summary = "Lister les produits",
            description = "Retourne tout le catalogue, trie par identifiant.",
            parameters = @Parameter(name = "prixMax", description = "Filtre optionnel : prix maximum"))
    @ApiResponse(responseCode = "200", description = "Liste retournee")
    @GetMapping
    public List<Produit> lister(@RequestParam(required = false) Double prixMax) {
        return produits.values().stream()
                .filter(p -> prixMax == null || p.prix() <= prixMax)
                .sorted((a, b) -> Long.compare(a.id(), b.id()))
                .toList();
    }

    @Operation(summary = "Obtenir un produit par identifiant")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Produit trouve"),
            @ApiResponse(responseCode = "404", description = "Produit inexistant",
                    content = @Content(schema = @Schema(implementation = Map.class)))
    })
    @GetMapping("/{id}")
    public Produit parId(@Parameter(description = "Identifiant du produit", example = "1") @PathVariable Long id) {
        Produit p = produits.get(id);
        if (p == null) {
            throw new ProduitIntrouvable(id);
        }
        return p;
    }

    @Operation(summary = "Creer un produit")
    @ApiResponse(responseCode = "201", description = "Produit cree, en-tete Location renseigne")
    @PostMapping
    public ResponseEntity<Produit> creer(@Valid @RequestBody Produit produit) {
        long id = sequence.incrementAndGet() + 100;
        Produit cree = new Produit(id, produit.nom(), produit.prix(), produit.stock());
        produits.put(id, cree);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(id).toUri();
        return ResponseEntity.created(location).body(cree);
    }

    @Operation(summary = "Supprimer un produit", security = @SecurityRequirement(name = "none"))
    @ApiResponse(responseCode = "204", description = "Produit supprime")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        if (produits.remove(id) == null) {
            throw new ProduitIntrouvable(id);
        }
        return ResponseEntity.noContent().build();
    }

    @io.swagger.v3.oas.annotations.Hidden
    @ExceptionHandler(ProduitIntrouvable.class)
    public ResponseEntity<Map<String, Object>> introuvable(ProduitIntrouvable ex) {
        return ResponseEntity.status(404).body(Map.of("status", 404, "message", ex.getMessage()));
    }

    static class ProduitIntrouvable extends RuntimeException {
        ProduitIntrouvable(Long id) {
            super("Produit " + id + " introuvable");
        }
    }
}
