package org.sistemagestion.backend.common;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.sistemagestion.backend.exception.InvalidRequestException;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.*;

@DisplayName("DateRange")
class DateRangeTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 2);

    @Nested
    @DisplayName("resolve()")
    class ResolveTests {

        @Test
        @DisplayName("Sin fechas, devuelve los ultimos 7 dias hasta hoy")
        void resolveDefaultsToTheLastSevenDays() {

            // Arrange: no se envia ni 'desde' ni 'hasta'

            // Act
            DateRange range = DateRange.resolve(null, null, TODAY);

            // Assert
            assertThat(range.to()).isEqualTo(TODAY);
            assertThat(range.from()).isEqualTo(LocalDate.of(2026, 11, 26));
        }

        @Test
        @DisplayName("Solo con 'hasta', devuelve los 7 dias que terminan en esa fecha")
        void resolveDefaultsFromRelativeToTo() {

            // Arrange
            LocalDate to = LocalDate.of(2026, 10, 10);

            // Act
            DateRange range = DateRange.resolve(null, to, TODAY);

            // Assert
            assertThat(range.from()).isEqualTo(LocalDate.of(2026, 10, 4));
            assertThat(range.to()).isEqualTo(to);
        }

        @Test
        @DisplayName("Un solo dia es un rango valido")
        void resolveAcceptsASingleDay() {

            // Arrange
            LocalDate day = LocalDate.of(2026, 10, 10);

            // Act
            DateRange range = DateRange.resolve(day, day, TODAY);

            // Assert
            assertThat(range).isEqualTo(new DateRange(day, day));
        }

        @Test
        @DisplayName("Acepta exactamente 366 dias, contando el primero y el ultimo")
        void resolveAcceptsTheMaximumRange() {

            // Arrange: 2024 es bisiesto, del 1/1 al 31/12 son 366 dias
            LocalDate from = LocalDate.of(2024, 1, 1);
            LocalDate to = LocalDate.of(2024, 12, 31);

            // Act
            DateRange range = DateRange.resolve(from, to, TODAY);

            // Assert
            assertThat(range).isEqualTo(new DateRange(from, to));
        }

        @Test
        @DisplayName("Rechaza un rango de 367 dias")
        void resolveRejectsOneDayOverTheMaximum() {

            // Arrange: un dia mas que el maximo
            LocalDate from = LocalDate.of(2024, 1, 1);
            LocalDate to = LocalDate.of(2025, 1, 1);

            // Act
            Throwable thrown = catchThrowable(() -> DateRange.resolve(from, to, TODAY));

            // Assert
            assertThat(thrown)
                    .isInstanceOf(InvalidRequestException.class)
                    .hasMessage("El rango de fechas no puede superar los 366 días.");
        }

        @Test
        @DisplayName("Rechaza un 'desde' muy antiguo sin 'hasta', porque 'hasta' toma el dia de hoy")
        void resolveRejectsAnOldFromWithoutTo() {

            // Arrange: 'desde' hace dos años y sin 'hasta'
            LocalDate from = TODAY.minusYears(2);

            // Act
            Throwable thrown = catchThrowable(() -> DateRange.resolve(from, null, TODAY));

            // Assert
            assertThat(thrown).isInstanceOf(InvalidRequestException.class);
        }

        @Test
        @DisplayName("Rechaza un 'desde' posterior al 'hasta'")
        void resolveRejectsFromAfterTo() {

            // Arrange
            LocalDate from = LocalDate.of(2026, 10, 11);
            LocalDate to = LocalDate.of(2026, 10, 10);

            // Act
            Throwable thrown = catchThrowable(() -> DateRange.resolve(from, to, TODAY));

            // Assert
            assertThat(thrown)
                    .isInstanceOf(InvalidRequestException.class)
                    .hasMessage("La fecha «desde» no puede ser posterior a la fecha «hasta».");
        }
    }
}
