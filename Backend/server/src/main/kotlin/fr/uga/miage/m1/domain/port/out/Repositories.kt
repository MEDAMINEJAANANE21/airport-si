package fr.uga.miage.m1.domain.port.out

import fr.uga.miage.m1.domain.model.Avion
import fr.uga.miage.m1.domain.model.EtatAvion
import fr.uga.miage.m1.domain.model.EtatHangar
import fr.uga.miage.m1.domain.model.EtatPiste
import fr.uga.miage.m1.domain.model.EtatVol
import fr.uga.miage.m1.domain.model.Hangar
import fr.uga.miage.m1.domain.model.Piste
import fr.uga.miage.m1.domain.model.UsagePiste
import fr.uga.miage.m1.domain.model.Vol

data class PageRequest(val page: Int, val size: Int) {
    init {
        require(page >= 0) { "page doit être >= 0" }
        require(size in 1..MAX_SIZE) { "size doit être entre 1 et $MAX_SIZE" }
    }

    companion object {
        const val MAX_SIZE = 200
    }
}

data class Page<T>(val content: List<T>, val page: Int, val size: Int, val totalElements: Long)

interface AvionRepository {
    fun save(avion: Avion): Avion
    fun findById(immatriculation: String): Avion?
    fun existsById(immatriculation: String): Boolean
    fun deleteById(immatriculation: String)
    fun findAll(etat: EtatAvion? = null): List<Avion>
    fun findByHangar(hangarId: String): List<Avion>
    fun countByHangar(hangarId: String): Int
}

interface HangarRepository {
    fun save(hangar: Hangar): Hangar
    fun findById(identifier: String): Hangar?
    fun existsById(identifier: String): Boolean
    fun deleteById(identifier: String)
    fun findAll(etat: EtatHangar? = null): List<Hangar>
}

interface PisteRepository {
    fun save(piste: Piste): Piste
    fun findById(identifier: String): Piste?
    fun existsById(identifier: String): Boolean
    fun deleteById(identifier: String)
    fun findAll(etat: EtatPiste? = null): List<Piste>
}

interface VolRepository {
    fun save(vol: Vol): Vol
    fun findById(id: Long): Vol?
    fun deleteById(id: Long)
    fun findAll(statut: EtatVol?, pageRequest: PageRequest): Page<Vol>
    fun findActiveByPiste(pisteId: String): List<Vol>
    fun findActiveByUsage(usage: UsagePiste): List<Vol>
    fun existsActiveByPiste(pisteId: String): Boolean
    fun existsByAvion(avionId: String): Boolean
    fun countByStatut(): Map<EtatVol, Long>
}
