package fr.uga.miage.m1.api

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Positive
import jakarta.validation.constraints.Size
import java.time.LocalDateTime

data class AvionRequest(
    @field:NotBlank @field:Size(max = 20) val immatriculation: String,
    @field:NotBlank @field:Size(max = 100) val type: String,
    @field:Positive val capacite: Int,
)

data class AvionResponse(
    val immatriculation: String,
    val type: String,
    val capacite: Int,
    val etat: String,
    val hangarId: String?,
)

data class HangarRequest(
    @field:NotBlank @field:Size(max = 20) val identifier: String,
    @field:Positive val capacite: Int,
)

data class HangarResponse(
    val identifier: String,
    val capacite: Int,
    val etat: String,
)

data class PisteRequest(
    @field:NotBlank @field:Size(max = 20) val identifier: String,
    @field:Positive val longueur: Int,
)

data class PisteResponse(
    val identifier: String,
    val longueur: Int,
    val etat: String,
)

data class EtatRequest(@field:NotBlank val etat: String)

data class VolRequest(
    @field:NotBlank @field:Size(max = 10) val origine: String,
    @field:NotBlank @field:Size(max = 10) val destination: String,
    @field:NotNull val heureDepart: LocalDateTime,
    @field:NotNull val heureArrivee: LocalDateTime,
    @field:NotBlank val avionImmatriculation: String,
)

data class HoraireRequest(
    @field:NotNull val heureDepart: LocalDateTime,
    @field:NotNull val heureArrivee: LocalDateTime,
)

data class VolResponse(
    val id: Long,
    val origine: String,
    val destination: String,
    val heureDepart: LocalDateTime,
    val heureArrivee: LocalDateTime,
    val statut: String,
    val avionImmatriculation: String,
    val pisteDecollageId: String?,
    val pisteAtterrissageId: String?,
)

data class PageResponse<T>(
    val content: List<T>,
    val page: Int,
    val size: Int,
    val totalElements: Long,
)

data class TrafficDashboardResponse(
    val volsParStatut: Map<String, Long>,
    val departs: List<VolResponse>,
    val arrivees: List<VolResponse>,
    val pistesParEtat: Map<String, List<String>>,
)
