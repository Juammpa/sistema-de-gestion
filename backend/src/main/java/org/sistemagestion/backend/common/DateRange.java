package org.sistemagestion.backend.common;

import org.sistemagestion.backend.exception.InvalidRequestException;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

// Rango de fechas de los filtros 'desde' / 'hasta' (ambos inclusive)
public record DateRange(LocalDate from, LocalDate to) {

    // Sin 'desde', se muestran los ultimos 7 dias hasta 'hasta'
    public static final int DEFAULT_DAYS = 7;

    // Maximo de dias que se pueden pedir, contando el primero y el ultimo (un año, incluso bisiesto)
    public static final int MAX_DAYS = 366;

    public static DateRange resolve(LocalDate from, LocalDate to) {
        return resolve(from, to, LocalDate.now());
    }

    // 'today' se recibe para poder probar los valores por defecto sin depender del reloj
    public static DateRange resolve(LocalDate from, LocalDate to, LocalDate today) {

        LocalDate end = to != null ? to : today;
        LocalDate start = from != null ? from : end.minusDays(DEFAULT_DAYS - 1);

        // 'Desde' no puede ser mayor que 'Hasta'
        if (start.isAfter(end)) {
            throw new InvalidRequestException("La fecha «desde» no puede ser posterior a la fecha «hasta».");
        }

        // Un rango sin limite obliga a leer y armar todo el historial en una sola respuesta
        if (ChronoUnit.DAYS.between(start, end) + 1 > MAX_DAYS) {
            throw new InvalidRequestException("El rango de fechas no puede superar los " + MAX_DAYS + " días.");
        }

        return new DateRange(start, end);
    }
}
