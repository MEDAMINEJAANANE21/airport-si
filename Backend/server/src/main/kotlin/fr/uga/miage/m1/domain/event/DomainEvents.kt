package fr.uga.miage.m1.domain.event

sealed interface DomainEvent

data class VolDecolle(val volId: Long, val avionId: String) : DomainEvent

data class VolTermine(val volId: Long, val avionId: String, val pistes: Set<String>) : DomainEvent

data class VolAnnule(val volId: Long, val pistes: Set<String>) : DomainEvent

data class AvionEntreAuHangar(val avionId: String, val hangarId: String) : DomainEvent

data class AvionSortiDuHangar(val avionId: String, val hangarId: String) : DomainEvent

fun interface DomainEventPublisher {
    fun publish(event: DomainEvent)
}
