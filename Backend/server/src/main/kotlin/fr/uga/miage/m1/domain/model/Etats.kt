package fr.uga.miage.m1.domain.model

enum class EtatAvion { DISPONIBLE, MAINTENANCE, EN_VOL }

enum class EtatHangar { DISPONIBLE, PLEIN, MAINTENANCE }

enum class EtatPiste { LIBRE, OCCUPEE, MAINTENANCE }

enum class EtatVol { PREVU, EN_VOL, TERMINE, ANNULE }

enum class UsagePiste { DECOLLAGE, ATTERRISSAGE }
