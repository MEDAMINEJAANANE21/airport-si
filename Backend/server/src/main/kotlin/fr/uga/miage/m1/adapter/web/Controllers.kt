package fr.uga.miage.m1.adapter.web

import fr.uga.miage.m1.api.AvionEndpoints
import fr.uga.miage.m1.api.AvionRequest
import fr.uga.miage.m1.api.EtatRequest
import fr.uga.miage.m1.api.HangarEndpoints
import fr.uga.miage.m1.api.HangarRequest
import fr.uga.miage.m1.api.HoraireRequest
import fr.uga.miage.m1.api.PisteEndpoints
import fr.uga.miage.m1.api.PisteRequest
import fr.uga.miage.m1.api.PlanningEndpoints
import fr.uga.miage.m1.api.TrafficEndpoints
import fr.uga.miage.m1.api.VolEndpoints
import fr.uga.miage.m1.api.VolRequest
import fr.uga.miage.m1.domain.exception.InvalidDataException
import fr.uga.miage.m1.domain.model.EtatAvion
import fr.uga.miage.m1.domain.model.EtatHangar
import fr.uga.miage.m1.domain.model.EtatPiste
import fr.uga.miage.m1.domain.model.EtatVol
import fr.uga.miage.m1.domain.port.`in`.AvionUseCases
import fr.uga.miage.m1.domain.port.`in`.HangarUseCases
import fr.uga.miage.m1.domain.port.`in`.PisteUseCases
import fr.uga.miage.m1.domain.port.`in`.PlanningUseCases
import fr.uga.miage.m1.domain.port.`in`.TrafficUseCases
import fr.uga.miage.m1.domain.port.`in`.VolUseCases
import fr.uga.miage.m1.domain.port.out.PageRequest
import org.springframework.web.bind.annotation.RestController
import java.time.LocalDateTime

@RestController
class AvionController(private val avions: AvionUseCases) : AvionEndpoints {
    override fun list(etat: String?) = avions.list(parseOptionalEnum<EtatAvion>(etat)).map { it.toResponse() }
    override fun get(immatriculation: String) = avions.get(immatriculation).toResponse()
    override fun create(request: AvionRequest) = avions.create(request.toDomain()).toResponse()
    override fun changeEtat(immatriculation: String, request: EtatRequest) =
        avions.changeEtat(immatriculation, parseEnum(request.etat)).toResponse()
    override fun parkIn(immatriculation: String, hangarId: String) = avions.parkIn(immatriculation, hangarId).toResponse()
    override fun leaveHangar(immatriculation: String) = avions.leaveHangar(immatriculation).toResponse()
    override fun delete(immatriculation: String) = avions.delete(immatriculation)
}

@RestController
class HangarController(private val hangars: HangarUseCases) : HangarEndpoints {
    override fun list(etat: String?) = hangars.list(parseOptionalEnum<EtatHangar>(etat)).map { it.toResponse() }
    override fun get(identifier: String) = hangars.get(identifier).toResponse()
    override fun avions(identifier: String) = hangars.avionsIn(identifier).map { it.toResponse() }
    override fun create(request: HangarRequest) = hangars.create(request.toDomain()).toResponse()
    override fun changeEtat(identifier: String, request: EtatRequest) =
        hangars.changeEtat(identifier, parseEnum(request.etat)).toResponse()
    override fun delete(identifier: String) = hangars.delete(identifier)
}

@RestController
class PisteController(private val pistes: PisteUseCases) : PisteEndpoints {
    override fun list(etat: String?) = pistes.list(parseOptionalEnum<EtatPiste>(etat)).map { it.toResponse() }
    override fun get(identifier: String) = pistes.get(identifier).toResponse()
    override fun create(request: PisteRequest) = pistes.create(request.toDomain()).toResponse()
    override fun changeEtat(identifier: String, request: EtatRequest) =
        pistes.changeEtat(identifier, parseEnum(request.etat)).toResponse()
    override fun delete(identifier: String) = pistes.delete(identifier)
}

@RestController
class PlanningController(private val planning: PlanningUseCases) : PlanningEndpoints {
    override fun planning(pisteId: String, debut: LocalDateTime?, fin: LocalDateTime?) =
        planning.planning(pisteId, debut, fin).map { it.toResponse() }
    override fun availablePistes(debut: LocalDateTime, fin: LocalDateTime) = planning.availablePistes(debut, fin)
    override fun isAvailable(pisteId: String, debut: LocalDateTime, fin: LocalDateTime) =
        planning.isAvailable(pisteId, debut, fin)
}

@RestController
class VolController(private val vols: VolUseCases) : VolEndpoints {
    override fun list(statut: String?, page: Int, size: Int) =
        vols.list(parseOptionalEnum<EtatVol>(statut), pageRequest(page, size)).toResponse()
    override fun get(id: Long) = vols.get(id).toResponse()
    override fun create(request: VolRequest) = vols.create(request.toDomain()).toResponse()
    override fun reschedule(id: Long, request: HoraireRequest) =
        vols.reschedule(id, request.heureDepart, request.heureArrivee).toResponse()
    override fun changeStatut(id: Long, request: EtatRequest) = vols.changeStatut(id, parseEnum(request.etat)).toResponse()
    override fun assignPiste(id: Long, usage: String, pisteId: String) =
        vols.assignPiste(id, parseEnum(usage), pisteId).toResponse()
    override fun releasePiste(id: Long, usage: String) = vols.releasePiste(id, parseEnum(usage)).toResponse()
    override fun delete(id: Long) = vols.delete(id)

    private fun pageRequest(page: Int, size: Int) = runCatching { PageRequest(page, size) }
        .getOrElse { throw InvalidDataException(it.message ?: "Pagination invalide") }
}

@RestController
class TrafficController(private val traffic: TrafficUseCases) : TrafficEndpoints {
    override fun dashboard() = traffic.snapshot().toResponse()
    override fun departures() = traffic.departures().map { it.toResponse() }
    override fun arrivals() = traffic.arrivals().map { it.toResponse() }
}
