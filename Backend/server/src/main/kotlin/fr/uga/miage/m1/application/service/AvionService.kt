package fr.uga.miage.m1.application.service

import fr.uga.miage.m1.domain.event.AvionEntreAuHangar
import fr.uga.miage.m1.domain.event.AvionSortiDuHangar
import fr.uga.miage.m1.domain.event.DomainEventPublisher
import fr.uga.miage.m1.domain.exception.BusinessRuleException
import fr.uga.miage.m1.domain.exception.ResourceAlreadyExistsException
import fr.uga.miage.m1.domain.exception.ResourceNotFoundException
import fr.uga.miage.m1.domain.model.Avion
import fr.uga.miage.m1.domain.model.EtatAvion
import fr.uga.miage.m1.domain.port.`in`.AvionUseCases
import fr.uga.miage.m1.domain.port.out.AvionRepository
import fr.uga.miage.m1.domain.port.out.HangarRepository
import fr.uga.miage.m1.domain.port.out.VolRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional
class AvionService(
    private val avions: AvionRepository,
    private val hangars: HangarRepository,
    private val vols: VolRepository,
    private val events: DomainEventPublisher,
) : AvionUseCases {

    override fun create(avion: Avion): Avion {
        if (avions.existsById(avion.immatriculation)) {
            throw ResourceAlreadyExistsException("Avion", avion.immatriculation)
        }
        return avions.save(avion.copy(etat = EtatAvion.DISPONIBLE, hangarId = null))
    }

    @Transactional(readOnly = true)
    override fun get(immatriculation: String): Avion = load(immatriculation)

    @Transactional(readOnly = true)
    override fun list(etat: EtatAvion?): List<Avion> = avions.findAll(etat)

    override fun changeEtat(immatriculation: String, etat: EtatAvion): Avion =
        avions.save(load(immatriculation).changeEtat(etat))

    override fun parkIn(immatriculation: String, hangarId: String): Avion {
        val avion = load(immatriculation)
        if (avion.hangarId == hangarId) return avion

        val hangar = hangars.findById(hangarId) ?: throw ResourceNotFoundException("Hangar", hangarId)
        hangar.checkCanAccept(avions.countByHangar(hangarId))

        val saved = avions.save(avion.parkIn(hangarId))
        avion.hangarId?.let { events.publish(AvionSortiDuHangar(immatriculation, it)) }
        events.publish(AvionEntreAuHangar(immatriculation, hangarId))
        return saved
    }

    override fun leaveHangar(immatriculation: String): Avion {
        val avion = load(immatriculation)
        val hangarId = avion.hangarId ?: return avion
        return avions.save(avion.leaveHangar())
            .also { events.publish(AvionSortiDuHangar(immatriculation, hangarId)) }
    }

    override fun delete(immatriculation: String) {
        val avion = load(immatriculation)
        if (avion.etat == EtatAvion.EN_VOL) {
            throw BusinessRuleException("L'avion $immatriculation est en vol, suppression impossible")
        }
        if (vols.existsByAvion(immatriculation)) {
            throw BusinessRuleException("L'avion $immatriculation a des vols enregistrés, suppression impossible")
        }
        avions.deleteById(immatriculation)
        avion.hangarId?.let { events.publish(AvionSortiDuHangar(immatriculation, it)) }
    }

    private fun load(immatriculation: String): Avion =
        avions.findById(immatriculation) ?: throw ResourceNotFoundException("Avion", immatriculation)
}
