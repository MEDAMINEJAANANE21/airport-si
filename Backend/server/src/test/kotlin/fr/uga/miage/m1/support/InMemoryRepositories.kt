package fr.uga.miage.m1.support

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
import java.util.concurrent.atomic.AtomicLong

class InMemoryAvionRepository : AvionRepository {
    private val store = sortedMapOf<String, Avion>()

    override fun save(avion: Avion) = avion.also { store[it.immatriculation] = it }
    override fun findById(immatriculation: String) = store[immatriculation]
    override fun existsById(immatriculation: String) = immatriculation in store
    override fun deleteById(immatriculation: String) {
        store.remove(immatriculation)
    }
    override fun findAll(etat: EtatAvion?) = store.values.filter { etat == null || it.etat == etat }
    override fun findByHangar(hangarId: String) = store.values.filter { it.hangarId == hangarId }
    override fun countByHangar(hangarId: String) = findByHangar(hangarId).size
}

class InMemoryHangarRepository : HangarRepository {
    private val store = sortedMapOf<String, Hangar>()

    override fun save(hangar: Hangar) = hangar.also { store[it.identifier] = it }
    override fun findById(identifier: String) = store[identifier]
    override fun existsById(identifier: String) = identifier in store
    override fun deleteById(identifier: String) {
        store.remove(identifier)
    }
    override fun findAll(etat: EtatHangar?) = store.values.filter { etat == null || it.etat == etat }
}

class InMemoryPisteRepository : PisteRepository {
    private val store = sortedMapOf<String, Piste>()

    override fun save(piste: Piste) = piste.also { store[it.identifier] = it }
    override fun findById(identifier: String) = store[identifier]
    override fun existsById(identifier: String) = identifier in store
    override fun deleteById(identifier: String) {
        store.remove(identifier)
    }
    override fun findAll(etat: EtatPiste?) = store.values.filter { etat == null || it.etat == etat }
}

class InMemoryVolRepository : VolRepository {
    private val store = sortedMapOf<Long, Vol>()
    private val sequence = AtomicLong()

    override fun save(vol: Vol): Vol {
        val saved = if (vol.id == null) vol.copy(id = sequence.incrementAndGet()) else vol
        store[saved.requireId()] = saved
        return saved
    }

    override fun findById(id: Long) = store[id]
    override fun deleteById(id: Long) {
        store.remove(id)
    }

    override fun findAll(statut: EtatVol?, pageRequest: PageRequest): Page<Vol> {
        val all = store.values.filter { statut == null || it.statut == statut }.sortedBy { it.heureDepart }
        val content = all.drop(pageRequest.page * pageRequest.size).take(pageRequest.size)
        return Page(content, pageRequest.page, pageRequest.size, all.size.toLong())
    }

    override fun findActiveByPiste(pisteId: String) =
        store.values.filter { it.isActive && pisteId in it.pistes }.sortedBy { it.heureDepart }

    override fun findActiveByUsage(usage: UsagePiste) = store.values.filter { it.isActive && it.pisteFor(usage) != null }
    override fun existsActiveByPiste(pisteId: String) = findActiveByPiste(pisteId).isNotEmpty()
    override fun existsByAvion(avionId: String) = store.values.any { it.avionId == avionId }
    override fun countByStatut() = EtatVol.entries.associateWith { s -> store.values.count { it.statut == s }.toLong() }
}
