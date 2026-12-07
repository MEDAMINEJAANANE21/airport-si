package fr.uga.miage.m1.application.command

import fr.uga.miage.m1.domain.event.DomainEventPublisher
import fr.uga.miage.m1.domain.event.VolAnnule
import fr.uga.miage.m1.domain.event.VolDecolle
import fr.uga.miage.m1.domain.event.VolTermine
import fr.uga.miage.m1.domain.exception.BusinessRuleException
import fr.uga.miage.m1.domain.exception.ResourceNotFoundException
import fr.uga.miage.m1.domain.model.EtatVol
import fr.uga.miage.m1.domain.model.UsagePiste
import fr.uga.miage.m1.domain.model.Vol
import fr.uga.miage.m1.domain.port.out.AvionRepository
import fr.uga.miage.m1.domain.port.out.PisteRepository
import fr.uga.miage.m1.domain.port.out.VolRepository
import org.springframework.stereotype.Component

fun interface Command<out R> {
    fun execute(): R
}

/**
 * Chaque appel crée une commande neuve et immuable : rien n'est partagé entre deux requêtes
 * concurrentes (l'ancienne version stockait les paramètres dans un singleton Spring).
 */
@Component
class VolCommands(
    private val vols: VolRepository,
    private val avions: AvionRepository,
    private val pistes: PisteRepository,
    private val events: DomainEventPublisher,
) {
    fun changeStatut(volId: Long, target: EtatVol): Command<Vol> = when (target) {
        EtatVol.EN_VOL -> takeOff(volId)
        EtatVol.TERMINE -> land(volId)
        EtatVol.ANNULE -> cancel(volId)
        EtatVol.PREVU -> Command { loadVol(volId).changeStatut(EtatVol.PREVU) }
    }

    fun takeOff(volId: Long) = Command {
        val vol = loadVol(volId)
        val avion = avions.findById(vol.avionId) ?: throw ResourceNotFoundException("Avion", vol.avionId)
        if (!avion.canFly) {
            throw BusinessRuleException("L'avion ${avion.immatriculation} n'est pas disponible (${avion.etat})")
        }
        vols.save(vol.changeStatut(EtatVol.EN_VOL))
            .also { events.publish(VolDecolle(volId, it.avionId)) }
    }

    fun land(volId: Long) = Command {
        vols.save(loadVol(volId).changeStatut(EtatVol.TERMINE))
            .also { events.publish(VolTermine(volId, it.avionId, it.pistes)) }
    }

    fun cancel(volId: Long) = Command {
        vols.save(loadVol(volId).changeStatut(EtatVol.ANNULE))
            .also { events.publish(VolAnnule(volId, it.pistes)) }
    }

    fun assignPiste(volId: Long, usage: UsagePiste, pisteId: String) = Command {
        val vol = loadVol(volId)
        val piste = pistes.findById(pisteId) ?: throw ResourceNotFoundException("Piste", pisteId)
        if (vol.pisteFor(usage) == pisteId) return@Command vol

        val occupied = piste.occupy()
        val saved = vols.save(vol.assignPiste(usage, pisteId))
        pistes.save(occupied)
        vol.pisteFor(usage)?.let(::releaseIfUnused)
        saved
    }

    fun releasePiste(volId: Long, usage: UsagePiste) = Command {
        val vol = loadVol(volId)
        val pisteId = vol.pisteFor(usage) ?: return@Command vol
        val updated = vols.save(vol.releasePiste(usage))
        releaseIfUnused(pisteId)
        updated
    }

    private fun releaseIfUnused(pisteId: String) {
        if (vols.existsActiveByPiste(pisteId)) return
        pistes.findById(pisteId)?.let { pistes.save(it.release()) }
    }

    private fun loadVol(volId: Long): Vol = vols.findById(volId) ?: throw ResourceNotFoundException("Vol", volId)
}
