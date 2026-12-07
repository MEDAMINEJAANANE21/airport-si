package fr.uga.miage.m1.api

import org.junit.jupiter.api.Test

class RessourcesIT : ApiIntegrationTest() {

    @Test
    fun `creer puis lire un avion`() {
        post("/api/avions", AvionRequest("f-gkxa", "Airbus A320", 180))
            .expectStatus().isCreated
            .expectBody()
            .jsonPath("$.immatriculation").isEqualTo("F-GKXA")
            .jsonPath("$.etat").isEqualTo("DISPONIBLE")

        get("/api/avions/F-GKXA").expectStatus().isOk
        get("/api/avions?etat=disponible").expectStatus().isOk.expectBody().jsonPath("$.length()").isEqualTo(1)
    }

    @Test
    fun `une liste vide renvoie 200 et un tableau vide`() {
        get("/api/avions").expectStatus().isOk.expectBody().json("[]")
        get("/api/hangars?etat=PLEIN").expectStatus().isOk.expectBody().json("[]")
    }

    @Test
    fun `les erreurs suivent le format problem+json`() {
        get("/api/avions/INCONNU")
            .expectStatus().isNotFound
            .expectHeader().contentType("application/problem+json")
            .expectBody().jsonPath("$.detail").isEqualTo("Avion INCONNU introuvable")
    }

    @Test
    fun `validation des donnees en entree`() {
        post("/api/avions", AvionRequest("", "A320", 0)).expectStatus().isBadRequest
        get("/api/avions?etat=VOLANT").expectStatus().isBadRequest
    }

    @Test
    fun `doublon refuse avec 409`() {
        post("/api/pistes", PisteRequest("09L", 3200)).expectStatus().isCreated
        post("/api/pistes", PisteRequest("09L", 3200)).expectStatus().isEqualTo(409)
    }

    @Test
    fun `ranger un avion remplit le hangar`() {
        post("/api/hangars", HangarRequest("H1", 1)).expectStatus().isCreated
        post("/api/avions", AvionRequest("F-A", "A320", 180)).expectStatus().isCreated

        put("/api/avions/F-A/hangar/H1").expectStatus().isOk.expectBody().jsonPath("$.hangarId").isEqualTo("H1")

        get("/api/hangars/H1").expectBody().jsonPath("$.etat").isEqualTo("PLEIN")
        get("/api/hangars/H1/avions").expectBody().jsonPath("$[0].immatriculation").isEqualTo("F-A")

        delete("/api/avions/F-A/hangar").expectStatus().isOk
        get("/api/hangars/H1").expectBody().jsonPath("$.etat").isEqualTo("DISPONIBLE")
    }

    @Test
    fun `un hangar en maintenance refuse les avions`() {
        post("/api/hangars", HangarRequest("H1", 3)).expectStatus().isCreated
        post("/api/avions", AvionRequest("F-A", "A320", 180)).expectStatus().isCreated
        patchEtat("/api/hangars/H1/etat", "MAINTENANCE").expectStatus().isOk

        put("/api/avions/F-A/hangar/H1").expectStatus().isEqualTo(409)
    }

    @Test
    fun `transitions d'etat interdites renvoient 409`() {
        post("/api/avions", AvionRequest("F-A", "A320", 180)).expectStatus().isCreated
        patchEtat("/api/avions/F-A/etat", "MAINTENANCE").expectStatus().isOk
        patchEtat("/api/avions/F-A/etat", "EN_VOL").expectStatus().isEqualTo(409)

        post("/api/pistes", PisteRequest("09L", 3200)).expectStatus().isCreated
        patchEtat("/api/pistes/09L/etat", "OCCUPEE").expectStatus().isEqualTo(409)
    }

    @Test
    fun `supprimer des ressources`() {
        post("/api/hangars", HangarRequest("H1", 3)).expectStatus().isCreated
        delete("/api/hangars/H1").expectStatus().isNoContent
        delete("/api/hangars/H1").expectStatus().isNotFound
    }
}
