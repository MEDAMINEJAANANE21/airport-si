package fr.uga.miage.m1.application

import fr.uga.miage.m1.domain.exception.BusinessRuleException
import fr.uga.miage.m1.domain.exception.ResourceNotFoundException
import fr.uga.miage.m1.domain.model.Avion
import fr.uga.miage.m1.domain.model.EtatAvion
import fr.uga.miage.m1.domain.model.EtatHangar
import fr.uga.miage.m1.domain.model.EtatPiste
import fr.uga.miage.m1.domain.model.EtatVol
import fr.uga.miage.m1.domain.model.Hangar
import fr.uga.miage.m1.domain.model.Piste
import fr.uga.miage.m1.domain.model.UsagePiste
import fr.uga.miage.m1.domain.port.`in`.NouveauVol
import fr.uga.miage.m1.domain.port.out.PageRequest
import fr.uga.miage.m1.support.TestAirport
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.time.LocalDateTime
import kotlin.test.assertEquals
import kotlin.test.assertNull

class FlightLifecycleTest {

    private lateinit var airport: TestAirport
    private val depart = LocalDateTime.of(2026, 3, 1, 10, 0)

    @BeforeEach
    fun setUp() {
        airport = TestAirport()
        airport.hangarService.create(Hangar("H1", 1))
        airport.avionService.create(Avion("F-GKXA", "A320", 180))
        airport.avionService.parkIn("F-GKXA", "H1")
        airport.pisteService.create(Piste("09L", 3200))
        airport.pisteService.create(Piste("27R", 2700))
    }

    private fun createVol() = airport.volService.create(
        NouveauVol("gnb", "cdg", depart, depart.plusHours(1), "F-GKXA"),
    ).requireId()

    @Test
    fun `un vol cree est PREVU et normalise ses codes`() {
        val vol = airport.volService.get(createVol())
        assertEquals(EtatVol.PREVU, vol.statut)
        assertEquals("GNB", vol.origine)
    }

    @Test
    fun `affecter une piste l'occupe`() {
        val id = createVol()
        airport.volService.assignPiste(id, UsagePiste.DECOLLAGE, "09L")
        assertEquals(EtatPiste.OCCUPEE, airport.pistes.findById("09L")!!.etat)
    }

    @Test
    fun `une piste occupee refuse un second vol`() {
        val premier = createVol()
        airport.volService.assignPiste(premier, UsagePiste.DECOLLAGE, "09L")
        airport.avionService.create(Avion("F-HBNC", "A321", 220))
        val second = airport.volService.create(NouveauVol("GNB", "NCE", depart, depart.plusHours(1), "F-HBNC"))
        assertThrows<BusinessRuleException> {
            airport.volService.assignPiste(second.requireId(), UsagePiste.DECOLLAGE, "09L")
        }
    }

    @Test
    fun `changer de piste libere l'ancienne`() {
        val id = createVol()
        airport.volService.assignPiste(id, UsagePiste.DECOLLAGE, "09L")
        airport.volService.assignPiste(id, UsagePiste.DECOLLAGE, "27R")
        assertEquals(EtatPiste.LIBRE, airport.pistes.findById("09L")!!.etat)
        assertEquals(EtatPiste.OCCUPEE, airport.pistes.findById("27R")!!.etat)
    }

    @Test
    fun `le decollage met l'avion en vol et libere sa place au hangar`() {
        val id = createVol()
        assertEquals(EtatHangar.PLEIN, airport.hangars.findById("H1")!!.etat)

        airport.volService.changeStatut(id, EtatVol.EN_VOL)

        val avion = airport.avions.findById("F-GKXA")!!
        assertEquals(EtatAvion.EN_VOL, avion.etat)
        assertNull(avion.hangarId)
        assertEquals(EtatHangar.DISPONIBLE, airport.hangars.findById("H1")!!.etat)
    }

    @Test
    fun `l'atterrissage rend l'avion disponible et libere les pistes`() {
        val id = createVol()
        airport.volService.assignPiste(id, UsagePiste.DECOLLAGE, "09L")
        airport.volService.assignPiste(id, UsagePiste.ATTERRISSAGE, "27R")
        airport.volService.changeStatut(id, EtatVol.EN_VOL)

        airport.volService.changeStatut(id, EtatVol.TERMINE)

        assertEquals(EtatAvion.DISPONIBLE, airport.avions.findById("F-GKXA")!!.etat)
        assertEquals(EtatPiste.LIBRE, airport.pistes.findById("09L")!!.etat)
        assertEquals(EtatPiste.LIBRE, airport.pistes.findById("27R")!!.etat)
    }

    @Test
    fun `annuler un vol libere sa piste puis autorise sa suppression`() {
        val id = createVol()
        airport.volService.assignPiste(id, UsagePiste.DECOLLAGE, "09L")

        airport.volService.changeStatut(id, EtatVol.ANNULE)
        airport.volService.delete(id)

        assertEquals(EtatPiste.LIBRE, airport.pistes.findById("09L")!!.etat)
        assertThrows<ResourceNotFoundException> { airport.volService.get(id) }
    }

    @Test
    fun `seul un vol annule peut etre supprime`() {
        val id = createVol()
        assertThrows<BusinessRuleException> { airport.volService.delete(id) }
    }

    @Test
    fun `un avion en maintenance ne peut pas assurer un vol`() {
        airport.avionService.changeEtat("F-GKXA", EtatAvion.MAINTENANCE)
        assertThrows<BusinessRuleException> { createVol() }
    }

    @Test
    fun `la liste des vols est paginee`() {
        repeat(3) { createVol() }
        val page = airport.volService.list(null, PageRequest(page = 1, size = 2))
        assertEquals(1, page.content.size)
        assertEquals(3L, page.totalElements)
    }
}
