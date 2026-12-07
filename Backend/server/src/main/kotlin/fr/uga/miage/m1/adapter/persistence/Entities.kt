package fr.uga.miage.m1.adapter.persistence

import fr.uga.miage.m1.domain.model.EtatAvion
import fr.uga.miage.m1.domain.model.EtatHangar
import fr.uga.miage.m1.domain.model.EtatPiste
import fr.uga.miage.m1.domain.model.EtatVol
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.LocalDateTime

// Les relations sont gardées sous forme d'identifiants (clés étrangères en base) :
// pas de chargement en cascade ni de N+1, le domaine ne manipule que des ids.

@Entity
@Table(name = "hangar")
class HangarEntity(
    @Id
    var identifier: String,
    var capacite: Int,
    @Enumerated(EnumType.STRING)
    var etat: EtatHangar,
)

@Entity
@Table(name = "avion")
class AvionEntity(
    @Id
    var immatriculation: String,
    var type: String,
    var capacite: Int,
    @Enumerated(EnumType.STRING)
    var etat: EtatAvion,
    @Column(name = "hangar_id")
    var hangarId: String?,
)

@Entity
@Table(name = "piste")
class PisteEntity(
    @Id
    var identifier: String,
    var longueur: Int,
    @Enumerated(EnumType.STRING)
    var etat: EtatPiste,
)

@Entity
@Table(name = "vol")
class VolEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long?,
    var origine: String,
    var destination: String,
    @Column(name = "heure_depart")
    var heureDepart: LocalDateTime,
    @Column(name = "heure_arrivee")
    var heureArrivee: LocalDateTime,
    @Enumerated(EnumType.STRING)
    var statut: EtatVol,
    @Column(name = "avion_id")
    var avionId: String,
    @Column(name = "piste_decollage_id")
    var pisteDecollageId: String?,
    @Column(name = "piste_atterrissage_id")
    var pisteAtterrissageId: String?,
)
