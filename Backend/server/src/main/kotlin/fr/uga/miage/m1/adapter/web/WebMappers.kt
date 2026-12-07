package fr.uga.miage.m1.adapter.web

import fr.uga.miage.m1.api.AvionRequest
import fr.uga.miage.m1.api.AvionResponse
import fr.uga.miage.m1.api.HangarRequest
import fr.uga.miage.m1.api.HangarResponse
import fr.uga.miage.m1.api.PageResponse
import fr.uga.miage.m1.api.PisteRequest
import fr.uga.miage.m1.api.PisteResponse
import fr.uga.miage.m1.api.TrafficDashboardResponse
import fr.uga.miage.m1.api.VolRequest
import fr.uga.miage.m1.api.VolResponse
import fr.uga.miage.m1.domain.exception.InvalidDataException
import fr.uga.miage.m1.domain.model.Avion
import fr.uga.miage.m1.domain.model.Hangar
import fr.uga.miage.m1.domain.model.Piste
import fr.uga.miage.m1.domain.model.Vol
import fr.uga.miage.m1.domain.port.`in`.NouveauVol
import fr.uga.miage.m1.domain.port.`in`.TrafficSnapshot
import fr.uga.miage.m1.domain.port.out.Page

inline fun <reified E : Enum<E>> parseEnum(value: String): E =
    enumValues<E>().firstOrNull { it.name.equals(value.trim().replace('-', '_'), ignoreCase = true) }
        ?: throw InvalidDataException(
            "Valeur '$value' inconnue, attendu : ${enumValues<E>().joinToString { it.name }}",
        )

inline fun <reified E : Enum<E>> parseOptionalEnum(value: String?): E? =
    value?.takeIf { it.isNotBlank() }?.let { parseEnum<E>(it) }

fun AvionRequest.toDomain() = Avion(immatriculation.trim().uppercase(), type.trim(), capacite)

fun Avion.toResponse() = AvionResponse(immatriculation, type, capacite, etat.name, hangarId)

fun HangarRequest.toDomain() = Hangar(identifier.trim().uppercase(), capacite)

fun Hangar.toResponse() = HangarResponse(identifier, capacite, etat.name)

fun PisteRequest.toDomain() = Piste(identifier.trim().uppercase(), longueur)

fun Piste.toResponse() = PisteResponse(identifier, longueur, etat.name)

fun VolRequest.toDomain() = NouveauVol(origine, destination, heureDepart, heureArrivee, avionImmatriculation.trim())

fun Vol.toResponse() = VolResponse(
    id = requireId(),
    origine = origine,
    destination = destination,
    heureDepart = heureDepart,
    heureArrivee = heureArrivee,
    statut = statut.name,
    avionImmatriculation = avionId,
    pisteDecollageId = pisteDecollageId,
    pisteAtterrissageId = pisteAtterrissageId,
)

fun Page<Vol>.toResponse() = PageResponse(content.map { it.toResponse() }, page, size, totalElements)

fun TrafficSnapshot.toResponse() = TrafficDashboardResponse(
    volsParStatut = volsParStatut.mapKeys { it.key.name },
    departs = departs.map { it.toResponse() },
    arrivees = arrivees.map { it.toResponse() },
    pistesParEtat = pistesParEtat.mapKeys { it.key.name },
)
