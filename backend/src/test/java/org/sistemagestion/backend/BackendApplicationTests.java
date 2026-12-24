package org.sistemagestion.backend;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.util.TimeZone;

// Arranca la aplicacion completa contra un PostgreSQL descartable (Testcontainers).
// No depende de variables de entorno ni de servicios levantados: corre igual en CI y en local.
// Las variables de abajo tienen valores de prueba: Keycloak no se contacta al arrancar
@SpringBootTest(properties = {
        "DB_URL=overridden-by-testcontainers",
        "DB_USERNAME=overridden-by-testcontainers",
        "DB_PASSWORD=overridden-by-testcontainers",
        "KEYCLOAK_ISSUER_URI=http://localhost:1/realms/test",
        "KEYCLOAK_BASE_URL=http://localhost:1",
        "BACKEND_ADMIN_SECRET=test-secret",
        "CORS_ALLOWED_ORIGINS=http://localhost:4200",
        "INITIAL_OWNER_ID=00000000-0000-0000-0000-000000000001"
})
// Perfil propio: evita que en tu maquina se cargue application-local.yaml
@ActiveProfiles("test")
@Testcontainers
class BackendApplicationTests {

    static {
        // Postgres rechaza el alias "America/Buenos_Aires" que informa la JVM en Windows
        TimeZone.setDefault(TimeZone.getTimeZone("America/Argentina/Buenos_Aires"));
    }

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17");

    @Test
    @DisplayName("El contexto de la aplicacion arranca con las migraciones aplicadas")
    void contextLoads() {
    }
}