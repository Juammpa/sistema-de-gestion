package org.sistemagestion.backend.exception;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.ServletWebRequest;

import java.net.URI;

import static org.assertj.core.api.Assertions.*;

@DisplayName("GlobalControllerAdvice")
class GlobalControllerAdviceTest {

    private final GlobalControllerAdvice advice = new GlobalControllerAdvice();

    @Nested
    @DisplayName("handleInvalidRequest()")
    class HandleInvalidRequestTests {

        @Test
        @DisplayName("Responde 400 con el mismo formato que las demas solicitudes invalidas y el mensaje para el usuario")
        void handleInvalidRequestReturnsBadRequestProblem() {

            // Arrange
            InvalidRequestException ex = new InvalidRequestException("El rango de fechas no puede superar los 366 días.");
            ServletWebRequest request = new ServletWebRequest(new MockHttpServletRequest("GET", "/api/cash"));

            // Act
            ProblemDetail problem = advice.handleInvalidRequest(ex, request);

            // Assert
            assertThat(problem.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
            assertThat(problem.getTitle()).isEqualTo("Solicitud inválida");
            assertThat(problem.getType()).isEqualTo(URI.create("https://api.sistema_gestion/errors/bad-request"));
            assertThat(problem.getDetail()).isEqualTo("El rango de fechas no puede superar los 366 días.");
        }
    }
}
