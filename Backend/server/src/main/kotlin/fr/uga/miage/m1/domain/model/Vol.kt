package fr.uga.miage.m1.domain.model

import fr.uga.miage.m1.domain.exception.BusinessRuleException
import fr.uga.miage.m1.domain.exception.InvalidDataException
import fr.uga.miage.m1.domain.state.VolState
import java.time.LocalDateTime

data class Vol(
    val id: Long? = null,
    val origine: String,
    val destination: String,
    val heureDepart: LocalDateTime,
    val heureArrivee: LocalDateTime,
    val avionId: String,
    val statut: EtatVol = EtatVol.PREVU,
    val pisteDecollageId: String? = null,
    val pisteAtterrissageId: String? = null,
) {
    init {
        if (origine.isBlank() || destination.isBlank()) {
            throw InvalidDataException("L'origine et la destination sont obligatoires")
        }
        if (origine.equals(destination, ignoreCase = true)) {
            throw InvalidDataException("L'origine et la destination doivent être différentes")
        }
        if (!heureDepart.isBefore(heureArrivee)) {
            throw InvalidDataException("L'heure de départ doit précéder l'heure d'arrivée")
        }
    }

    private val state: VolState get() = VolState.of(statut)

    val isActive: Boolean get() = state.isActive

    val pistes: Set<String> get() = setOfNotNull(pisteDecollageId, pisteAtterrissageId)

    fun requireId(): Long = id ?: error("Vol non persisté")

    fun changeStatut(target: EtatVol): Vol = copy(statut = state.transitionTo(target))

    fun reschedule(depart: LocalDateTime, arrivee: LocalDateTime): Vol {
        checkEditable()
        return copy(heureDepart = depart, heureArrivee = arrivee)
    }

    fun pisteFor(usage: UsagePiste): String? = when (usage) {
        UsagePiste.DECOLLAGE -> pisteDecollageId
        UsagePiste.ATTERRISSAGE -> pisteAtterrissageId
    }

    fun assignPiste(usage: UsagePiste, pisteId: String): Vol {
        checkEditable()
        return when (usage) {
            UsagePiste.DECOLLAGE -> copy(pisteDecollageId = pisteId)
            UsagePiste.ATTERRISSAGE -> copy(pisteAtterrissageId = pisteId)
        }
    }

    fun releasePiste(usage: UsagePiste): Vol = when (usage) {
        UsagePiste.DECOLLAGE -> copy(pisteDecollageId = null)
        UsagePiste.ATTERRISSAGE -> copy(pisteAtterrissageId = null)
    }

    private fun checkEditable() {
        if (!state.canBeEdited) throw BusinessRuleException("Le vol $id est $statut, il n'est plus modifiable")
    }
}
