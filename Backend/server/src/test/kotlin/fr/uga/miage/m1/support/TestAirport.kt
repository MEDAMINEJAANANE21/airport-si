package fr.uga.miage.m1.support

import fr.uga.miage.m1.application.command.VolCommands
import fr.uga.miage.m1.application.event.AvionStatusHandler
import fr.uga.miage.m1.application.event.HangarOccupationHandler
import fr.uga.miage.m1.application.event.PisteReleaseHandler
import fr.uga.miage.m1.application.service.AvionService
import fr.uga.miage.m1.application.service.HangarService
import fr.uga.miage.m1.application.service.PisteService
import fr.uga.miage.m1.application.service.PlanningService
import fr.uga.miage.m1.application.service.TrafficService
import fr.uga.miage.m1.application.service.VolService
import fr.uga.miage.m1.domain.event.AvionEntreAuHangar
import fr.uga.miage.m1.domain.event.AvionSortiDuHangar
import fr.uga.miage.m1.domain.event.DomainEvent
import fr.uga.miage.m1.domain.event.DomainEventPublisher
import fr.uga.miage.m1.domain.event.VolAnnule
import fr.uga.miage.m1.domain.event.VolDecolle
import fr.uga.miage.m1.domain.event.VolTermine
import fr.uga.miage.m1.domain.factory.VolFactory

/** Câblage complet de l'application sur des dépôts en mémoire, comme le ferait Spring. */
class TestAirport {
    val avions = InMemoryAvionRepository()
    val hangars = InMemoryHangarRepository()
    val pistes = InMemoryPisteRepository()
    val vols = InMemoryVolRepository()
    val published = mutableListOf<DomainEvent>()

    private val publisher = DomainEventPublisher { dispatch(it) }

    private val avionStatus = AvionStatusHandler(avions, publisher)
    private val pisteRelease = PisteReleaseHandler(pistes, vols)
    private val hangarOccupation = HangarOccupationHandler(hangars, avions)

    val avionService = AvionService(avions, hangars, vols, publisher)
    val hangarService = HangarService(hangars, avions)
    val pisteService = PisteService(pistes, vols)
    val volService = VolService(vols, avions, VolFactory(), VolCommands(vols, avions, pistes, publisher))
    val planningService = PlanningService(vols, pistes)
    val trafficService = TrafficService(vols, pistes)

    private fun dispatch(event: DomainEvent) {
        published += event
        when (event) {
            is VolDecolle -> avionStatus.on(event)
            is VolTermine -> {
                avionStatus.on(event)
                pisteRelease.on(event)
            }
            is VolAnnule -> pisteRelease.on(event)
            is AvionEntreAuHangar -> hangarOccupation.on(event)
            is AvionSortiDuHangar -> hangarOccupation.on(event)
        }
    }
}
