package fr.uga.miage.m1.domain

import fr.uga.miage.m1.domain.model.EtatVol
import fr.uga.miage.m1.domain.model.Vol
import fr.uga.miage.m1.domain.specification.VolSpecifications
import org.junit.jupiter.api.Test
import java.time.LocalDateTime
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class VolSpecificationsTest {

    private val depart = LocalDateTime.of(2026, 3, 1, 10, 0)
    private val vol = Vol(
        id = 1,
        origine = "GNB",
        destination = "CDG",
        heureDepart = depart,
        heureArrivee = depart.plusHours(1),
        avionId = "F-A",
        pisteDecollageId = "09L",
    )

    @Test
    fun `la marge de 15 minutes compte comme un conflit`() {
        val spec = VolSpecifications.overlaps(depart.plusMinutes(70), depart.plusMinutes(90))
        assertTrue(spec.isSatisfiedBy(vol))
    }

    @Test
    fun `apres la marge la piste est de nouveau libre`() {
        val spec = VolSpecifications.overlaps(depart.plusMinutes(76), depart.plusMinutes(90))
        assertFalse(spec.isSatisfiedBy(vol))
    }

    @Test
    fun `un vol annule ne bloque plus sa piste`() {
        val spec = VolSpecifications.conflictsWith("09L", depart, depart.plusMinutes(30))
        assertTrue(spec.isSatisfiedBy(vol))
        assertFalse(spec.isSatisfiedBy(vol.copy(statut = EtatVol.ANNULE)))
    }

    @Test
    fun `les specifications se combinent`() {
        val autrePiste = VolSpecifications.usesPiste("27R")
        assertTrue((autrePiste or VolSpecifications.isActive).isSatisfiedBy(vol))
        assertFalse((!VolSpecifications.isActive).isSatisfiedBy(vol))
    }
}
