.PHONY: up down db backend frontend test verify clean

up:            ## Lance base + API + front avec Docker
	docker compose up --build

down:
	docker compose down

db:            ## Lance seulement Postgres (pour développer l'API en local)
	docker compose up -d database

backend: db    ## API en local avec les données de démo
	SPRING_PROFILES_ACTIVE=demo ./mvnw -pl Backend/server -am spring-boot:run

frontend:
	cd frontend && npm start

test:          ## Tests unitaires (rapides, sans Docker)
	./mvnw -pl Backend/server -am test

verify:        ## Tests unitaires + intégration (Docker requis pour Testcontainers)
	./mvnw verify
	cd frontend && npm test -- --watch=false --browsers=ChromeHeadless

clean:
	./mvnw clean
	rm -rf frontend/dist frontend/node_modules
