package fr.uga.miage.m1.adapter.persistence

import fr.uga.miage.m1.domain.model.Avion
import fr.uga.miage.m1.domain.model.Hangar
import fr.uga.miage.m1.domain.model.Piste
import fr.uga.miage.m1.domain.model.Vol

fun Hangar.toEntity() = HangarEntity(identifier, capacite, etat)

fun HangarEntity.toDomain() = Hangar(identifier, capacite, etat)

fun Avion.toEntity() = AvionEntity(immatriculation, type, capacite, etat, hangarId)

fun AvionEntity.toDomain() = Avion(immatriculation, type, capacite, etat, hangarId)

fun Piste.toEntity() = PisteEntity(identifier, longueur, etat)

fun PisteEntity.toDomain() = Piste(identifier, longueur, etat)

fun Vol.toEntity() = VolEntity(
    id = id,
    origine = origine,
    destination = destination,
    heureDepart = heureDepart,
    heureArrivee = heureArrivee,
    statut = statut,
    avionId = avionId,
    pisteDecollageId = pisteDecollageId,
    pisteAtterrissageId = pisteAtterrissageId,
)

fun VolEntity.toDomain() = Vol(
    id = id,
    origine = origine,
    destination = destination,
    heureDepart = heureDepart,
    heureArrivee = heureArrivee,
    avionId = avionId,
    statut = statut,
    pisteDecollageId = pisteDecollageId,
    pisteAtterrissageId = pisteAtterrissageId,
)
