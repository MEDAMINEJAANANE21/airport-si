package fr.uga.miage.m1.application.service

import fr.uga.miage.m1.domain.exception.BusinessRuleException
import fr.uga.miage.m1.domain.exception.ResourceAlreadyExistsException
import fr.uga.miage.m1.domain.exception.ResourceNotFoundException
import fr.uga.miage.m1.domain.model.Avion
import fr.uga.miage.m1.domain.model.EtatHangar
import fr.uga.miage.m1.domain.model.Hangar
import fr.uga.miage.m1.domain.port.`in`.HangarUseCases
import fr.uga.miage.m1.domain.port.out.AvionRepository
import fr.uga.miage.m1.domain.port.out.HangarRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional
class HangarService(
    private val hangars: HangarRepository,
    private val avions: AvionRepository,
) : HangarUseCases {

    override fun create(hangar: Hangar): Hangar {
        if (hangars.existsById(hangar.identifier)) {
            throw ResourceAlreadyExistsException("Hangar", hangar.identifier)
        }
        return hangars.save(hangar.copy(etat = EtatHangar.DISPONIBLE))
    }

    @Transactional(readOnly = true)
    override fun get(identifier: String): Hangar = load(identifier)

    @Transactional(readOnly = true)
    override fun list(etat: EtatHangar?): List<Hangar> = hangars.findAll(etat)

    @Transactional(readOnly = true)
    override fun avionsIn(identifier: String): List<Avion> {
        load(identifier)
        return avions.findByHangar(identifier)
    }

    override fun changeEtat(identifier: String, etat: EtatHangar): Hangar {
        val hangar = load(identifier)
        return hangars.save(hangar.changeEtat(etat, avions.countByHangar(identifier)))
    }

    override fun delete(identifier: String) {
        load(identifier)
        val occupation = avions.countByHangar(identifier)
        if (occupation > 0) {
            throw BusinessRuleException("Le hangar $identifier contient encore $occupation avion(s)")
        }
        hangars.deleteById(identifier)
    }

    private fun load(identifier: String): Hangar =
        hangars.findById(identifier) ?: throw ResourceNotFoundException("Hangar", identifier)
}
