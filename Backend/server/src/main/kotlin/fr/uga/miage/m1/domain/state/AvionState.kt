package fr.uga.miage.m1.domain.state

import fr.uga.miage.m1.domain.model.EtatAvion

sealed class AvionState(
    etat: EtatAvion,
    reachable: Set<EtatAvion>,
    val canFly: Boolean,
    val canBeParked: Boolean,
) : LifecycleState<EtatAvion>("Avion", etat, reachable) {

    data object Disponible : AvionState(
        EtatAvion.DISPONIBLE,
        setOf(EtatAvion.MAINTENANCE, EtatAvion.EN_VOL),
        canFly = true,
        canBeParked = true,
    )

    data object Maintenance : AvionState(
        EtatAvion.MAINTENANCE,
        setOf(EtatAvion.DISPONIBLE),
        canFly = false,
        canBeParked = true,
    )

    data object EnVol : AvionState(
        EtatAvion.EN_VOL,
        setOf(EtatAvion.DISPONIBLE),
        canFly = false,
        canBeParked = false,
    )

    companion object {
        fun of(etat: EtatAvion): AvionState = when (etat) {
            EtatAvion.DISPONIBLE -> Disponible
            EtatAvion.MAINTENANCE -> Maintenance
            EtatAvion.EN_VOL -> EnVol
        }
    }
}
