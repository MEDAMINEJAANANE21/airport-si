package fr.uga.miage.m1.application.event

import fr.uga.miage.m1.domain.event.AvionEntreAuHangar
import fr.uga.miage.m1.domain.event.AvionSortiDuHangar
import fr.uga.miage.m1.domain.event.DomainEventPublisher
import fr.uga.miage.m1.domain.event.VolAnnule
import fr.uga.miage.m1.domain.event.VolDecolle
import fr.uga.miage.m1.domain.event.VolTermine
import fr.uga.miage.m1.domain.model.EtatAvion
import fr.uga.miage.m1.domain.port.out.AvionRepository
import fr.uga.miage.m1.domain.port.out.HangarRepository
import fr.uga.miage.m1.domain.port.out.PisteRepository
import fr.uga.miage.m1.domain.port.out.VolRepository
import org.slf4j.LoggerFactory
import org.springframework.context.event.EventListener
import org.springframework.stereotype.Component

// Les listeners tournent dans la transaction de l'appelant : un échec annule toute l'opération.

@Component
class AvionStatusHandler(
    private val avions: AvionRepository,
    private val events: DomainEventPublisher,
) {
    // Un avion qui décolle quitte son hangar : la place se libère pour les autres.
    @EventListener
    fun on(event: VolDecolle) {
        val avion = avions.findById(event.avionId) ?: return
        avions.save(avion.changeEtat(EtatAvion.EN_VOL).leaveHangar())
        avion.hangarId?.let { events.publish(AvionSortiDuHangar(avion.immatriculation, it)) }
    }

    @EventListener
    fun on(event: VolTermine) {
        val avion = avions.findById(event.avionId) ?: return
        avions.save(avion.changeEtat(EtatAvion.DISPONIBLE))
    }
}

@Component
class PisteReleaseHandler(
    private val pistes: PisteRepository,
    private val vols: VolRepository,
) {
    @EventListener
    fun on(event: VolTermine) = release(event.pistes)

    @EventListener
    fun on(event: VolAnnule) = release(event.pistes)

    private fun release(pisteIds: Set<String>) {
        pisteIds
            .filterNot(vols::existsActiveByPiste)
            .mapNotNull(pistes::findById)
            .forEach { pistes.save(it.release()) }
    }
}

@Component
class HangarOccupationHandler(
    private val hangars: HangarRepository,
    private val avions: AvionRepository,
) {
    private val log = LoggerFactory.getLogger(javaClass)

    @EventListener
    fun on(event: AvionEntreAuHangar) = refresh(event.hangarId)

    @EventListener
    fun on(event: AvionSortiDuHangar) = refresh(event.hangarId)

    private fun refresh(hangarId: String) {
        val hangar = hangars.findById(hangarId) ?: return
        val updated = hangar.refreshOccupation(avions.countByHangar(hangarId))
        if (updated != hangar) {
            hangars.save(updated)
            log.info("Hangar {} : {} -> {}", hangarId, hangar.etat, updated.etat)
        }
    }
}
