package fr.uga.miage.m1.api

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.format.annotation.DateTimeFormat.ISO
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseStatus
import java.time.LocalDateTime

@Tag(name = "Avions")
@RequestMapping("/api/avions")
interface AvionEndpoints {

    @GetMapping
    fun list(@RequestParam(required = false) etat: String?): List<AvionResponse>

    @GetMapping("/{immatriculation}")
    fun get(@PathVariable immatriculation: String): AvionResponse

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun create(@Valid @RequestBody request: AvionRequest): AvionResponse

    @PatchMapping("/{immatriculation}/etat")
    fun changeEtat(@PathVariable immatriculation: String, @Valid @RequestBody request: EtatRequest): AvionResponse

    @Operation(summary = "Range l'avion dans un hangar (ou le change de hangar)")
    @PutMapping("/{immatriculation}/hangar/{hangarId}")
    fun parkIn(@PathVariable immatriculation: String, @PathVariable hangarId: String): AvionResponse

    @Operation(summary = "Sort l'avion de son hangar")
    @DeleteMapping("/{immatriculation}/hangar")
    fun leaveHangar(@PathVariable immatriculation: String): AvionResponse

    @DeleteMapping("/{immatriculation}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun delete(@PathVariable immatriculation: String)
}

@Tag(name = "Hangars")
@RequestMapping("/api/hangars")
interface HangarEndpoints {

    @GetMapping
    fun list(@RequestParam(required = false) etat: String?): List<HangarResponse>

    @GetMapping("/{identifier}")
    fun get(@PathVariable identifier: String): HangarResponse

    @GetMapping("/{identifier}/avions")
    fun avions(@PathVariable identifier: String): List<AvionResponse>

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun create(@Valid @RequestBody request: HangarRequest): HangarResponse

    @Operation(summary = "Passe le hangar en maintenance ou le rend disponible (PLEIN est calculé)")
    @PatchMapping("/{identifier}/etat")
    fun changeEtat(@PathVariable identifier: String, @Valid @RequestBody request: EtatRequest): HangarResponse

    @DeleteMapping("/{identifier}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun delete(@PathVariable identifier: String)
}

@Tag(name = "Pistes")
@RequestMapping("/api/pistes")
interface PisteEndpoints {

    @GetMapping
    fun list(@RequestParam(required = false) etat: String?): List<PisteResponse>

    @GetMapping("/{identifier}")
    fun get(@PathVariable identifier: String): PisteResponse

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun create(@Valid @RequestBody request: PisteRequest): PisteResponse

    @Operation(summary = "Passe la piste en maintenance ou la libère (OCCUPEE vient de l'affectation d'un vol)")
    @PatchMapping("/{identifier}/etat")
    fun changeEtat(@PathVariable identifier: String, @Valid @RequestBody request: EtatRequest): PisteResponse

    @DeleteMapping("/{identifier}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun delete(@PathVariable identifier: String)
}

@Tag(name = "Planning des pistes")
@RequestMapping("/api/planning")
interface PlanningEndpoints {

    @Operation(summary = "Vols actifs d'une piste, éventuellement sur une période")
    @GetMapping("/pistes/{pisteId}")
    fun planning(
        @PathVariable pisteId: String,
        @RequestParam(required = false) @DateTimeFormat(iso = ISO.DATE_TIME) debut: LocalDateTime?,
        @RequestParam(required = false) @DateTimeFormat(iso = ISO.DATE_TIME) fin: LocalDateTime?,
    ): List<VolResponse>

    @Operation(summary = "Pistes libres sur une période, marge de 15 min incluse")
    @GetMapping("/pistes-disponibles")
    fun availablePistes(
        @RequestParam @DateTimeFormat(iso = ISO.DATE_TIME) debut: LocalDateTime,
        @RequestParam @DateTimeFormat(iso = ISO.DATE_TIME) fin: LocalDateTime,
    ): List<String>

    @GetMapping("/pistes/{pisteId}/disponibilite")
    fun isAvailable(
        @PathVariable pisteId: String,
        @RequestParam @DateTimeFormat(iso = ISO.DATE_TIME) debut: LocalDateTime,
        @RequestParam @DateTimeFormat(iso = ISO.DATE_TIME) fin: LocalDateTime,
    ): Boolean
}

@Tag(name = "Vols")
@RequestMapping("/api/vols")
interface VolEndpoints {

    @GetMapping
    fun list(
        @RequestParam(required = false) statut: String?,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "50") size: Int,
    ): PageResponse<VolResponse>

    @GetMapping("/{id}")
    fun get(@PathVariable id: Long): VolResponse

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun create(@Valid @RequestBody request: VolRequest): VolResponse

    @PatchMapping("/{id}/horaire")
    fun reschedule(@PathVariable id: Long, @Valid @RequestBody request: HoraireRequest): VolResponse

    @Operation(summary = "PREVU → EN_VOL → TERMINE, ou PREVU → ANNULE")
    @PatchMapping("/{id}/statut")
    fun changeStatut(@PathVariable id: Long, @Valid @RequestBody request: EtatRequest): VolResponse

    @Operation(summary = "Affecte une piste : usage = decollage ou atterrissage")
    @PutMapping("/{id}/pistes/{usage}/{pisteId}")
    fun assignPiste(@PathVariable id: Long, @PathVariable usage: String, @PathVariable pisteId: String): VolResponse

    @DeleteMapping("/{id}/pistes/{usage}")
    fun releasePiste(@PathVariable id: Long, @PathVariable usage: String): VolResponse

    @Operation(summary = "Supprime un vol annulé")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun delete(@PathVariable id: Long)
}

@Tag(name = "Trafic")
@RequestMapping("/api/trafic")
interface TrafficEndpoints {

    @GetMapping
    fun dashboard(): TrafficDashboardResponse

    @GetMapping("/departs")
    fun departures(): List<VolResponse>

    @GetMapping("/arrivees")
    fun arrivals(): List<VolResponse>
}
