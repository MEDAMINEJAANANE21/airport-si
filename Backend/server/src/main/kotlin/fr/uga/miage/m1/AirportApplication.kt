package fr.uga.miage.m1

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class AirportApplication

fun main(args: Array<String>) {
    runApplication<AirportApplication>(*args)
}
