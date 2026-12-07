package fr.uga.miage.m1.application

import fr.uga.miage.m1.domain.exception.BusinessRuleException
import fr.uga.miage.m1.domain.exception.ResourceAlreadyExistsException
import fr.uga.miage.m1.domain.model.Avion
import fr.uga.miage.m1.domain.model.EtatAvion
import fr.uga.miage.m1.domain.model.EtatHangar
import fr.uga.miage.m1.domain.model.EtatPiste
import fr.uga.miage.m1.domain.model.EtatVol
import fr.uga.miage.m1.domain.model.Hangar
import fr.uga.miage.m1.domain.model.Piste
import fr.uga.miage.m1.domain.model.UsagePiste
import fr.uga.miage.m1.domain.port.`in`.NouveauVol
import fr.uga.miage.m1.support.TestAirport
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.time.LocalDateTime
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class HangarAndPlanningTest {

    private val airport = TestAirport()
    private val depart = LocalDateTime.of(2026, 3, 1, 10, 0)

    private fun avion(immatriculation: String) = airport.avionService.create(Avion(immatriculation, "A320", 180))

    @Test
    fun `le hangar passe PLEIN au dernier avion puis se libere`() {
        airport.hangarService.create(Hangar("H1", 2))
        avion("F-A")
        avion("F-B")

        airport.avionService.parkIn("F-A", "H1")
        airport.avionService.parkIn("F-B", "H1")
        assertEquals(EtatHangar.PLEIN, airport.hangarService.get("H1").etat)

        airport.avionService.leaveHangar("F-A")
        assertEquals(EtatHangar.DISPONIBLE, airport.hangarService.get("H1").etat)
    }

    @Test
    fun `un hangar plein refuse un avion de plus`() {
        airport.hangarService.create(Hangar("H1", 1))
        avion("F-A")
        avion("F-B")
        airport.avionService.parkIn("F-A", "H1")
        assertThrows<BusinessRuleException> { airport.avionService.parkIn("F-B", "H1") }
    }

    @Test
    fun `changer de hangar met a jour les deux hangars`() {
        airport.hangarService.create(Hangar("H1", 1))
        airport.hangarService.create(Hangar("H2", 1))
        avion("F-A")
        airport.avionService.parkIn("F-A", "H1")

        airport.avionService.parkIn("F-A", "H2")

        assertEquals(EtatHangar.DISPONIBLE, airport.hangarService.get("H1").etat)
        assertEquals(EtatHangar.PLEIN, airport.hangarService.get("H2").etat)
        assertEquals(listOf("F-A"), airport.hangarService.avionsIn("H2").map { it.immatriculation })
    }

    @Test
    fun `supprimer un avion range libere le hangar`() {
        airport.hangarService.create(Hangar("H1", 1))
        avion("F-A")
        airport.avionService.parkIn("F-A", "H1")

        airport.avionService.delete("F-A")

        assertEquals(EtatHangar.DISPONIBLE, airport.hangarService.get("H1").etat)
    }

    @Test
    fun `un avion qui a vole garde son historique`() {
        avion("F-A")
        airport.volService.create(NouveauVol("GNB", "CDG", depart, depart.plusHours(1), "F-A"))
        assertThrows<BusinessRuleException> { airport.avionService.delete("F-A") }
    }

    @Test
    fun `doublon refuse`() {
        avion("F-A")
        assertThrows<ResourceAlreadyExistsException> { avion("F-A") }
    }

    @Test
    fun `un hangar occupe ne se supprime pas`() {
        airport.hangarService.create(Hangar("H1", 2))
        avion("F-A")
        airport.avionService.parkIn("F-A", "H1")
        assertThrows<BusinessRuleException> { airport.hangarService.delete("H1") }
    }

    @Test
    fun `planning et disponibilite des pistes`() {
        airport.pisteService.create(Piste("09L", 3200))
        airport.pisteService.create(Piste("27R", 2700))
        airport.pisteService.create(Piste("32", 1800))
        airport.pisteService.changeEtat("32", EtatPiste.MAINTENANCE)
        avion("F-A")
        val vol = airport.volService.create(NouveauVol("GNB", "CDG", depart, depart.plusHours(1), "F-A"))
        airport.volService.assignPiste(vol.requireId(), UsagePiste.DECOLLAGE, "09L")

        assertEquals(listOf(vol.requireId()), airport.planningService.planning("09L").map { it.id })
        assertFalse(airport.planningService.isAvailable("09L", depart, depart.plusMinutes(30)))
        assertTrue(airport.planningService.isAvailable("27R", depart, depart.plusMinutes(30)))
        assertEquals(listOf("27R"), airport.planningService.availablePistes(depart, depart.plusMinutes(30)))
    }

    @Test
    fun `une piste utilisee par un vol actif ne se supprime pas`() {
        airport.pisteService.create(Piste("09L", 3200))
        avion("F-A")
        val vol = airport.volService.create(NouveauVol("GNB", "CDG", depart, depart.plusHours(1), "F-A"))
        airport.volService.assignPiste(vol.requireId(), UsagePiste.DECOLLAGE, "09L")
        assertThrows<BusinessRuleException> { airport.pisteService.delete("09L") }
    }

    @Test
    fun `le tableau de bord compte les vols et range les pistes`() {
        airport.pisteService.create(Piste("09L", 3200))
        avion("F-A")
        val vol = airport.volService.create(NouveauVol("GNB", "CDG", depart, depart.plusHours(1), "F-A"))
        airport.volService.assignPiste(vol.requireId(), UsagePiste.DECOLLAGE, "09L")
        airport.volService.changeStatut(vol.requireId(), EtatVol.EN_VOL)

        val snapshot = airport.trafficService.snapshot()

        assertEquals(1L, snapshot.volsParStatut[EtatVol.EN_VOL])
        assertEquals(listOf("09L"), snapshot.pistesParEtat[EtatPiste.OCCUPEE])
        assertEquals(1, snapshot.departs.size)
        assertEquals(EtatAvion.EN_VOL, airport.avionService.get("F-A").etat)
    }
}
