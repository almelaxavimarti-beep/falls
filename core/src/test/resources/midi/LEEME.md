# MIDIs de prueba de Falls

Generados el 28/10/2026 para probar el lector MIDI (Ciclo 1) y las reglas del corrector (Ciclos 3 y 5).
Cada archivo tiene errores colocados a propósito en posiciones conocidas: son la "respuesta correcta" con la que se comprueba si Falls detecta lo que debe.

Todos son 4/4, 8 compases. Posiciones en formato compás:tiempo, empezando en 1:1.
La melodía de los archivos 01, 02 y 05 es una canción infantil tradicional (dominio público). Los archivos son originales y se pueden subir al repositorio.

| Archivo | Tonalidad | Resolución | Tempo | Pistas | Errores esperados |
|---|---|---|---|---|---|
| `01_referencia_do_mayor.mid` | Do mayor | 960 | 120 | Melodía | **Ninguno.** Sirve para comprobar que Falls no da falsos avisos. |
| `02_notas_fuera_de_escala.mid` | Do mayor | 960 | 120 | Melodía | Nota fuera de escala en **2:1 (Mi♭4)**, **4:2 (Fa♯4)** y **7:3 (Sol♯4)**. |
| `03_choque_con_acorde.mid` | Do mayor | 960 | 100 | Melodía + Acordes (Do, Lam, Fa, Sol, ×2) | Choque con el acorde, en tiempo fuerte y nota larga: **1:1 Fa4 sobre Do** (semitono con Mi), **3:1 Si4 sobre Fa** (tritono con Fa, semitono con Do), **4:1 Do5 sobre Sol** (semitono con Si), **6:1 Si4 sobre Lam** (semitono con Do). Todas las notas están dentro de la escala: aquí no debe saltar la regla de fuera de escala. |
| `04_intervalos_asperos.mid` | Do mayor | 960 | 110 | Melodía | Saltos ásperos: **2:1→2:2 Fa4→Si4** (tritono), **3:3→3:4 Mi4→Fa5** (novena menor), **5:1→5:2 Do4→Si4** (séptima mayor), **6:2→6:3 Si3→Fa4** (tritono). |
| `05_velocidades_planas.mid` | Do mayor | 960 | 120 | Melodía | **Velocidades planas:** las 26 notas con velocidad 100. Misma melodía que 01. |
| `06_la_menor_96ppq_varios_errores.mid` | La menor | **96** (como FL Studio) | **120 → 90 en 5:1** | Melodía | Nota fuera de escala en **3:2 (Re♯5)**. **Velocidades planas** en los compases 5-8 (todas a 90). Sirve además para probar la conversión de 96 a 960 ticks por negra y el cambio de tempo. |

Comprobado: los 6 archivos se abren con `javax.sound.midi` de Java con la resolución, el número de pistas y la duración esperados.

## MIDIs complejos (27/11/2026)

Para probar el lector con lo que exporta un DAW de verdad y, más adelante, que el corrector no dé falsos avisos con música avanzada. Melodías originales.

| Archivo | Tonalidad | Resolución y formato | Tempo y compás | Pistas | Qué debe decir Falls |
|---|---|---|---|---|---|
| `07_jazz_ii_v_i_si_bemol.mid` | Si♭ mayor | 480, formato 1 | 132, 4/4, swing en tresillos | Melodía, Piano (con pedal), Contrabajo | **Ningún aviso.** Progresión Dom7–Fa7–Si♭maj7 ×2 con Fa7(♭9). Todo son recursos: **1:1 Re5** novena de Dom7; **2:4 Re♭5** nota de paso cromática en parte débil; **3:3 Mi5** ♯11 (lidio) en parte débil; **5:1 La4** sexta dórica; **6:2 Sol♭4** ♭9 y **6:4 Re♭5** ♭13 sobre Fa7(♭9); contrabajo con aproximaciones cromáticas en el tiempo 4 (1:4 Mi2, 2:4 Si2, 4:4 Si1, 5:4 Sol♭2, 6:4 Si1). |
| `08_trap_fa_sostenido_menor_96ppq_formato0.mid` | Fa♯ menor | **96, formato 0** (como FL Studio), running status y note-on con velocidad 0 | 140, 4/4 | Una sola pista con melodía (canal 1), 808 (canal 2) y batería (canal 10) | **Ningún aviso.** Progresión Fa♯m–Re–Mi–Do♯m (2 compases cada uno). **5:4 y 6:4 Re5** séptima sobre Mi (recurso); **7:2 Fa♯5** nota de paso. Deslizamiento del 808 con pitch bend en **6:4**. Redobles de charles en fusas (final de los compases pares) y en tresillo (4:2). |
| `09_mi_menor_3x4_modula_a_sol.mid` | Mi menor → **Sol mayor en 9:1** | 960, formato 1 | 84 → 76 (11:1) → 66 (12:1), **3/4** | Melodía, Acordes | **3 errores:** **5:1 Fa5** fuera de escala de Mi menor y semitono con el Mi del acorde de Do; **7:1 Re5** natural contra el Re♯ del acorde Si7 (choque con el acorde; está en la escala natural, así que no debe saltar "fuera de escala"); **10:2 Re♯5** fuera de escala en Sol mayor y semitono con el Mi del acorde de Do (en la parte en Mi menor sería la sensible: comprueba que Falls usa el cambio de tonalidad). **3:1 Re♯5** es la sensible de la menor armónica: **no** es error. |

Comprobado: los 3 se abren con `javax.sound.midi` y con el lector de Falls, y escribir y releer da la misma canción.

Pendiente: exportar también melodías reales hechas en FL Studio (`10_`, `11_`...), porque los archivos de FL pueden traer detalles que estos sintéticos no tienen.
