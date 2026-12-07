package fr.uga.miage.m1.application.service

import fr.uga.miage.m1.domain.exception.InvalidDataException
import fr.uga.miage.m1.domain.exception.ResourceNotFoundException
import fr.uga.miage.m1.domain.model.Piste
import fr.uga.miage.m1.domain.model.Vol
import fr.uga.miage.m1.domain.port.`in`.PlanningUseCases
import fr.uga.miage.m1.domain.port.out.PisteRepository
import fr.uga.miage.m1.domain.port.out.VolRepository
import fr.uga.miage.m1.domain.specification.VolSpecifications
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
@Transactional(readOnly = true)
class PlanningService(
    private val vols: VolRepository,
    private val pistes: PisteRepository,
) : PlanningUseCases {

    override fun planning(pisteId: String, debut: LocalDateTime?, fin: LocalDateTime?): List<Vol> {
        if (!pistes.existsById(pisteId)) throw ResourceNotFoundException("Piste", pisteId)
        val active = vols.findActiveByPiste(pisteId)
        if (debut == null || fin == null) return active
        checkRange(debut, fin)
        return active.filter(VolSpecifications.overlaps(debut, fin)::isSatisfiedBy)
    }

    override fun isAvailable(pisteId: String, debut: LocalDateTime, fin: LocalDateTime): Boolean {
        checkRange(debut, fin)
        val piste = pistes.findById(pisteId) ?: throw ResourceNotFoundException("Piste", pisteId)
        return isFree(piste, debut, fin)
    }

    override fun availablePistes(debut: LocalDateTime, fin: LocalDateTime): List<String> {
        checkRange(debut, fin)
        return pistes.findAll()
            .filter { isFree(it, debut, fin) }
            .map { it.identifier }
    }

    private fun isFree(piste: Piste, debut: LocalDateTime, fin: LocalDateTime): Boolean {
        if (!piste.canBeAssigned) return false
        val conflict = VolSpecifications.conflictsWith(piste.identifier, debut, fin)
        return vols.findActiveByPiste(piste.identifier).none(conflict::isSatisfiedBy)
    }

    private fun checkRange(debut: LocalDateTime, fin: LocalDateTime) {
        if (!debut.isBefore(fin)) throw InvalidDataException("Le début de la période doit précéder la fin")
    }
}
