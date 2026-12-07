package fr.uga.miage.m1.domain.model

import fr.uga.miage.m1.domain.exception.BusinessRuleException
import fr.uga.miage.m1.domain.exception.InvalidDataException
import fr.uga.miage.m1.domain.exception.InvalidTransitionException
import fr.uga.miage.m1.domain.state.PisteState

data class Piste(
    val identifier: String,
    val longueur: Int,
    val etat: EtatPiste = EtatPiste.LIBRE,
) {
    init {
        if (identifier.isBlank()) throw InvalidDataException("L'identifiant de la piste est obligatoire")
        if (longueur <= 0) throw InvalidDataException("La longueur doit être positive")
    }

    private val state: PisteState get() = PisteState.of(etat)

    val canBeAssigned: Boolean get() = state.canBeAssigned

    // OCCUPEE ne s'obtient qu'en affectant un vol, jamais par un changement manuel.
    fun changeEtat(target: EtatPiste): Piste {
        if (target == EtatPiste.OCCUPEE && etat != EtatPiste.OCCUPEE) {
            throw InvalidTransitionException("Piste", etat, target)
        }
        return copy(etat = state.transitionTo(target))
    }

    fun occupy(): Piste {
        if (!canBeAssigned) throw BusinessRuleException("La piste $identifier n'est pas libre ($etat)")
        return copy(etat = EtatPiste.OCCUPEE)
    }

    fun release(): Piste = if (etat == EtatPiste.OCCUPEE) copy(etat = EtatPiste.LIBRE) else this
}
