# Graph Report - v2  (2026-12-06)

## Corpus Check
- Corpus is ~20,200 words - fits in a single context window. You may not need a graph.

## Summary
- 1137 nodes · 2787 edges · 121 communities (32 shown, 89 thin omitted)
- Extraction: 93% EXTRACTED · 7% INFERRED · 0% AMBIGUOUS · INFERRED: 184 edges (avg confidence: 0.82)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- JpaRepositories + 
- package
- PisteService + UseCases
- demo-store + demo-store.spec
- application
-  + RessourcesIT
- notice.service + format
- airport-api + models
- RepositoryAdapters + InMemoryRepositories
- docker-compose
- vols.component + airport-api
- Controllers + UseCases
- Etats + Vol
- DomainModelTest + Avion
- InMemoryRepositories + Repositories
- render
- DomainEventHandlers + DomainEvents
- demo-backend.interceptor + runtime-config
- DomainException + 
- Controllers + Endpoints
- VolCommands + VolService
- HangarService + Repositories
- Endpoints + Controllers
-  + Endpoints
- Dtos + 
- Endpoints + Controllers
- Endpoints + Controllers
- VolSpecificationsTest + VolSpecifications
-  + ApiExceptionHandler
- HangarAndPlanningTest + UseCases
- FlightLifecycleTest + 
- AirportConfiguration + 
- HangarState + Etats
- angular
- AvionService + 
- PlanningService + 
- VolState + LifecycleState
- angular
- avions.component + 
- pistes.component + 
- angular
- hangars.component + 
- angular
- airport-api + models
- angular
- Specification
- AirportApplication + 
- angular
- demo-store
- environment.demo
- pom
- pom
- pom

## God Nodes (most connected - your core abstractions)
1. `Vol` - 63 edges
2. `Avion` - 51 edges
3. `DemoStore` - 45 edges
4. `Hangar` - 44 edges
5. `EtatVol` - 41 edges
6. `Piste` - 41 edges
7. `Vol` - 31 edges
8. `EtatPiste` - 30 edges
9. `EtatAvion` - 29 edges
10. `BusinessRuleException` - 28 edges

## Surprising Connections (you probably didn't know these)
- `TestAirport` --calls--> `InMemoryAvionRepository`  [INFERRED]
  Backend/server/src/test/kotlin/fr/uga/miage/m1/support/TestAirport.kt → Backend/server/src/test/kotlin/fr/uga/miage/m1/support/InMemoryRepositories.kt
- `TestAirport` --calls--> `InMemoryHangarRepository`  [INFERRED]
  Backend/server/src/test/kotlin/fr/uga/miage/m1/support/TestAirport.kt → Backend/server/src/test/kotlin/fr/uga/miage/m1/support/InMemoryRepositories.kt
- `TestAirport` --calls--> `InMemoryPisteRepository`  [INFERRED]
  Backend/server/src/test/kotlin/fr/uga/miage/m1/support/TestAirport.kt → Backend/server/src/test/kotlin/fr/uga/miage/m1/support/InMemoryRepositories.kt
- `TestAirport` --calls--> `InMemoryVolRepository`  [INFERRED]
  Backend/server/src/test/kotlin/fr/uga/miage/m1/support/TestAirport.kt → Backend/server/src/test/kotlin/fr/uga/miage/m1/support/InMemoryRepositories.kt
- `TrafficController` --implements--> `TrafficEndpoints`  [EXTRACTED]
  Backend/server/src/main/kotlin/fr/uga/miage/m1/adapter/web/Controllers.kt → Backend/rest-api/src/main/kotlin/fr/uga/miage/m1/api/Endpoints.kt

## Import Cycles
- None detected.

## Communities (121 total, 89 thin omitted)

### Community 0 - "JpaRepositories + "
Cohesion: 0.07
Nodes (19): AvionEntity, HangarEntity, PisteEntity, VolEntity, toEntity(), JpaAvionRepository, JpaHangarRepository, JpaPisteRepository (+11 more)

### Community 1 - "package"
Cohesion: 0.05
Nodes (51): dependencies, @angular/animations@^18.0.0, @angular/common@^18.0.0, @angular/compiler@^18.0.0, @angular/core@^18.0.0, @angular/forms@^18.0.0, @angular/platform-browser@^18.0.0, @angular/platform-browser-dynamic@^18.0.0 (+43 more)

