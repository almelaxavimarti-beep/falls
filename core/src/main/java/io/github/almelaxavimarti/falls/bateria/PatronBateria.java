package io.github.almelaxavimarti.falls.bateria;

import io.github.almelaxavimarti.falls.modelo.Cancion;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * Un patrón de batería: unos compases de un compás dado (por ejemplo 2 compases de 4/4) y los
 * golpes que suenan en ellos, ordenados por tick y, en el mismo tick, por instrumento.
 */
public record PatronBateria(int compases, int numerador, int denominador, List<Golpe> golpes) {

    public PatronBateria {
        if (compases < 1) {
            throw new IllegalArgumentException("Un patrón tiene al menos 1 compás: " + compases);
        }
        if (numerador < 1) {
            throw new IllegalArgumentException("Numerador imposible: " + numerador);
        }
        if (denominador < 1 || Integer.bitCount(denominador) != 1) {
            throw new IllegalArgumentException("El denominador tiene que ser una potencia de 2: " + denominador);
        }
        Objects.requireNonNull(golpes, "La lista de golpes no puede ser null");

        List<Golpe> ordenados = new ArrayList<>(golpes);
        ordenados.sort(Comparator.comparingLong(Golpe::tick).thenComparing(Golpe::instrumento));

        long duracion = (long) compases * numerador * 4 * Cancion.TICKS_POR_NEGRA / denominador;
        for (int i = 0; i < ordenados.size(); i++) {
            Golpe golpe = ordenados.get(i);
            if (golpe.tick() >= duracion) {
                throw new IllegalArgumentException("Golpe fuera del patrón: tick " + golpe.tick()
                        + ", el patrón dura " + duracion);
            }
            if (i > 0) {
                Golpe anterior = ordenados.get(i - 1);
                if (anterior.tick() == golpe.tick() && anterior.instrumento() == golpe.instrumento()) {
                    throw new IllegalArgumentException("Dos golpes de " + golpe.instrumento()
                            + " en el mismo tick: " + golpe.tick());
                }
            }
        }
        golpes = List.copyOf(ordenados);
    }

    /** Cuántos ticks dura un compás (4/4 a 960 por negra: 3840). */
    public long ticksPorCompas() {
        return (long) numerador * 4 * Cancion.TICKS_POR_NEGRA / denominador;
    }

    /** Cuántos ticks dura el patrón entero. */
    public long duracion() {
        return compases * ticksPorCompas();
    }

    /** Los golpes de un instrumento, en orden. */
    public List<Golpe> golpesDe(InstrumentoBateria instrumento) {
        return golpes.stream().filter(g -> g.instrumento() == instrumento).toList();
    }
}