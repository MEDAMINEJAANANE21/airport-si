package fr.uga.miage.m1.domain.model

import fr.uga.miage.m1.domain.exception.BusinessRuleException
import fr.uga.miage.m1.domain.exception.InvalidDataException
import fr.uga.miage.m1.domain.exception.InvalidTransitionException
import fr.uga.miage.m1.domain.state.HangarState

data class Hangar(
    val identifier: String,
    val capacite: Int,
    val etat: EtatHangar = EtatHangar.DISPONIBLE,
) {
    init {
        if (identifier.isBlank()) throw InvalidDataException("L'identifiant du hangar est obligatoire")
        if (capacite <= 0) throw InvalidDataException("La capacité doit être positive")
    }

    private val state: HangarState get() = HangarState.of(etat)

    fun checkCanAccept(occupation: Int) {
        if (etat == EtatHangar.MAINTENANCE) {
            throw BusinessRuleException("Le hangar $identifier est en maintenance")
        }
        if (!state.acceptsAvions || occupation >= capacite) {
            throw BusinessRuleException("Le hangar $identifier est plein ($occupation/$capacite)")
        }
    }

    // PLEIN est calculé à partir de l'occupation : on refuse qu'un client le force à la main.
    fun changeEtat(target: EtatHangar, occupation: Int): Hangar {
        if (target == EtatHangar.PLEIN && etat != EtatHangar.PLEIN) {
            throw InvalidTransitionException("Hangar", etat, target)
        }
        if (target == EtatHangar.MAINTENANCE && occupation > 0) {
            throw BusinessRuleException("Le hangar $identifier contient encore $occupation avion(s)")
        }
        if (target == EtatHangar.DISPONIBLE && occupation >= capacite) {
            throw BusinessRuleException("Le hangar $identifier est encore plein")
        }
        return copy(etat = state.transitionTo(target))
    }

    fun refreshOccupation(occupation: Int): Hangar = when {
        etat == EtatHangar.MAINTENANCE -> this
        occupation >= capacite -> copy(etat = EtatHangar.PLEIN)
        else -> copy(etat = EtatHangar.DISPONIBLE)
    }
}
