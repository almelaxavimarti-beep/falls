package io.github.almelaxavimarti.falls.bateria;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Los instrumentos de una batería (decisión 005). Falls trabaja con instrumentos, no con números
 * de nota: el número solo aparece al exportar a MIDI, usando el mapa estándar General MIDI.
 */
public enum InstrumentoBateria {

    KICK(36),
    SNARE(38),
    CLAP(39),
    RIMSHOT(37),
    HAT_CERRADO(42),
    HAT_PEDAL(44),
    HAT_ABIERTO(46),
    TOM_GRAVE(45),
    TOM_MEDIO(47),
    TOM_AGUDO(50),
    CRASH(49),
    RIDE(51);

    /** Canal de batería en General MIDI: el 10, que en el archivo se guarda como 9. */
    public static final int CANAL_MIDI = 9;

    /** Notas de General MIDI que son variantes de un instrumento de Falls (para leer MIDIs de otros). */
    private static final Map<Integer, InstrumentoBateria> POR_NOTA = new HashMap<>();

    static {
        for (InstrumentoBateria instrumento : values()) {
            POR_NOTA.put(instrumento.notaGeneralMidi, instrumento);
        }
        POR_NOTA.put(35, KICK);          // bombo acústico
        POR_NOTA.put(40, SNARE);         // caja eléctrica
        POR_NOTA.put(41, TOM_GRAVE);     // tom de suelo grave
        POR_NOTA.put(43, TOM_GRAVE);     // tom de suelo agudo
        POR_NOTA.put(48, TOM_MEDIO);     // tom medio agudo
        POR_NOTA.put(52, CRASH);         // plato chino
        POR_NOTA.put(53, RIDE);          // campana del ride
        POR_NOTA.put(55, CRASH);         // splash
        POR_NOTA.put(57, CRASH);         // crash 2
        POR_NOTA.put(59, RIDE);          // ride 2
    }

    private final int notaGeneralMidi;

    InstrumentoBateria(int notaGeneralMidi) {
        this.notaGeneralMidi = notaGeneralMidi;
    }

    /** La nota con la que se escribe este instrumento en un archivo MIDI (General MIDI). */
    public int notaGeneralMidi() {
        return notaGeneralMidi;
    }

    /** El instrumento de Falls que corresponde a una nota de batería de General MIDI, si lo hay. */
    public static Optional<InstrumentoBateria> desdeNotaGeneralMidi(int nota) {
        return Optional.ofNullable(POR_NOTA.get(nota));
    }
}
