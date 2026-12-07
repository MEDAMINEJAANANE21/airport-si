package fr.uga.miage.m1.application.service

import fr.uga.miage.m1.domain.model.EtatPiste
import fr.uga.miage.m1.domain.model.UsagePiste
import fr.uga.miage.m1.domain.model.Vol
import fr.uga.miage.m1.domain.port.`in`.TrafficSnapshot
import fr.uga.miage.m1.domain.port.`in`.TrafficUseCases
import fr.uga.miage.m1.domain.port.out.PisteRepository
import fr.uga.miage.m1.domain.port.out.VolRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class TrafficService(
    private val vols: VolRepository,
    private val pistes: PisteRepository,
) : TrafficUseCases {

    override fun snapshot(): TrafficSnapshot {
        val pistesParEtat = pistes.findAll().groupBy({ it.etat }, { it.identifier })
        return TrafficSnapshot(
            volsParStatut = vols.countByStatut(),
            departs = departures(),
            arrivees = arrivals(),
            pistesParEtat = EtatPiste.entries.associateWith { pistesParEtat[it].orEmpty() },
        )
    }

    override fun departures(): List<Vol> =
        vols.findActiveByUsage(UsagePiste.DECOLLAGE).sortedBy { it.heureDepart }

    override fun arrivals(): List<Vol> =
        vols.findActiveByUsage(UsagePiste.ATTERRISSAGE).sortedBy { it.heureArrivee }
}
