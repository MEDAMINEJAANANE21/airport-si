package fr.uga.miage.m1.domain.state

import fr.uga.miage.m1.domain.model.EtatPiste

sealed class PisteState(
    etat: EtatPiste,
    reachable: Set<EtatPiste>,
    val canBeAssigned: Boolean,
) : LifecycleState<EtatPiste>("Piste", etat, reachable) {

    data object Libre : PisteState(
        EtatPiste.LIBRE,
        setOf(EtatPiste.OCCUPEE, EtatPiste.MAINTENANCE),
        canBeAssigned = true,
    )

    data object Occupee : PisteState(
        EtatPiste.OCCUPEE,
        setOf(EtatPiste.LIBRE),
        canBeAssigned = false,
    )

    data object Maintenance : PisteState(
        EtatPiste.MAINTENANCE,
        setOf(EtatPiste.LIBRE),
        canBeAssigned = false,
    )

    companion object {
        fun of(etat: EtatPiste): PisteState = when (etat) {
            EtatPiste.LIBRE -> Libre
            EtatPiste.OCCUPEE -> Occupee
            EtatPiste.MAINTENANCE -> Maintenance
        }
    }
}
