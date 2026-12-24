# TP 6 — Spring Boot et Swagger : documentation d'API

**Cours :** Architecture Microservices — Services Web RESTful avec Spring MVC

**Objectif :** documenter une API REST de façon **exécutable** : contrat OpenAPI 3 généré
depuis le code, interface Swagger UI pour l'essayer, descriptions enrichies par annotations.

> Le lab (157) est protégé par connexion ; ce TP s'appuie sur son titre officiel :
> **« TP 6 : Spring Boot et Swagger - Documentation d'API Microservices »**.

---

## Captures d'exécution

**Interface Swagger UI** (opérations dépliées, bouton *Try it out* actif) :

![Swagger UI](screenshots/tp6-swagger-ui.png)

**Contrat OpenAPI généré** et appels réels :

![Contrat OpenAPI](screenshots/tp6-contrat.png)

---

## 1. Principe

`springdoc-openapi` **introspecte** les contrôleurs Spring au démarrage et produit un
document conforme **OpenAPI 3**. Swagger UI l'affiche et permet d'exécuter les appels
depuis le navigateur.

| URL | Contenu |
|---|---|
| `/v3/api-docs` | contrat **JSON** (machine) |
| `/swagger-ui.html` (→ `/swagger-ui/index.html`) | interface **humaine** |

```xml
<dependency>
  <groupId>org.springdoc</groupId>
  <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
  <version>2.6.0</version>
</dependency>
```

Aucune annotation n'est obligatoire : les chemins, verbes, paramètres et schémas sont
déduits des signatures. Les annotations servent à **préciser** ce que l'introspection
ne peut pas deviner (exemples, codes d'erreur, descriptions).

---

## 2. Ce qui a été documenté

### Métadonnées globales (`OpenApiConfig`)

Titre, version, description, contact, licence, serveurs. C'est ce que voit l'utilisateur
en haut de Swagger UI.

### Annotations utilisées

| Annotation | Effet |
|---|---|
| `@Tag` | regroupe les opérations (ici « Produits ») |
| `@Operation(summary, description)` | libellé de l'opération |
| `@ApiResponse` / `@ApiResponses` | documente les codes 200/201/404 |
| `@Parameter` | décrit un paramètre (`id`, `prixMax`) |
| `@Schema` | décrit un champ, un exemple, un minimum, un mode `READ_ONLY` |
| `@Hidden` | exclut un handler d'erreur interne de la documentation |

### Le résultat

| Méthode | Chemin | Documenté |
|---|---|---|
| GET | `/api/produits` | filtre optionnel `prixMax` |
| GET | `/api/produits/{id}` | 200 et **404** (schéma d'erreur) |
| POST | `/api/produits` | 201 + en-tête `Location` |
| DELETE | `/api/produits/{id}` | 204 |

Le champ `id` est marqué `accessMode = READ_ONLY` : Swagger l'affiche en lecture seule
dans le formulaire de création, puisqu'il est généré par le serveur.

---

## 3. Vérifications

**Tests automatisés** (`mvn clean verify`) :

```
Tests run: 6, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

Cas couverts : document exposé (`openapi`, `info.title`), chemins présents, schéma `Produit`
complet, opération `POST` documentée avec sa réponse 201, interface Swagger UI servie (200),
comportement métier (200/404, filtre `prixMax`).

**Appels réels** (port 8096) :

```
GET /v3/api-docs          -> 200  OpenAPI 3.0.1, titre "TP 6 — API Produits"
GET /swagger-ui/index.html-> 200
GET /api/produits/1       -> 200  {"id":1,"nom":"Clavier mechanisme",...}
GET /api/produits/999     -> 404  {"status":404,"message":"Produit 999 introuvable"}
```

---

## 4. Réflexion : pourquoi documenter automatiquement

* **Le contrat ne peut pas mentir** : il est produit depuis le code, donc il reste aligné
  avec l'implémentation (à l'inverse d'un document Word qui se périme).
* **Test manuel sans Postman** : Swagger UI exécute les appels, ce qui accélère la mise au
  point et la démonstration.
* **Génération de clients** : le JSON OpenAPI sert à générer des SDK (Java, TypeScript,
  Kotlin…) — utile pour les clients React/Android des TP 9 et 10.
* **Contrat d'équipe** : en microservices, le contrat est la référence que consomment les
  autres équipes ; on peut le versionner ou le publier pour le *contract testing*.

### Limites

* La documentation ne remplace pas les tests : elle décrit l'API, elle ne protège pas
  contre une régression.
* En production, on restreint souvent l'accès à `/swagger-ui` (Spring Security) ou on
  désactive `springdoc` hors profils de développement via `springdoc.api-docs.enabled=false`.
* Les exemples restent écrits à la main : ils peuvent diverger si on ne les relit pas.