package fr.uga.miage.m1.domain.specification

fun interface Specification<T> {
    fun isSatisfiedBy(candidate: T): Boolean

    infix fun and(other: Specification<T>): Specification<T> =
        Specification { isSatisfiedBy(it) && other.isSatisfiedBy(it) }

    infix fun or(other: Specification<T>): Specification<T> =
        Specification { isSatisfiedBy(it) || other.isSatisfiedBy(it) }

    operator fun not(): Specification<T> = Specification { !isSatisfiedBy(it) }
}
