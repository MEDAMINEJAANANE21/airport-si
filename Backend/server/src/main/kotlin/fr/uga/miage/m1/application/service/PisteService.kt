package fr.uga.miage.m1.application.service

import fr.uga.miage.m1.domain.exception.BusinessRuleException
import fr.uga.miage.m1.domain.exception.ResourceAlreadyExistsException
import fr.uga.miage.m1.domain.exception.ResourceNotFoundException
import fr.uga.miage.m1.domain.model.EtatPiste
import fr.uga.miage.m1.domain.model.Piste
import fr.uga.miage.m1.domain.port.`in`.PisteUseCases
import fr.uga.miage.m1.domain.port.out.PisteRepository
import fr.uga.miage.m1.domain.port.out.VolRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional
class PisteService(
    private val pistes: PisteRepository,
    private val vols: VolRepository,
) : PisteUseCases {

    override fun create(piste: Piste): Piste {
        if (pistes.existsById(piste.identifier)) {
            throw ResourceAlreadyExistsException("Piste", piste.identifier)
        }
        return pistes.save(piste.copy(etat = EtatPiste.LIBRE))
    }

    @Transactional(readOnly = true)
    override fun get(identifier: String): Piste = load(identifier)

    @Transactional(readOnly = true)
    override fun list(etat: EtatPiste?): List<Piste> = pistes.findAll(etat)

    override fun changeEtat(identifier: String, etat: EtatPiste): Piste {
        val piste = load(identifier)
        if (etat != piste.etat && vols.existsActiveByPiste(identifier)) {
            throw BusinessRuleException("La piste $identifier est affectée à des vols actifs")
        }
        return pistes.save(piste.changeEtat(etat))
    }

    override fun delete(identifier: String) {
        load(identifier)
        if (vols.existsActiveByPiste(identifier)) {
            throw BusinessRuleException("La piste $identifier est affectée à des vols actifs")
        }
        pistes.deleteById(identifier)
    }

    private fun load(identifier: String): Piste =
        pistes.findById(identifier) ?: throw ResourceNotFoundException("Piste", identifier)
}
