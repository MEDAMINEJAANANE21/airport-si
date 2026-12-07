package fr.uga.miage.m1.domain.specification

import fr.uga.miage.m1.domain.model.Vol
import java.time.Duration
import java.time.LocalDateTime

object VolSpecifications {

    val SEPARATION: Duration = Duration.ofMinutes(15)

    val isActive = Specification<Vol> { it.isActive }

    fun usesPiste(pisteId: String) = Specification<Vol> { pisteId in it.pistes }

    // Deux vols sur la même piste doivent garder SEPARATION de marge avant et après.
    fun overlaps(debut: LocalDateTime, fin: LocalDateTime, separation: Duration = SEPARATION) =
        Specification<Vol> {
            it.heureDepart.minus(separation).isBefore(fin) && it.heureArrivee.plus(separation).isAfter(debut)
        }

    fun conflictsWith(pisteId: String, debut: LocalDateTime, fin: LocalDateTime) =
        isActive and usesPiste(pisteId) and overlaps(debut, fin)
}