### Community 2 - "PisteService + UseCases"
Cohesion: 0.09
Nodes (12): PisteService, EtatPiste, LIBRE, MAINTENANCE, OCCUPEE, Piste, PisteUseCases, PisteState (+4 more)

### Community 3 - "demo-store + demo-store.spec"
Cohesion: 0.12
Nodes (5): Avion, checkTransition(), DemoError, DemoStore, pistes()

### Community 4 - "application"
Cohesion: 0.05
Nodes (41): on-profile, cors, name, activate, allowed-origins, hikari, password, url (+33 more)

### Community 5 - " + RessourcesIT"
Cohesion: 0.13
Nodes (4): AvionRequest, ApiIntegrationTest, RessourcesIT, VolsIT

### Community 6 - "notice.service + format"
Cohesion: 0.13
Nodes (18): errorMessage(), ETATS_MANUELS, TraficComponent, TRANSITIONS, dayTime, formatHeure(), time, toInputValue() (+10 more)

### Community 7 - "airport-api + models"
Cohesion: 0.11
Nodes (18): HangarApi, PisteApi, PlanningApi, TraficApi, EtatHangar, EtatPiste, Hangar, NouveauHangar (+10 more)

### Community 8 - "RepositoryAdapters + InMemoryRepositories"
Cohesion: 0.09
Nodes (7): AvionRepositoryAdapter, HangarRepositoryAdapter, PisteRepositoryAdapter, HangarRepository, PisteRepository, InMemoryAvionRepository, InMemoryHangarRepository

### Community 9 - "docker-compose"
Cohesion: 0.06
Nodes (32): build, depends_on, environment, ports, condition, environment, healthcheck, image (+24 more)

### Community 10 - "vols.component + airport-api"
Cohesion: 0.12
Nodes (7): VolApi, StatutVol, UsagePiste, Vol, Transition, VolsComponent, fromInputValue()

### Community 11 - "Controllers + UseCases"
Cohesion: 0.12
Nodes (8): HangarEndpoints, PlanningEndpoints, HangarController, PlanningController, TrafficController, HangarUseCases, PlanningUseCases, TrafficUseCases

### Community 12 - "Etats + Vol"
Cohesion: 0.15
Nodes (11): EtatVol, ANNULE, EN_VOL, PREVU, TERMINE, UsagePiste, ATTERRISSAGE, DECOLLAGE (+3 more)

### Community 13 - "DomainModelTest + Avion"
Cohesion: 0.15
Nodes (4): toDomain(), toDomain(), Avion, DomainModelTest

### Community 14 - "InMemoryRepositories + Repositories"
Cohesion: 0.12
Nodes (4): TrafficService, TrafficSnapshot, VolRepository, InMemoryVolRepository

### Community 15 - "render"
Cohesion: 0.08
Nodes (25): databases, databaseName, name, plan, user, fromDatabase, key, value (+17 more)

### Community 16 - "DomainEventHandlers + DomainEvents"
Cohesion: 0.24
Nodes (12): AvionStatusHandler, HangarOccupationHandler, PisteReleaseHandler, AvionEntreAuHangar, AvionSortiDuHangar, DomainEvent, DomainEventPublisher, VolAnnule (+4 more)

### Community 17 - "demo-backend.interceptor + runtime-config"
Cohesion: 0.11
Nodes (14): AppComponent, appConfig, routes, DEFAULT_CONFIG, RuntimeConfig, RuntimeConfigService, demoBackendInterceptor(), Handler (+6 more)

### Community 18 - "DomainException + "
Cohesion: 0.16
Nodes (5): BusinessRuleException, DomainException, InvalidDataException, InvalidTransitionException, ResourceAlreadyExistsException

### Community 19 - "Controllers + Endpoints"
Cohesion: 0.14
Nodes (4): HoraireRequest, VolEndpoints, VolController, VolUseCases

### Community 20 - "VolCommands + VolService"
Cohesion: 0.22
Nodes (5): Command, VolCommands, VolService, ResourceNotFoundException, VolFactory

### Community 22 - "Endpoints + Controllers"
Cohesion: 0.14
Nodes (4): AvionEndpoints, AvionController, parseOptionalEnum(), AvionUseCases

