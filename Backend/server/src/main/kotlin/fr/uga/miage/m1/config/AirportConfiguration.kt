package fr.uga.miage.m1.config

import fr.uga.miage.m1.domain.event.DomainEventPublisher
import fr.uga.miage.m1.domain.factory.VolFactory
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.ApplicationEventPublisher
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.web.servlet.config.annotation.CorsRegistry
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer

@ConfigurationProperties(prefix = "airport.cors")
data class CorsProperties(val allowedOrigins: List<String> = emptyList())

@Configuration
@EnableConfigurationProperties(CorsProperties::class)
class AirportConfiguration {

    @Bean
    fun volFactory() = VolFactory()

    // Adapter : le domaine publie ses événements sans connaître Spring.
    @Bean
    fun domainEventPublisher(spring: ApplicationEventPublisher) = DomainEventPublisher { spring.publishEvent(it) }

    @Bean
    fun corsConfigurer(cors: CorsProperties) = object : WebMvcConfigurer {
        override fun addCorsMappings(registry: CorsRegistry) {
            if (cors.allowedOrigins.isEmpty()) return
            registry.addMapping("/api/**")
                .allowedOrigins(*cors.allowedOrigins.toTypedArray())
                .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE")
        }
    }
}
