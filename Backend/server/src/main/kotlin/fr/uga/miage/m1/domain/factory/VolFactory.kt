package fr.uga.miage.m1.domain.factory

import fr.uga.miage.m1.domain.exception.BusinessRuleException
import fr.uga.miage.m1.domain.model.Avion
import fr.uga.miage.m1.domain.model.Vol
import java.time.LocalDateTime

class VolFactory {

    fun createPrevu(
        origine: String,
        destination: String,
        heureDepart: LocalDateTime,
        heureArrivee: LocalDateTime,
        avion: Avion,
    ): Vol {
        if (!avion.canFly) {
            throw BusinessRuleException("L'avion ${avion.immatriculation} n'est pas disponible (${avion.etat})")
        }
        return Vol(
            origine = origine.trim().uppercase(),
            destination = destination.trim().uppercase(),
            heureDepart = heureDepart,
            heureArrivee = heureArrivee,
            avionId = avion.immatriculation,
        )
    }
}
