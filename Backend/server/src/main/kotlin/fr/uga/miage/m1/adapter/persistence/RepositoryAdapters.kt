package fr.uga.miage.m1.adapter.persistence

import fr.uga.miage.m1.domain.model.Avion
import fr.uga.miage.m1.domain.model.EtatAvion
import fr.uga.miage.m1.domain.model.EtatHangar
import fr.uga.miage.m1.domain.model.EtatPiste
import fr.uga.miage.m1.domain.model.EtatVol
import fr.uga.miage.m1.domain.model.Hangar
import fr.uga.miage.m1.domain.model.Piste
import fr.uga.miage.m1.domain.model.UsagePiste
import fr.uga.miage.m1.domain.model.Vol
import fr.uga.miage.m1.domain.port.out.AvionRepository
import fr.uga.miage.m1.domain.port.out.HangarRepository
import fr.uga.miage.m1.domain.port.out.Page
import fr.uga.miage.m1.domain.port.out.PageRequest
import fr.uga.miage.m1.domain.port.out.PisteRepository
import fr.uga.miage.m1.domain.port.out.VolRepository
import org.springframework.data.domain.Sort
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Repository
import org.springframework.data.domain.PageRequest as SpringPageRequest

private val ACTIVE = listOf(EtatVol.PREVU, EtatVol.EN_VOL)

@Repository
class HangarRepositoryAdapter(private val jpa: JpaHangarRepository) : HangarRepository {
    private val sort = Sort.by("identifier")

    override fun save(hangar: Hangar) = jpa.save(hangar.toEntity()).toDomain()
    override fun findById(identifier: String) = jpa.findByIdOrNull(identifier)?.toDomain()
    override fun existsById(identifier: String) = jpa.existsById(identifier)
    override fun deleteById(identifier: String) = jpa.deleteById(identifier)

    override fun findAll(etat: EtatHangar?) =
        (if (etat == null) jpa.findAll(sort) else jpa.findAllByEtat(etat, sort)).map { it.toDomain() }
}

@Repository
class AvionRepositoryAdapter(private val jpa: JpaAvionRepository) : AvionRepository {
    private val sort = Sort.by("immatriculation")

    override fun save(avion: Avion) = jpa.save(avion.toEntity()).toDomain()
    override fun findById(immatriculation: String) = jpa.findByIdOrNull(immatriculation)?.toDomain()
    override fun existsById(immatriculation: String) = jpa.existsById(immatriculation)
    override fun deleteById(immatriculation: String) = jpa.deleteById(immatriculation)
    override fun findByHangar(hangarId: String) = jpa.findAllByHangarId(hangarId, sort).map { it.toDomain() }
    override fun countByHangar(hangarId: String) = jpa.countByHangarId(hangarId)

    override fun findAll(etat: EtatAvion?) =
        (if (etat == null) jpa.findAll(sort) else jpa.findAllByEtat(etat, sort)).map { it.toDomain() }
}

@Repository
class PisteRepositoryAdapter(private val jpa: JpaPisteRepository) : PisteRepository {
    private val sort = Sort.by("identifier")

    override fun save(piste: Piste) = jpa.save(piste.toEntity()).toDomain()
    override fun findById(identifier: String) = jpa.findByIdOrNull(identifier)?.toDomain()
    override fun existsById(identifier: String) = jpa.existsById(identifier)
    override fun deleteById(identifier: String) = jpa.deleteById(identifier)

    override fun findAll(etat: EtatPiste?) =
        (if (etat == null) jpa.findAll(sort) else jpa.findAllByEtat(etat, sort)).map { it.toDomain() }
}

@Repository
class VolRepositoryAdapter(private val jpa: JpaVolRepository) : VolRepository {

    override fun save(vol: Vol) = jpa.save(vol.toEntity()).toDomain()
    override fun findById(id: Long) = jpa.findByIdOrNull(id)?.toDomain()
    override fun deleteById(id: Long) = jpa.deleteById(id)
    override fun existsByAvion(avionId: String) = jpa.existsByAvionId(avionId)
    override fun existsActiveByPiste(pisteId: String) = jpa.existsByPisteAndStatutIn(pisteId, ACTIVE)
    override fun findActiveByPiste(pisteId: String) = jpa.findByPisteAndStatutIn(pisteId, ACTIVE).map { it.toDomain() }

    override fun findAll(statut: EtatVol?, pageRequest: PageRequest): Page<Vol> {
        val pageable = SpringPageRequest.of(pageRequest.page, pageRequest.size, Sort.by("heureDepart", "id"))
        val result = if (statut == null) jpa.findAll(pageable) else jpa.findAllByStatut(statut, pageable)
        return Page(result.content.map { it.toDomain() }, pageRequest.page, pageRequest.size, result.totalElements)
    }

    override fun findActiveByUsage(usage: UsagePiste) = when (usage) {
        UsagePiste.DECOLLAGE -> jpa.findAllByStatutInAndPisteDecollageIdIsNotNull(ACTIVE)
        UsagePiste.ATTERRISSAGE -> jpa.findAllByStatutInAndPisteAtterrissageIdIsNotNull(ACTIVE)
    }.map { it.toDomain() }

    override fun countByStatut(): Map<EtatVol, Long> {
        val counts = jpa.countGroupedByStatut().associate { it.statut to it.total }
        return EtatVol.entries.associateWith { counts[it] ?: 0L }
    }
}
