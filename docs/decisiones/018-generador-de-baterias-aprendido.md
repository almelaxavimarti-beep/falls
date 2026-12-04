# 018. Falls en tres capas y generador de baterías aprendido

- **Estado:** Vigente
- **Fecha:** 2026-12-04

## Contexto
Falls es también el proyecto de portafolio con el que llegar al grado en Inteligencia Artificial y el posible proyecto final de 2.º DAM. Lo que distingue un proyecto así no es la cantidad de funciones, sino el rigor: un problema definido, lo que ya existe, una solución propia medida con números y sus límites dichos con honestidad.

Las baterías hechas con plantillas fijas suenan mecánicas y repetitivas, que es justo el problema de los productores con experiencia que no quieren repetir siempre la misma batería.

## Decisión
Falls se organiza en tres capas:
1. **Producto:** la aplicación de escritorio en Java (corrector explicativo y generador de baterías).
2. **Investigación:** un módulo en Python con aprendizaje automático que responde a una pregunta concreta.
3. **Ingeniería visible:** README en inglés, web del proyecto, vídeo de demostración, versiones publicadas y documentación de cómo se ha trabajado.

**Pregunta de investigación:** ¿puede un modelo pequeño, que funcione en el ordenador del usuario, hacer que las baterías del generador suenen más humanas y variadas que unas plantillas con humanización al azar, también en estilos actuales como trap o R&B?

- **Datos:** Groove MIDI Dataset (Google Magenta, licencia CC BY 4.0): 13,6 horas, 1.150 archivos MIDI de 10 bateristas.
- **Trabajo previo de referencia:** Gillick et al., "Learning to Groove with Inverse Sequence Transformations" (GrooVAE), ICML 2019.
- **Método, por fases:** línea base (plantillas + humanización al azar) → modelos sencillos (perfiles de microtiempo y velocidad por instrumento y posición; variaciones con cadenas de Markov) → modelo neuronal pequeño solo si los anteriores se quedan cortos.
- **Evaluación:** métricas objetivas comparadas con baterías humanas y prueba de escucha a ciegas con productores.
- **Integración:** el módulo de Python entrena y exporta; la aplicación Java usa lo exportado (JSON con versión, decisión 007), sin servidor (decisión 016).
- **Entrega:** informe técnico con formato de artículo, en inglés, con código y experimentos reproducibles. Objetivo opcional: presentarlo como demo en ISMIR.

## Consecuencias
- Da a Falls un componente de investigación medible, en la línea del grado en IA y de un futuro máster y doctorado.
- Más trabajo y aprendizaje nuevo: Python y aprendizaje automático no se ven en DAM. Empieza cuando la capa 1 funcione, previsiblemente en 2.º DAM.
- Riesgo: el Groove MIDI Dataset tiene sobre todo estilos tocados por bateristas (rock, funk, jazz...); hay que medir cuánto sirve para trap o R&B y contarlo como limitación si no basta.
- La prueba de escucha necesita personas reales, que habrá que buscar.
