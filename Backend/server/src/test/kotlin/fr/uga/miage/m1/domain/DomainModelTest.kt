package fr.uga.miage.m1.domain

import fr.uga.miage.m1.domain.exception.BusinessRuleException
import fr.uga.miage.m1.domain.exception.InvalidDataException
import fr.uga.miage.m1.domain.exception.InvalidTransitionException
import fr.uga.miage.m1.domain.model.Avion
import fr.uga.miage.m1.domain.model.EtatAvion
import fr.uga.miage.m1.domain.model.EtatHangar
import fr.uga.miage.m1.domain.model.EtatPiste
import fr.uga.miage.m1.domain.model.EtatVol
import fr.uga.miage.m1.domain.model.Hangar
import fr.uga.miage.m1.domain.model.Piste
import fr.uga.miage.m1.domain.model.UsagePiste
import fr.uga.miage.m1.domain.model.Vol
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.time.LocalDateTime
import kotlin.test.assertEquals
import kotlin.test.assertNull

class DomainModelTest {

    private val t0 = LocalDateTime.of(2026, 3, 1, 10, 0)

    private fun vol(statut: EtatVol = EtatVol.PREVU) =
        Vol(id = 1, origine = "GNB", destination = "CDG", heureDepart = t0, heureArrivee = t0.plusHours(1), avionId = "F-A", statut = statut)

    @Test
    fun `un avion disponible peut partir en maintenance puis revenir`() {
        val avion = Avion("F-A", "A320", 180)
        val retour = avion.changeEtat(EtatAvion.MAINTENANCE).changeEtat(EtatAvion.DISPONIBLE)
        assertEquals(EtatAvion.DISPONIBLE, retour.etat)
    }

    @Test
    fun `un avion en maintenance ne peut pas decoller`() {
        val avion = Avion("F-A", "A320", 180, EtatAvion.MAINTENANCE)
        assertThrows<InvalidTransitionException> { avion.changeEtat(EtatAvion.EN_VOL) }
    }

    @Test
    fun `redemander le meme etat ne change rien`() {
        val avion = Avion("F-A", "A320", 180, EtatAvion.MAINTENANCE)
        assertEquals(avion, avion.changeEtat(EtatAvion.MAINTENANCE))
    }

    @Test
    fun `un avion en vol ne rentre pas au hangar`() {
        val avion = Avion("F-A", "A320", 180, EtatAvion.EN_VOL)
        assertThrows<BusinessRuleException> { avion.parkIn("H1") }
    }

    @Test
    fun `une capacite negative est refusee`() {
        assertThrows<InvalidDataException> { Avion("F-A", "A320", 0) }
        assertThrows<InvalidDataException> { Hangar("H1", -2) }
    }

    @Test
    fun `PLEIN ne se force pas a la main`() {
        assertThrows<InvalidTransitionException> { Hangar("H1", 2).changeEtat(EtatHangar.PLEIN, occupation = 0) }
    }

    @Test
    fun `un hangar non vide ne passe pas en maintenance`() {
        assertThrows<BusinessRuleException> { Hangar("H1", 2).changeEtat(EtatHangar.MAINTENANCE, occupation = 1) }
    }

    @Test
    fun `le hangar suit son taux d'occupation sauf en maintenance`() {
        val hangar = Hangar("H1", 2)
        assertEquals(EtatHangar.PLEIN, hangar.refreshOccupation(2).etat)
        assertEquals(EtatHangar.DISPONIBLE, hangar.refreshOccupation(2).refreshOccupation(1).etat)
        val maintenance = hangar.copy(etat = EtatHangar.MAINTENANCE)
        assertEquals(EtatHangar.MAINTENANCE, maintenance.refreshOccupation(0).etat)
    }

    @Test
    fun `un hangar en maintenance refuse les avions`() {
        val hangar = Hangar("H1", 5, EtatHangar.MAINTENANCE)
        assertThrows<BusinessRuleException> { hangar.checkCanAccept(occupation = 0) }
    }

    @Test
    fun `une piste occupee se libere mais ne part pas en maintenance directement`() {
        val piste = Piste("09L", 3000).occupy()
        assertEquals(EtatPiste.OCCUPEE, piste.etat)
        assertThrows<InvalidTransitionException> { piste.changeEtat(EtatPiste.MAINTENANCE) }
        assertEquals(EtatPiste.LIBRE, piste.release().etat)
    }

    @Test
    fun `une piste en maintenance ne peut pas etre affectee`() {
        assertThrows<BusinessRuleException> { Piste("09L", 3000, EtatPiste.MAINTENANCE).occupy() }
    }

    @Test
    fun `cycle de vie complet d'un vol`() {
        val termine = vol().changeStatut(EtatVol.EN_VOL).changeStatut(EtatVol.TERMINE)
        assertEquals(EtatVol.TERMINE, termine.statut)
        assertThrows<InvalidTransitionException> { termine.changeStatut(EtatVol.ANNULE) }
    }

    @Test
    fun `un vol en l'air ne peut plus etre annule ni replanifie`() {
        val enVol = vol(EtatVol.EN_VOL)
        assertThrows<InvalidTransitionException> { enVol.changeStatut(EtatVol.ANNULE) }
        assertThrows<BusinessRuleException> { enVol.reschedule(t0, t0.plusHours(2)) }
    }

    @Test
    fun `un vol doit partir avant d'arriver`() {
        assertThrows<InvalidDataException> {
            Vol(origine = "GNB", destination = "CDG", heureDepart = t0, heureArrivee = t0, avionId = "F-A")
        }
    }

    @Test
    fun `affecter puis liberer une piste`() {
        val avecPiste = vol().assignPiste(UsagePiste.DECOLLAGE, "09L")
        assertEquals(setOf("09L"), avecPiste.pistes)
        assertNull(avecPiste.releasePiste(UsagePiste.DECOLLAGE).pisteDecollageId)
    }
}
