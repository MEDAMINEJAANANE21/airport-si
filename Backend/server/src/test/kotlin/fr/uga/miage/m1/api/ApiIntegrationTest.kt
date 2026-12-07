package fr.uga.miage.m1.api

import org.junit.jupiter.api.BeforeEach
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.testcontainers.service.connection.ServiceConnection
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.test.web.reactive.server.WebTestClient
import org.testcontainers.containers.PostgreSQLContainer

/**
 * Un seul conteneur Postgres pour toute la suite : le démarrer par classe de test
 * multipliait le temps d'exécution sans rien tester de plus.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
abstract class ApiIntegrationTest {

    @Autowired
    lateinit var client: WebTestClient

    @Autowired
    private lateinit var jdbc: JdbcTemplate

    @BeforeEach
    fun cleanDatabase() {
        jdbc.execute("TRUNCATE vol, avion, hangar, piste RESTART IDENTITY CASCADE")
    }

    protected fun post(uri: String, body: Any) =
        client.post().uri(uri).bodyValue(body).exchange()

    protected fun patchEtat(uri: String, etat: String) =
        client.patch().uri(uri).bodyValue(EtatRequest(etat)).exchange()

    protected fun put(uri: String) = client.put().uri(uri).exchange()

    protected fun get(uri: String) = client.get().uri(uri).exchange()

    protected fun delete(uri: String) = client.delete().uri(uri).exchange()

    companion object {
        @ServiceConnection
        @JvmStatic
        val postgres = PostgreSQLContainer<Nothing>("postgres:16-alpine").apply { start() }
    }
}
