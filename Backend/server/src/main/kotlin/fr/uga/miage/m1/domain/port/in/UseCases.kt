package fr.uga.miage.m1.domain.port.`in`

import fr.uga.miage.m1.domain.model.Avion
import fr.uga.miage.m1.domain.model.EtatAvion
import fr.uga.miage.m1.domain.model.EtatHangar
import fr.uga.miage.m1.domain.model.EtatPiste
import fr.uga.miage.m1.domain.model.EtatVol
import fr.uga.miage.m1.domain.model.Hangar
import fr.uga.miage.m1.domain.model.Piste
import fr.uga.miage.m1.domain.model.UsagePiste
import fr.uga.miage.m1.domain.model.Vol
import fr.uga.miage.m1.domain.port.out.Page
import fr.uga.miage.m1.domain.port.out.PageRequest
import java.time.LocalDateTime

interface AvionUseCases {
    fun create(avion: Avion): Avion
    fun get(immatriculation: String): Avion
    fun list(etat: EtatAvion?): List<Avion>
    fun changeEtat(immatriculation: String, etat: EtatAvion): Avion
    fun parkIn(immatriculation: String, hangarId: String): Avion
    fun leaveHangar(immatriculation: String): Avion
    fun delete(immatriculation: String)
}

interface HangarUseCases {
    fun create(hangar: Hangar): Hangar
    fun get(identifier: String): Hangar
    fun list(etat: EtatHangar?): List<Hangar>
    fun avionsIn(identifier: String): List<Avion>
    fun changeEtat(identifier: String, etat: EtatHangar): Hangar
    fun delete(identifier: String)
}

interface PisteUseCases {
    fun create(piste: Piste): Piste
    fun get(identifier: String): Piste
    fun list(etat: EtatPiste?): List<Piste>
    fun changeEtat(identifier: String, etat: EtatPiste): Piste
    fun delete(identifier: String)
}

data class NouveauVol(
    val origine: String,
    val destination: String,
    val heureDepart: LocalDateTime,
    val heureArrivee: LocalDateTime,
    val avionId: String,
)

interface VolUseCases {
    fun create(nouveauVol: NouveauVol): Vol
    fun get(id: Long): Vol
    fun list(statut: EtatVol?, pageRequest: PageRequest): Page<Vol>
    fun reschedule(id: Long, depart: LocalDateTime, arrivee: LocalDateTime): Vol
    fun changeStatut(id: Long, statut: EtatVol): Vol
    fun assignPiste(id: Long, usage: UsagePiste, pisteId: String): Vol
    fun releasePiste(id: Long, usage: UsagePiste): Vol
    fun delete(id: Long)
}

interface PlanningUseCases {
    fun planning(pisteId: String, debut: LocalDateTime? = null, fin: LocalDateTime? = null): List<Vol>
    fun isAvailable(pisteId: String, debut: LocalDateTime, fin: LocalDateTime): Boolean
    fun availablePistes(debut: LocalDateTime, fin: LocalDateTime): List<String>
}

data class TrafficSnapshot(
    val volsParStatut: Map<EtatVol, Long>,
    val departs: List<Vol>,
    val arrivees: List<Vol>,
    val pistesParEtat: Map<EtatPiste, List<String>>,
)

interface TrafficUseCases {
    fun snapshot(): TrafficSnapshot
    fun departures(): List<Vol>
    fun arrivals(): List<Vol>
}