### Community 24 - "Dtos + "
Cohesion: 0.29
Nodes (10): AvionResponse, HangarRequest, HangarResponse, PageResponse, PisteRequest, PisteResponse, TrafficDashboardResponse, VolRequest (+2 more)

### Community 31 - "AirportConfiguration + "
Cohesion: 0.26
Nodes (3): AirportConfiguration, WebMvcConfigurer, CorsProperties

### Community 32 - "HangarState + Etats"
Cohesion: 0.21
Nodes (8): EtatHangar, DISPONIBLE, MAINTENANCE, PLEIN, HangarState, Disponible, Maintenance, Plein

### Community 33 - "angular"
Cohesion: 0.15
Nodes (12): prefix, projectType, root, schematics, sourceRoot, cli, analytics, newProjectRoot (+4 more)

### Community 36 - "VolState + LifecycleState"
Cohesion: 0.20
Nodes (6): LifecycleState, VolState, Annule, EnVol, Prevu, Termine

### Community 37 - "angular"
Cohesion: 0.25
Nodes (11): options, assets, browser, index, karmaConfig, outputPath, polyfills, scripts (+3 more)

### Community 41 - "angular"
Cohesion: 0.22
Nodes (9): serve, development, buildTarget, extractLicenses, optimization, sourceMap, builder, configurations (+1 more)

### Community 43 - "angular"
Cohesion: 0.25
Nodes (8): build, builder, configurations, defaultConfiguration, production, budgets, buildTarget, outputHashing

### Community 45 - "angular"
Cohesion: 0.29
Nodes (7): architect, extract-i18n, test, builder, options, buildTarget, builder

### Community 48 - "angular"
Cohesion: 0.40
Nodes (5): demo, baseHref, fileReplacements, optimization, outputHashing

## Knowledge Gaps
- **32 isolated node(s):** `fr.uga.miage.m1:backend`, `fr.uga.miage.m1:rest-api`, `fr.uga.miage.m1:server`, `DISPONIBLE`, `MAINTENANCE` (+27 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 264 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **89 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Vol` connect `Etats + Vol` to `JpaRepositories + `, `PlanningService + `, `VolState + LifecycleState`, `RepositoryAdapters + InMemoryRepositories`, `Controllers + UseCases`, `DomainModelTest + Avion`, `InMemoryRepositories + Repositories`, `DomainEventHandlers + DomainEvents`, `DomainException + `, `Controllers + Endpoints`, `VolCommands + VolService`, ` + Endpoints`, `Dtos + `, `VolSpecificationsTest + VolSpecifications`?**
  _High betweenness centrality (0.040) - this node is a cross-community bridge._
- **What connects `fr.uga.miage.m1:backend`, `fr.uga.miage.m1:rest-api`, `fr.uga.miage.m1:server` to the rest of the system?**
  _32 weakly-connected nodes found - possible missing edges._
- **Should `JpaRepositories + ` be split into smaller, more focused modules?**
  _Cohesion score 0.06779661016949153 - nodes in this community are weakly interconnected._
- **Why does `Piste` connect `PisteService + UseCases` to `PlanningService + `, `RepositoryAdapters + InMemoryRepositories`, `Controllers + UseCases`, `Etats + Vol`, `DomainModelTest + Avion`, `DomainException + `, `Dtos + `, `HangarAndPlanningTest + UseCases`, `FlightLifecycleTest + `?**
  _High betweenness centrality (0.028) - this node is a cross-community bridge._
- **Should `package` be split into smaller, more focused modules?**
  _Cohesion score 0.05128205128205128 - nodes in this community are weakly interconnected._
- **Why does `Avion` connect `DomainModelTest + Avion` to `JpaRepositories + `, `AvionService + `, `RepositoryAdapters + InMemoryRepositories`, `Controllers + UseCases`, `Etats + Vol`, `DomainException + `, `HangarService + Repositories`, `Endpoints + Controllers`, `Dtos + `, `Endpoints + Controllers`, `HangarAndPlanningTest + UseCases`, `FlightLifecycleTest + `?**
  _High betweenness centrality (0.024) - this node is a cross-community bridge._
- **Should `PisteService + UseCases` be split into smaller, more focused modules?**
  _Cohesion score 0.08695652173913043 - nodes in this community are weakly interconnected._