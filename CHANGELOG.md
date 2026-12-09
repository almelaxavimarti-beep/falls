# Changelog

Todos los cambios importantes de Falls se apuntan aquí.
Formato basado en [Keep a Changelog](https://keepachangelog.com/es-ES/1.1.0/); versiones según [SemVer](https://semver.org/lang/es/).

## [Sin publicar]

### Añadido
- Estructura Gradle multimódulo (`core` y `desktop`) con wrapper de Gradle 9.8.2, Java 25 y JUnit 5.
- README con descripción, requisitos y cómo compilar.
- Registro de decisiones en `docs/decisiones/` (001-011).
- Integración continua con GitHub Actions: compila y pasa los tests en cada PR.
- Decisiones 012-016: lector MIDI propio, análisis con contexto, estándar de calidad, dónde vive la teoría y sin servidor.
- Modelo musical en `core`: `Nota`, `Pista`, `Cancion` y eventos (tempo, compás, tonalidad, controladores, pitch bend), con validaciones y listas inmutables. Cobertura de tests medida con JaCoCo (mínimo 90 %).
- Primera parte del lector MIDI propio (decisión 012): interfaces `LectorMidi` y `EscritorMidi`, `LectorBytes` (números big-endian, texto ASCII, cantidades de longitud variable) y lectura de la cabecera `MThd` con errores que indican el byte del problema.
- Lectura de pistas MIDI (`LectorPista`): eventos de canal y metaeventos con su tick absoluto, running status, SysEx ignorados y errores con la posición del byte.
- Conversión de eventos MIDI al modelo (`ConversorPista`): notas con su duración (incluidas solapadas, sin final y de duración cero), controladores, pitch bend, nombre, tempo, compás y tonalidad, todo pasado a 960 ticks por negra.
- Lector MIDI completo (`LectorMidiEstandar`): lee archivos de formato 0 y 1, salta bloques desconocidos, separa el formato 0 en una pista por canal y junta los cambios de tempo, compás y tonalidad ordenados. Tests con los 6 MIDIs de prueba.
- `EscritorBytes`: escribe números big-endian, textos ASCII y cantidades de longitud variable (lo contrario de `LectorBytes`).
- Escritor MIDI propio (`EscritorMidiEstandar`): formato 1 a 960 ticks por negra con pista de tempo; escribir y releer da la misma canción (probado también con los 6 MIDIs de prueba).
- Tests de propiedades con canciones al azar (decisión 017) y arreglo de dos fallos del lector con archivos corruptos: una cabecera o un fin de pista con longitudes imposibles hacían retroceder al lector.
- - MIDIs de prueba complejos (07 jazz, 08 trap en formato 0, 09 vals en 3/4 que modula) con sus tests y lo que debe detectar el corrector en cada uno.
- Decisión 018: Falls en tres capas (producto, investigación e ingeniería visible) y generador de baterías aprendido como línea de investigación.
- Decisión 019: en inglés lo que se ve desde fuera (README, web, informe); en español la documentación de trabajo.
- Instrumentos de batería (`InstrumentoBateria`): 12 instrumentos con su nota de General MIDI y traducción desde las variantes de General MIDI (decisión 005).
- Golpes y patrones de batería (`Golpe`, `PatronBateria`): instrumento, tick y velocidad; patrón con su compás, golpes ordenados y validados.