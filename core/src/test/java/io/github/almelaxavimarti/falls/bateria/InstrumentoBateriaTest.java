package io.github.almelaxavimarti.falls.bateria;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;

/** Los instrumentos de batería y su traducción a notas de General MIDI (decisión 005). */
class InstrumentoBateriaTest {

    @Test
    void cadaInstrumentoTieneSuNotaDeGeneralMidi() {
        assertEquals(36, InstrumentoBateria.KICK.notaGeneralMidi());
        assertEquals(38, InstrumentoBateria.SNARE.notaGeneralMidi());
        assertEquals(39, InstrumentoBateria.CLAP.notaGeneralMidi());
        assertEquals(37, InstrumentoBateria.RIMSHOT.notaGeneralMidi());
        assertEquals(42, InstrumentoBateria.HAT_CERRADO.notaGeneralMidi());
        assertEquals(44, InstrumentoBateria.HAT_PEDAL.notaGeneralMidi());
        assertEquals(46, InstrumentoBateria.HAT_ABIERTO.notaGeneralMidi());
        assertEquals(45, InstrumentoBateria.TOM_GRAVE.notaGeneralMidi());
        assertEquals(47, InstrumentoBateria.TOM_MEDIO.notaGeneralMidi());
        assertEquals(50, InstrumentoBateria.TOM_AGUDO.notaGeneralMidi());
        assertEquals(49, InstrumentoBateria.CRASH.notaGeneralMidi());
        assertEquals(51, InstrumentoBateria.RIDE.notaGeneralMidi());
    }

    @Test
    void hayDoceInstrumentosYCadaUnoConUnaNotaDistinta() {
        Set<Integer> notas = new HashSet<>();
        for (InstrumentoBateria instrumento : InstrumentoBateria.values()) {
            notas.add(instrumento.notaGeneralMidi());
        }

        assertEquals(12, InstrumentoBateria.values().length);
        assertEquals(12, notas.size(), "dos instrumentos no pueden compartir nota al exportar");
    }

    @Test
    void laBateriaVaPorElCanal10() {
        assertEquals(9, InstrumentoBateria.CANAL_MIDI);   // en el archivo se cuenta desde 0
    }

    @Test
    void cadaNotaPropiaSeTraduceDeVueltaAlMismoInstrumento() {
        for (InstrumentoBateria instrumento : InstrumentoBateria.values()) {
            assertEquals(Optional.of(instrumento),
                    InstrumentoBateria.desdeNotaGeneralMidi(instrumento.notaGeneralMidi()), instrumento.name());
        }
    }

    @Test
    void lasVariantesDeGeneralMidiSeAgrupanEnElInstrumentoMasParecido() {
        assertEquals(Optional.of(InstrumentoBateria.KICK), InstrumentoBateria.desdeNotaGeneralMidi(35));
        assertEquals(Optional.of(InstrumentoBateria.SNARE), InstrumentoBateria.desdeNotaGeneralMidi(40));
        assertEquals(Optional.of(InstrumentoBateria.TOM_GRAVE), InstrumentoBateria.desdeNotaGeneralMidi(41));
        assertEquals(Optional.of(InstrumentoBateria.TOM_GRAVE), InstrumentoBateria.desdeNotaGeneralMidi(43));
        assertEquals(Optional.of(InstrumentoBateria.TOM_MEDIO), InstrumentoBateria.desdeNotaGeneralMidi(48));
        assertEquals(Optional.of(InstrumentoBateria.CRASH), InstrumentoBateria.desdeNotaGeneralMidi(52));
        assertEquals(Optional.of(InstrumentoBateria.RIDE), InstrumentoBateria.desdeNotaGeneralMidi(53));
        assertEquals(Optional.of(InstrumentoBateria.CRASH), InstrumentoBateria.desdeNotaGeneralMidi(55));
        assertEquals(Optional.of(InstrumentoBateria.CRASH), InstrumentoBateria.desdeNotaGeneralMidi(57));
        assertEquals(Optional.of(InstrumentoBateria.RIDE), InstrumentoBateria.desdeNotaGeneralMidi(59));
    }

    @Test
    void unaNotaQueNoEsDeBateriaNoDaNingunInstrumento() {
        assertTrue(InstrumentoBateria.desdeNotaGeneralMidi(60).isEmpty(), "Do4 no es un instrumento de batería");
        assertTrue(InstrumentoBateria.desdeNotaGeneralMidi(0).isEmpty());
        assertTrue(InstrumentoBateria.desdeNotaGeneralMidi(-1).isEmpty());
        assertTrue(InstrumentoBateria.desdeNotaGeneralMidi(128).isEmpty());
    }
}
