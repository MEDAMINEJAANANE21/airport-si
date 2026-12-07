package fr.uga.miage.m1.application.service

import fr.uga.miage.m1.application.command.VolCommands
import fr.uga.miage.m1.domain.exception.BusinessRuleException
import fr.uga.miage.m1.domain.exception.ResourceNotFoundException
import fr.uga.miage.m1.domain.factory.VolFactory
import fr.uga.miage.m1.domain.model.EtatVol
import fr.uga.miage.m1.domain.model.UsagePiste
import fr.uga.miage.m1.domain.model.Vol
import fr.uga.miage.m1.domain.port.`in`.NouveauVol
import fr.uga.miage.m1.domain.port.`in`.VolUseCases
import fr.uga.miage.m1.domain.port.out.AvionRepository
import fr.uga.miage.m1.domain.port.out.Page
import fr.uga.miage.m1.domain.port.out.PageRequest
import fr.uga.miage.m1.domain.port.out.VolRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
@Transactional
class VolService(
    private val vols: VolRepository,
    private val avions: AvionRepository,
    private val factory: VolFactory,
    private val commands: VolCommands,
) : VolUseCases {

    override fun create(nouveauVol: NouveauVol): Vol {
        val avion = avions.findById(nouveauVol.avionId)
            ?: throw ResourceNotFoundException("Avion", nouveauVol.avionId)
        val vol = with(nouveauVol) { factory.createPrevu(origine, destination, heureDepart, heureArrivee, avion) }
        return vols.save(vol)
    }

    @Transactional(readOnly = true)
    override fun get(id: Long): Vol = load(id)

    @Transactional(readOnly = true)
    override fun list(statut: EtatVol?, pageRequest: PageRequest): Page<Vol> = vols.findAll(statut, pageRequest)

    override fun reschedule(id: Long, depart: LocalDateTime, arrivee: LocalDateTime): Vol =
        vols.save(load(id).reschedule(depart, arrivee))

    override fun changeStatut(id: Long, statut: EtatVol): Vol = commands.changeStatut(id, statut).execute()

    override fun assignPiste(id: Long, usage: UsagePiste, pisteId: String): Vol =
        commands.assignPiste(id, usage, pisteId).execute()

    override fun releasePiste(id: Long, usage: UsagePiste): Vol = commands.releasePiste(id, usage).execute()

    override fun delete(id: Long) {
        val vol = load(id)
        if (vol.statut != EtatVol.ANNULE) {
            throw BusinessRuleException("Seul un vol ANNULE peut être supprimé (vol $id : ${vol.statut})")
        }
        vols.deleteById(id)
    }

    private fun load(id: Long): Vol = vols.findById(id) ?: throw ResourceNotFoundException("Vol", id)
}
