package fr.uga.miage.m1.domain.exception

sealed class DomainException(message: String) : RuntimeException(message)

class ResourceNotFoundException(resource: String, id: Any) :
    DomainException("$resource $id introuvable")

class ResourceAlreadyExistsException(resource: String, id: Any) :
    DomainException("$resource $id existe déjà")

class InvalidTransitionException(resource: String, from: Enum<*>, to: Enum<*>) :
    DomainException("$resource : passage de $from à $to interdit")

class BusinessRuleException(message: String) : DomainException(message)

class InvalidDataException(message: String) : DomainException(message)
