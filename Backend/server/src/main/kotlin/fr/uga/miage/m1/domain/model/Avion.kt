package fr.uga.miage.m1.domain.model

import fr.uga.miage.m1.domain.exception.BusinessRuleException
import fr.uga.miage.m1.domain.exception.InvalidDataException
import fr.uga.miage.m1.domain.state.AvionState

data class Avion(
    val immatriculation: String,
    val type: String,
    val capacite: Int,
    val etat: EtatAvion = EtatAvion.DISPONIBLE,
    val hangarId: String? = null,
) {
    init {
        if (immatriculation.isBlank()) throw InvalidDataException("L'immatriculation est obligatoire")
        if (type.isBlank()) throw InvalidDataException("Le type d'avion est obligatoire")
        if (capacite <= 0) throw InvalidDataException("La capacité doit être positive")
    }

    private val state: AvionState get() = AvionState.of(etat)

    val canFly: Boolean get() = state.canFly

    fun changeEtat(target: EtatAvion): Avion = copy(etat = state.transitionTo(target))

    fun parkIn(hangar: String): Avion {
        if (!state.canBeParked) {
            throw BusinessRuleException("L'avion $immatriculation est en vol, il ne peut pas rentrer au hangar")
        }
        return copy(hangarId = hangar)
    }

    fun leaveHangar(): Avion = copy(hangarId = null)
}
