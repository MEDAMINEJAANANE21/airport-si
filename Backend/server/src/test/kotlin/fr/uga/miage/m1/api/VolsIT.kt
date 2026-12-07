package fr.uga.miage.m1.api

import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.time.LocalDateTime

class VolsIT : ApiIntegrationTest() {

    private val depart = LocalDateTime.of(2026, 3, 1, 10, 0)

    @BeforeEach
    fun setUp() {
        post("/api/hangars", HangarRequest("H1", 2)).expectStatus().isCreated
        post("/api/avions", AvionRequest("F-GKXA", "Airbus A320", 180)).expectStatus().isCreated
        put("/api/avions/F-GKXA/hangar/H1").expectStatus().isOk
        post("/api/pistes", PisteRequest("09L", 3200)).expectStatus().isCreated
        post("/api/pistes", PisteRequest("27R", 2700)).expectStatus().isCreated
    }

    private fun createVol(): Long = post(
        "/api/vols",
        VolRequest("GNB", "CDG", depart, depart.plusHours(1), "F-GKXA"),
    ).expectStatus().isCreated
        .expectBody(VolResponse::class.java).returnResult().responseBody!!.id

    @Test
    fun `cycle complet d'un vol avec ses pistes`() {
        val id = createVol()

        put("/api/vols/$id/pistes/decollage/09L").expectStatus().isOk
            .expectBody().jsonPath("$.pisteDecollageId").isEqualTo("09L")
        put("/api/vols/$id/pistes/atterrissage/27R").expectStatus().isOk
        get("/api/pistes/09L").expectBody().jsonPath("$.etat").isEqualTo("OCCUPEE")

        patchEtat("/api/vols/$id/statut", "EN_VOL").expectStatus().isOk
        get("/api/avions/F-GKXA").expectBody()
            .jsonPath("$.etat").isEqualTo("EN_VOL")
            .jsonPath("$.hangarId").doesNotExist()

        patchEtat("/api/vols/$id/statut", "TERMINE").expectStatus().isOk
        get("/api/avions/F-GKXA").expectBody().jsonPath("$.etat").isEqualTo("DISPONIBLE")
        get("/api/pistes/09L").expectBody().jsonPath("$.etat").isEqualTo("LIBRE")
        get("/api/pistes/27R").expectBody().jsonPath("$.etat").isEqualTo("LIBRE")
    }

    @Test
    fun `un vol termine ne revient pas en arriere`() {
        val id = createVol()
        patchEtat("/api/vols/$id/statut", "EN_VOL").expectStatus().isOk
        patchEtat("/api/vols/$id/statut", "TERMINE").expectStatus().isOk
        patchEtat("/api/vols/$id/statut", "PREVU").expectStatus().isEqualTo(409)
    }

    @Test
    fun `horaires incoherents refuses`() {
        post("/api/vols", VolRequest("GNB", "CDG", depart, depart.minusHours(1), "F-GKXA"))
            .expectStatus().isBadRequest
    }

    @Test
    fun `liste paginee et filtree par statut`() {
        repeat(3) { createVol() }
        get("/api/vols?statut=PREVU&page=0&size=2").expectStatus().isOk.expectBody()
            .jsonPath("$.content.length()").isEqualTo(2)
            .jsonPath("$.totalElements").isEqualTo(3)
        get("/api/vols?size=1000").expectStatus().isBadRequest
    }

    @Test
    fun `suppression reservee aux vols annules`() {
        val id = createVol()
        delete("/api/vols/$id").expectStatus().isEqualTo(409)
        patchEtat("/api/vols/$id/statut", "ANNULE").expectStatus().isOk
        delete("/api/vols/$id").expectStatus().isNoContent
    }

    @Test
    fun `planning et tableau de bord`() {
        val id = createVol()
        put("/api/vols/$id/pistes/decollage/09L").expectStatus().isOk

        get("/api/planning/pistes/09L").expectBody().jsonPath("$[0].id").isEqualTo(id.toInt())
        get("/api/planning/pistes-disponibles?debut=${depart}&fin=${depart.plusMinutes(30)}")
            .expectBody().json("[\"27R\"]")
        get("/api/planning/pistes/09L/disponibilite?debut=${depart}&fin=${depart.plusMinutes(30)}")
            .expectBody(Boolean::class.java).isEqualTo(false)

        get("/api/trafic").expectStatus().isOk.expectBody()
            .jsonPath("$.volsParStatut.PREVU").isEqualTo(1)
            .jsonPath("$.pistesParEtat.OCCUPEE[0]").isEqualTo("09L")
            .jsonPath("$.departs.length()").isEqualTo(1)
    }
}
