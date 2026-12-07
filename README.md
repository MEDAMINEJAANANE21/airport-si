# Airport SI

Système d'information d'un aéroport : flotte, hangars, pistes et vols, avec les règles d'exploitation qui vont avec (un hangar plein refuse un avion, une piste occupée refuse un second vol, un avion en maintenance ne décolle pas).

Projet d'équipe du M1 MIAGE à l'Université Grenoble Alpes.

**Démo en ligne** (front seul, données en mémoire) : https://medaminejaanane21.github.io/airport-si/

| Couche | Choix |
|---|---|
| API | Kotlin 2.2, Spring Boot 3.3, Spring Data JPA |
| Base | PostgreSQL 16, migrations Flyway |
| Front | Angular 18 (composants standalone, signals) |
| Tests | JUnit 5, Testcontainers, Jasmine/Karma |
| Qualité | SonarQube (instance de l'UGA), JaCoCo |

## Démarrer

Avec Docker, tout d'un coup :

```bash
docker compose up --build
```

Le front répond sur http://localhost:4200, l'API sur http://localhost:8080 et sa doc Swagger sur http://localhost:8080/swagger-ui.html. Le profil `demo` charge un jeu de données (5 avions, 3 hangars, 4 pistes, 5 vols).

Pour développer, Java 21 et Node 22 :

```bash
make db          # Postgres seul, dans Docker
make backend     # API sur :8080 avec les données de démo
make frontend    # ng serve sur :4200, /api relayé vers :8080
```

## Règles métier

Les états suivent des machines à états explicites. Une transition interdite renvoie `409`.

| Ressource | Transitions possibles | Règles |
|---|---|---|
| Avion | DISPONIBLE ⇄ MAINTENANCE, DISPONIBLE ⇄ EN_VOL | passe EN_VOL au décollage de son vol et quitte alors son hangar |
| Hangar | DISPONIBLE ⇄ MAINTENANCE, DISPONIBLE ⇄ PLEIN | PLEIN est calculé à chaque entrée ou sortie d'avion ; maintenance seulement s'il est vide |
| Piste | LIBRE ⇄ MAINTENANCE, LIBRE ⇄ OCCUPEE | OCCUPEE dès qu'un vol actif l'utilise, LIBRE quand le vol se termine ou est annulé |
| Vol | PREVU → EN_VOL → TERMINE, PREVU → ANNULE | seul un vol ANNULE se supprime ; horaires et pistes modifiables tant qu'il est PREVU |

Le planning d'une piste garde 15 minutes de marge avant le départ et après l'arrivée de chaque vol.

## Architecture

Le backend suit une architecture hexagonale. Le domaine ne dépend ni de Spring ni de JPA : il se compile et se teste seul.

```
Backend/
├── rest-api/                 contrat HTTP : DTO + interfaces des endpoints (Swagger)
└── server/
    ├── domain/               modèle, états, règles, ports — Kotlin pur
    │   ├── model/            Avion, Hangar, Piste, Vol
    │   ├── state/            une classe par état (pattern State)
    │   ├── specification/    règles combinables (and / or / not)
    │   ├── event/            événements métier publiés par les cas d'usage
    │   ├── factory/          création des vols
    │   └── port/             interfaces in (cas d'usage) et out (dépôts)
    ├── application/          services transactionnels, commandes, réactions aux événements
    ├── adapter/web/          contrôleurs REST, erreurs au format RFC 9457
    ├── adapter/persistence/  entités JPA et adaptateurs des dépôts
    └── config/
frontend/src/app/
├── core/api/                 un service par ressource
├── core/http/                intercepteur : URL de base, timeout
├── core/demo/                backend en mémoire pour la démo statique
├── features/                 trafic, vols, flotte, hangars, pistes
└── shared/
```

### Patterns utilisés

Les noms renvoient au catalogue de [Refactoring.Guru](https://refactoring.guru/fr/design-patterns).

| Pattern | Où | Pourquoi |
|---|---|---|
| **State** | `domain/state/*State.kt` | Chaque état sait vers quels états il peut aller et ce qu'il autorise (`canFly`, `acceptsAvions`…). Plus de `when` éparpillés dans les services. |
| **Command** | `application/command/VolCommands.kt` | Décollage, atterrissage, annulation et affectation de piste sont des objets créés à chaque appel. L'ancienne version gardait les paramètres dans un singleton Spring, ce qui mélangeait les requêtes concurrentes. |
| **Observer** | `domain/event` + `application/event/DomainEventHandlers.kt` | Un vol qui décolle publie `VolDecolle` ; l'avion change d'état et le hangar recalcule son occupation sans que le service des vols les connaisse. |
| **Specification** (avec **Composite**) | `domain/specification` | Les règles de planning se combinent : `isActive and usesPiste(id) and overlaps(debut, fin)`. |
| **Factory Method** | `domain/factory/VolFactory.kt` | Un seul endroit crée un vol valide (avion disponible, codes normalisés). |
| **Adapter** | `adapter/persistence`, `config/AirportConfiguration.kt` | Le domaine parle à des ports ; JPA et l'`ApplicationEventPublisher` de Spring sont branchés derrière. |
| **Facade** | `frontend/src/app/core/api/airport-api.ts` | Les composants appellent `VolApi.changeStatut(...)` sans connaître les URL. |
| **Chain of Responsibility** | intercepteurs Angular | La démo répond avant l'intercepteur d'API, qui ajoute l'URL de base et le timeout. |

Refactorings appliqués sur la première version : *Replace Conditional with Polymorphism* (états), *Parameterize Method* (une seule commande d'affectation de piste au lieu de deux copies), *Extract Class* (dépôts mémoire des tests), *Move Method* (règles déplacées des services vers le modèle).

## API

Toutes les routes sont sous `/api`. Les erreurs sortent en `application/problem+json`.

| Méthode | Route | Effet |
|---|---|---|
| GET | `/avions?etat=` | flotte, filtrable |
| POST | `/avions` | ajoute un avion |
| PATCH | `/avions/{immat}/etat` | `{"etat": "MAINTENANCE"}` |
| PUT / DELETE | `/avions/{immat}/hangar/{id}` · `/avions/{immat}/hangar` | range / sort l'avion |
| GET | `/hangars/{id}/avions` | avions présents |
| PATCH | `/hangars/{id}/etat`, `/pistes/{id}/etat` | maintenance ou remise en service |
| GET | `/vols?statut=&page=&size=` | liste paginée (50 par défaut, 200 max) |
| PATCH | `/vols/{id}/statut` · `/vols/{id}/horaire` | cycle de vie, replanification |
| PUT / DELETE | `/vols/{id}/pistes/{decollage\|atterrissage}/{piste}` | affecte / libère une piste |
| GET | `/planning/pistes/{id}?debut=&fin=` · `/planning/pistes-disponibles` | planning, créneaux libres |
| GET | `/trafic` | compteurs, départs, arrivées, état des pistes |

La liste complète, avec les corps de requête, est dans Swagger.

## Tests

[![CI](https://github.com/MEDAMINEJAANANE21/airport-si/actions/workflows/ci.yml/badge.svg)](https://github.com/MEDAMINEJAANANE21/airport-si/actions/workflows/ci.yml)

```bash
./mvnw test              # tests unitaires du domaine et des services, sans Docker
./mvnw verify            # + tests d'intégration HTTP sur un vrai Postgres (Testcontainers)
cd frontend && npm run test:ci
```

Les tests unitaires utilisent des dépôts en mémoire et câblent les événements à la main, comme Spring le ferait : le cycle complet d'un vol (piste affectée, décollage, hangar libéré, atterrissage, piste rendue) tourne en quelques millisecondes. Les tests d'intégration partagent un seul conteneur Postgres pour toute la suite.

## Tenue en charge

- Filtres et comptages faits en SQL, avec des index sur les colonnes filtrées (`statut`, `hangar_id`, pistes des vols). La version précédente chargeait toutes les lignes puis filtrait en mémoire.
- Relations stockées en identifiants : pas de chargement en cascade ni de requêtes N+1.
- `/vols` paginé, taille plafonnée à 200.
- Commandes sans état partagé, donc sûres sous requêtes concurrentes.
- Pool de connexions réglable (`DATABASE_POOL_SIZE`), arrêt gracieux, sonde `/actuator/health/readiness` pour l'orchestrateur.

## Configuration

| Variable | Défaut |
|---|---|
| `DATABASE_URL` ou `DATABASE_HOST` / `DATABASE_PORT` / `DATABASE_NAME` | `localhost:5432/airport` |
| `DATABASE_USERNAME`, `DATABASE_PASSWORD` | `airport` |
| `SPRING_PROFILES_ACTIVE` | vide ; `demo` charge les données d'exemple |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:4200` |

Le front lit `config.json` au démarrage (`apiBaseUrl`, `timeoutMs`, `features.demoMode`) : la même build peut viser une autre API sans être recompilée.

## Déploiement

- **Render** : `render.yaml` décrit la base, l'API (Docker) et le front statique. *New → Blueprint* sur le dépôt, puis renseigner l'URL de l'API dans `frontend/public/config.json` et celle du front dans `CORS_ALLOWED_ORIGINS`.
- **Démo statique** : `npm run build:demo` produit un front qui embarque son propre backend en mémoire (`core/demo`). Le workflow `demo.yml` la publie sur GitHub Pages à chaque push sur `main`.

## SonarQube

Projet `fr.uga.miage.m1:pc_MARO` sur l'instance de l'UGA (VPN requis). Procédure de connexion : [docs/sonar.md](docs/sonar.md).

```bash
./mvnw verify sonar:sonar -Dsonar.token=<ton-token>
```

## Carte du code

`graphify-out/graph.html` est un graphe interactif du dépôt (modules, dépendances, communautés), généré avec [graphify](https://github.com/safishamsi/graphify). `GRAPH_REPORT.md` en donne le résumé.
