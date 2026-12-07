package fr.uga.miage.m1.domain.state

import fr.uga.miage.m1.domain.model.EtatHangar

sealed class HangarState(
    etat: EtatHangar,
    reachable: Set<EtatHangar>,
    val acceptsAvions: Boolean,
) : LifecycleState<EtatHangar>("Hangar", etat, reachable) {

    data object Disponible : HangarState(
        EtatHangar.DISPONIBLE,
        setOf(EtatHangar.PLEIN, EtatHangar.MAINTENANCE),
        acceptsAvions = true,
    )

    data object Plein : HangarState(
        EtatHangar.PLEIN,
        setOf(EtatHangar.DISPONIBLE),
        acceptsAvions = false,
    )

    data object Maintenance : HangarState(
        EtatHangar.MAINTENANCE,
        setOf(EtatHangar.DISPONIBLE),
        acceptsAvions = false,
    )

    companion object {
        fun of(etat: EtatHangar): HangarState = when (etat) {
            EtatHangar.DISPONIBLE -> Disponible
            EtatHangar.PLEIN -> Plein
            EtatHangar.MAINTENANCE -> Maintenance
        }
    }
}
