package fr.uga.miage.m1.domain.state

import fr.uga.miage.m1.domain.model.EtatVol

sealed class VolState(
    statut: EtatVol,
    reachable: Set<EtatVol>,
    val isActive: Boolean,
    val canBeEdited: Boolean,
) : LifecycleState<EtatVol>("Vol", statut, reachable) {

    data object Prevu : VolState(
        EtatVol.PREVU,
        setOf(EtatVol.EN_VOL, EtatVol.ANNULE),
        isActive = true,
        canBeEdited = true,
    )

    data object EnVol : VolState(
        EtatVol.EN_VOL,
        setOf(EtatVol.TERMINE),
        isActive = true,
        canBeEdited = false,
    )

    data object Termine : VolState(EtatVol.TERMINE, emptySet(), isActive = false, canBeEdited = false)

    data object Annule : VolState(EtatVol.ANNULE, emptySet(), isActive = false, canBeEdited = false)

    companion object {
        fun of(statut: EtatVol): VolState = when (statut) {
            EtatVol.PREVU -> Prevu
            EtatVol.EN_VOL -> EnVol
            EtatVol.TERMINE -> Termine
            EtatVol.ANNULE -> Annule
        }
    }
}
