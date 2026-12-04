package io.github.almelaxavimarti.falls.midi;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.almelaxavimarti.falls.modelo.CambioCompas;
import io.github.almelaxavimarti.falls.modelo.CambioTempo;
import io.github.almelaxavimarti.falls.modelo.CambioTonalidad;
import io.github.almelaxavimarti.falls.modelo.Cancion;
import io.github.almelaxavimarti.falls.modelo.Controlador;
import io.github.almelaxavimarti.falls.modelo.Nota;
import io.github.almelaxavimarti.falls.modelo.Pista;
import io.github.almelaxavimarti.falls.modelo.Rol;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Los MIDIs de prueba complejos (07, 08 y 09): jazz con tresillos y pedal, trap en formato 0
 * con running status, batería y pitch bend, y un vals en 3/4 que cambia de tonalidad y de tempo.
 * Las posiciones y lo que debería detectar el corrector están en midi/LEEME.md.
 */
class MidisComplejosTest {

    private static final int COMPAS_4_4 = 4 * Cancion.TICKS_POR_NEGRA;
    private static final int COMPAS_3_4 = 3 * Cancion.TICKS_POR_NEGRA;

    private final LectorMidi lector = new LectorMidiEstandar();
    private final EscritorMidi escritor = new EscritorMidiEstandar();

    private Cancion leer(String nombre) {
        try (InputStream entrada = getClass().getResourceAsStream("/midi/" + nombre)) {
            if (entrada == null) {
                throw new AssertionError("No se encuentra el MIDI de prueba " + nombre);
            }
            return lector.leer(entrada.readAllBytes());
        } catch (IOException e) {
            throw new AssertionError("No debería fallar: " + e.getMessage(), e);
        }
    }

    @Test
    void jazzConTresillosPedalYTresPistas() {
        Cancion cancion = leer("07_jazz_ii_v_i_si_bemol.mid");

        assertEquals(List.of(CambioTempo.desdeMicrosegundos(0, 454_545)), cancion.tempos());
        assertEquals(List.of(new CambioTonalidad(0, -2, false)), cancion.tonalidades());   // Si bemol mayor
        assertEquals(List.of("Melodía", "Piano", "Contrabajo"),
                cancion.pistas().stream().map(Pista::nombre).toList());

        Pista melodia = cancion.pistas().get(0);
        assertEquals(36, melodia.notas().size());
        assertEquals(new Nota(74, 0, 960, 88, 0), melodia.notas().get(0));        // Re5, la novena de Dom7
        // Tresillos de corchea a 480 ticks: 320 + 160 ticks a 960. Compás 1, tiempo 2: Do5 y Si bemol 4
        assertEquals(new Nota(72, 960, 640, 70, 0), melodia.notas().get(1));
        assertEquals(new Nota(70, 1600, 320, 62, 0), melodia.notas().get(2));

        Pista piano = cancion.pistas().get(1);
        assertEquals(60, piano.notas().size());
        assertEquals(16, piano.controladores().size(), "pedal pisado y levantado en los 8 compases");
        assertTrue(piano.controladores().stream().allMatch(c -> c.numero() == Controlador.SUSTAIN));

        assertEquals(29, cancion.pistas().get(2).notas().size());
    }

    @Test
    void trapEnFormato0SeSeparaEnMelodia808YBateria() {
        Cancion cancion = leer("08_trap_fa_sostenido_menor_96ppq_formato0.mid");

        assertEquals(List.of(CambioTempo.desdeMicrosegundos(0, 428_571)), cancion.tempos());
        assertEquals(List.of(new CambioTonalidad(0, 3, true)), cancion.tonalidades());     // Fa sostenido menor
        assertEquals(3, cancion.pistas().size());

        Pista melodia = cancion.pistas().get(0);
        Pista bajo808 = cancion.pistas().get(1);
        Pista bateria = cancion.pistas().get(2);
        assertEquals("Canal 1", melodia.nombre());
        assertEquals(40, melodia.notas().size());
        assertEquals(24, bajo808.notas().size());
        assertEquals("Canal 10", bateria.nombre());
        assertEquals(Rol.BATERIA, bateria.rol());
        assertEquals(118, bateria.notas().size());

        // El deslizamiento del 808: 9 pasos de rueda hacia arriba en el compás 6 y vuelta al centro
        assertEquals(10, bajo808.bends().size());
        assertEquals(5 * COMPAS_4_4 + 3 * 960 + 480, bajo808.bends().get(0).tick());
        assertEquals(16383, bajo808.bends().get(8).valor());
        assertEquals(8192, bajo808.bends().get(9).valor());

        // Redoble de fusas al final del compás 2: Charles cerrado (42) cada 120 ticks
        List<Long> redoble = bateria.notas().stream()
                .filter(n -> n.altura() == 42 && n.inicio() >= COMPAS_4_4 + 3 * 960 + 480 && n.inicio() < 2 * COMPAS_4_4)
                .map(Nota::inicio).toList();
        long inicioRedoble = COMPAS_4_4 + 3 * 960 + 480;
        assertEquals(List.of(inicioRedoble, inicioRedoble + 120, inicioRedoble + 240, inicioRedoble + 360), redoble);
    }

    @Test
    void valsEn3x4QueModulaYFrena() {
        Cancion cancion = leer("09_mi_menor_3x4_modula_a_sol.mid");

        assertEquals(List.of(new CambioCompas(0, 3, 4)), cancion.compases());
        assertEquals(List.of(
                new CambioTonalidad(0, 1, true),                       // Mi menor
                new CambioTonalidad(8 * COMPAS_3_4, 1, false)), cancion.tonalidades());   // Sol mayor en 9:1
        assertEquals(List.of(
                CambioTempo.desdeMicrosegundos(0, 714_286),            // 84 bpm
                CambioTempo.desdeMicrosegundos(10 * COMPAS_3_4, 789_474),   // 76 bpm en 11:1
                CambioTempo.desdeMicrosegundos(11 * COMPAS_3_4, 909_091)),  // 66 bpm en 12:1
                cancion.tempos());

        List<Nota> melodia = cancion.pistas().get(0).notas();
        assertEquals(29, melodia.size());
        // Error colocado a propósito en 5:1: Fa5 (fuera de la escala de Mi menor), blanca
        Nota fa = melodia.stream().filter(n -> n.inicio() == 4 * COMPAS_3_4).findFirst().orElseThrow();
        assertEquals(77, fa.altura());
        assertEquals(2 * 960 - 1, fa.duracion());
        assertEquals(39, cancion.pistas().get(1).notas().size());
    }

    @Test
    void losTresSeEscribenYSeReleenIgual() throws ArchivoMidiCorruptoException {
        for (String nombre : List.of("07_jazz_ii_v_i_si_bemol.mid",
                "08_trap_fa_sostenido_menor_96ppq_formato0.mid", "09_mi_menor_3x4_modula_a_sol.mid")) {
            Cancion leida = leer(nombre);
            assertEquals(leida, lector.leer(escritor.escribir(leida)), nombre);
        }
    }
}
