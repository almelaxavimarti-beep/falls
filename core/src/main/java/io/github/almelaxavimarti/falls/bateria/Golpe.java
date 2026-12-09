package io.github.almelaxavimarti.falls.bateria;

import java.util.Objects;

/**
 * Un golpe de batería: qué instrumento suena, cuándo (en ticks desde el principio del patrón,
 * a 960 por negra) y con qué fuerza (velocidad MIDI, 1-127).
 */
public record Golpe(InstrumentoBateria instrumento, long tick, int velocidad) {

    public Golpe {
        Objects.requireNonNull(instrumento, "El instrumento no puede ser null");
        if (tick < 0) {
            throw new IllegalArgumentException("Tick negativo: " + tick);
        }
        if (velocidad < 1 || velocidad > 127) {
            throw new IllegalArgumentException("Velocidad fuera de rango (1-127): " + velocidad);
        }
    }
}