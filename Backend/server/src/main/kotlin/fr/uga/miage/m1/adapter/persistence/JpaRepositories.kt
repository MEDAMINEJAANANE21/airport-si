package fr.uga.miage.m1.adapter.persistence

import fr.uga.miage.m1.domain.model.EtatAvion
import fr.uga.miage.m1.domain.model.EtatHangar
import fr.uga.miage.m1.domain.model.EtatPiste
import fr.uga.miage.m1.domain.model.EtatVol
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Sort
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query

interface JpaHangarRepository : JpaRepository<HangarEntity, String> {
    fun findAllByEtat(etat: EtatHangar, sort: Sort): List<HangarEntity>
}

interface JpaAvionRepository : JpaRepository<AvionEntity, String> {
    fun findAllByEtat(etat: EtatAvion, sort: Sort): List<AvionEntity>
    fun findAllByHangarId(hangarId: String, sort: Sort): List<AvionEntity>
    fun countByHangarId(hangarId: String): Int
}

interface JpaPisteRepository : JpaRepository<PisteEntity, String> {
    fun findAllByEtat(etat: EtatPiste, sort: Sort): List<PisteEntity>
}

interface JpaVolRepository : JpaRepository<VolEntity, Long> {

    fun findAllByStatut(statut: EtatVol, pageable: Pageable): Page<VolEntity>

    fun existsByAvionId(avionId: String): Boolean

    @Query(
        """
        select v from VolEntity v
        where v.statut in :statuts
          and (v.pisteDecollageId = :pisteId or v.pisteAtterrissageId = :pisteId)
        order by v.heureDepart
        """,
    )
    fun findByPisteAndStatutIn(pisteId: String, statuts: Collection<EtatVol>): List<VolEntity>

    @Query(
        """
        select case when count(v) > 0 then true else false end from VolEntity v
        where v.statut in :statuts
          and (v.pisteDecollageId = :pisteId or v.pisteAtterrissageId = :pisteId)
        """,
    )
    fun existsByPisteAndStatutIn(pisteId: String, statuts: Collection<EtatVol>): Boolean

    fun findAllByStatutInAndPisteDecollageIdIsNotNull(statuts: Collection<EtatVol>): List<VolEntity>

    fun findAllByStatutInAndPisteAtterrissageIdIsNotNull(statuts: Collection<EtatVol>): List<VolEntity>

    @Query("select v.statut as statut, count(v) as total from VolEntity v group by v.statut")
    fun countGroupedByStatut(): List<StatutCount>

    interface StatutCount {
        val statut: EtatVol
        val total: Long
    }
}
