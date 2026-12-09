package io.github.almelaxavimarti.falls.bateria;

import static io.github.almelaxavimarti.falls.bateria.InstrumentoBateria.CLAP;
import static io.github.almelaxavimarti.falls.bateria.InstrumentoBateria.HAT_CERRADO;
import static io.github.almelaxavimarti.falls.bateria.InstrumentoBateria.KICK;
import static io.github.almelaxavimarti.falls.bateria.InstrumentoBateria.SNARE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Golpes de batería y patrones: la base de lo que genera Falls. */
class GolpeYPatronTest {

    private static final int NEGRA = 960;

    // --- Golpe ---

    @Test
    void unGolpeGuardaInstrumentoTickYVelocidad() {
        Golpe golpe = new Golpe(KICK, 480, 110);

        assertEquals(KICK, golpe.instrumento());
        assertEquals(480, golpe.tick());
        assertEquals(110, golpe.velocidad());
    }

    @Test
    void unGolpeRechazaDatosImposibles() {
        assertThrows(NullPointerException.class, () -> new Golpe(null, 0, 100));
        assertThrows(IllegalArgumentException.class, () -> new Golpe(KICK, -1, 100));
        assertThrows(IllegalArgumentException.class, () -> new Golpe(KICK, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> new Golpe(KICK, 0, 128));
    }

    // --- PatronBateria ---

    @Test
    void calculaLaDuracionDelCompasYDelPatron() {
        PatronBateria cuatroCuartos = new PatronBateria(2, 4, 4, List.of());
        PatronBateria seisOctavos = new PatronBateria(1, 6, 8, List.of());

        assertEquals(3840, cuatroCuartos.ticksPorCompas());
        assertEquals(7680, cuatroCuartos.duracion());
        assertEquals(2880, seisOctavos.ticksPorCompas());       // 6 corcheas = 3 negras
        assertEquals(2880, seisOctavos.duracion());
    }

    @Test
    void ordenaLosGolpesPorTickYDespuesPorInstrumento() {
        PatronBateria patron = new PatronBateria(1, 4, 4, List.of(
                new Golpe(SNARE, 2 * NEGRA, 100),
                new Golpe(HAT_CERRADO, 0, 80),
                new Golpe(KICK, 0, 120),
                new Golpe(CLAP, 2 * NEGRA, 90)));

        assertEquals(List.of(
                new Golpe(KICK, 0, 120),
                new Golpe(HAT_CERRADO, 0, 80),
                new Golpe(SNARE, 2 * NEGRA, 100),
                new Golpe(CLAP, 2 * NEGRA, 90)), patron.golpes());
    }

    @Test
    void devuelveLosGolpesDeUnInstrumento() {
        PatronBateria patron = new PatronBateria(1, 4, 4, List.of(
                new Golpe(KICK, 0, 120),
                new Golpe(HAT_CERRADO, 0, 80),
                new Golpe(KICK, 3 * NEGRA / 2, 100)));

        assertEquals(List.of(new Golpe(KICK, 0, 120), new Golpe(KICK, 1440, 100)), patron.golpesDe(KICK));
        assertTrue(patron.golpesDe(SNARE).isEmpty());
    }

    @Test
    void laListaDeGolpesNoSePuedeCambiarDesdeFuera() {
        List<Golpe> golpes = new ArrayList<>(List.of(new Golpe(KICK, 0, 120)));
        PatronBateria patron = new PatronBateria(1, 4, 4, golpes);

        golpes.add(new Golpe(SNARE, NEGRA, 100));

        assertEquals(1, patron.golpes().size());
        assertThrows(UnsupportedOperationException.class, () -> patron.golpes().add(new Golpe(CLAP, 0, 90)));
    }

    @Test
    void rechazaUnGolpeQueSeSaleDelPatron() {
        // 1 compás de 4/4 dura 3840 ticks: el último tick válido es el 3839
        new PatronBateria(1, 4, 4, List.of(new Golpe(KICK, 3839, 100)));

        assertThrows(IllegalArgumentException.class,
                () -> new PatronBateria(1, 4, 4, List.of(new Golpe(KICK, 3840, 100))));
    }

    @Test
    void rechazaDosGolpesDelMismoInstrumentoEnElMismoTick() {
        assertThrows(IllegalArgumentException.class, () -> new PatronBateria(1, 4, 4, List.of(
                new Golpe(KICK, 0, 120), new Golpe(KICK, 0, 90))));
    }

    @Test
    void rechazaPatronesImposibles() {
        assertThrows(IllegalArgumentException.class, () -> new PatronBateria(0, 4, 4, List.of()));
        assertThrows(IllegalArgumentException.class, () -> new PatronBateria(1, 0, 4, List.of()));
        assertThrows(IllegalArgumentException.class, () -> new PatronBateria(1, 4, 3, List.of()));
        assertThrows(IllegalArgumentException.class, () -> new PatronBateria(1, 4, 0, List.of()));
        assertThrows(NullPointerException.class, () -> new PatronBateria(1, 4, 4, null));
    }
}
