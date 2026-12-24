# TP 6 — Spring Boot et Swagger

Documentation d'API REST : contrat **OpenAPI 3** généré par springdoc et interface
**Swagger UI** exécutable.

📄 **Rapport : [docs/RAPPORT-TP06.md](docs/RAPPORT-TP06.md)**

## Aperçu

![Swagger UI](docs/screenshots/tp6-swagger-ui.png)

## Lancer

```powershell
mvn clean verify             # 6 tests
java -jar target/tp6-swagger.jar
```

| URL | Contenu |
|---|---|
| <http://localhost:8096/swagger-ui.html> | interface Swagger UI |
| <http://localhost:8096/v3/api-docs> | contrat OpenAPI (JSON) |
| <http://localhost:8096/api/produits> | API métier |

## API documentée

| Méthode | Chemin | Statuts |
|---|---|---|
| GET | `/api/produits?prixMax=` | 200 |
| GET | `/api/produits/{id}` | 200 / 404 |
| POST | `/api/produits` | 201 + `Location` |
| DELETE | `/api/produits/{id}` | 204 / 404 |

## Points clés

- `springdoc-openapi-starter-webmvc-ui` : introspection automatique des contrôleurs
- `@Tag`, `@Operation`, `@ApiResponse`, `@Parameter`, `@Schema`, `@Hidden`
- `accessMode = READ_ONLY` sur l'`id` (généré par le serveur)
- Swagger UI : bouton **Try it out** pour exécuter les appels depuis le navigateur

## Validation

```
Tests run: 6, Failures: 0, Errors: 0  →  BUILD SUCCESS
```