package fr.uga.miage.m1.domain.state

import fr.uga.miage.m1.domain.exception.InvalidTransitionException

// Redemander l'état courant ne lève pas d'erreur : un PATCH rejoué reste idempotent.
abstract class LifecycleState<E : Enum<E>>(
    private val resource: String,
    val value: E,
    private val reachable: Set<E>,
) {
    fun canTransitionTo(target: E): Boolean = target == value || target in reachable

    fun transitionTo(target: E): E {
        if (!canTransitionTo(target)) throw InvalidTransitionException(resource, value, target)
        return target
    }
}
