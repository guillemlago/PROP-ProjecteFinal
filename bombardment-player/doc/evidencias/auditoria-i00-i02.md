# Revisión de I00 a I02

Revisión del 2026-12-02 sobre `07d0a01`, con las correcciones de esta sesión.
La [matriz del enunciado](../cobertura-enunciado.md) conserva el mapa completo
de requisitos. Esta revisión registra el estado de las tres primeras etapas.

| Etapa | Verificado | Pendiente |
| --- | --- | --- |
| I00 · Preparación | Plan sin calendario, requisitos, comandos y documentación conservados. `v0.0-documentacion` identifica en local el commit `f326d8a`, presente en GitHub. | Confirmar integrantes, ID e inscripción. Un administrador tiene que poner el repositorio en privado y comprobar el acceso de revisión. Después se publica la etiqueta. |
| I01 · Reglas y API | Nueve posiciones FEN, legalidad, copias, recuento de piedras, estados terminales y compilación independiente. `v0.1-casos` identifica en local el commit publicado `1bd2e9c`. | Publicar la etiqueta en el repositorio privado. |
| I02 · Minimax a profundidad fija | `07d0a01` contiene la valoración de hojas y el primer conjunto de casos. La revisión también verifica cada rama anotada, el valor de la raíz, el desempate y el total de nodos de los nueve árboles manuales. | El equipo implementa y conecta minimax. Probar su salida contra el CSV y etiquetar el commit que supere la comparación. |

Al consultar GitHub, `origin/main` apuntaba a `07d0a01` y el remoto no
devolvía etiquetas. La visibilidad era pública y la cuenta `n-upc` tenía
permiso de escritura, sin administración. Las etiquetas locales conservan
las revisiones probadas para cuando el remoto sea privado.

## Fuentes contrastadas

El PDF local `PROYECTO_FINAL_PROP/DOCUMENTACION/PROP_Bombardment_README.pdf`
tiene 15 páginas y el SHA-256
`ce7d6d59f1c3c4d5bbab42d411836693a1df0f55700379c380673c253ba2798b`.
Se contrastaron sus secciones con el [README inicial](../../../docs/referencia/README-inicial.md).
Ambos recogen los mismos requisitos. Las páginas 3, 5–6 y 12–15 cubren
inscripción, API, restricciones, documentación, tags, IA y entrega.
La discrepancia sobre el solapamiento de aperturas se resuelve con los
[FEN de los archivos del proyecto](aperturas.json).

## Verificación reproducible

- En Windows 11 con Temurin 21, Maven 3.9.11 y compilación para Java 17,
  `mvn -B -ntp clean install` compiló el proyecto completo y pasó 56
  pruebas: 13 de la API y el motor, 15 de I01 y 28 de I02.
- Con la API instalada, se copiaron el POM y las fuentes de
  `bombardment-player` a una carpeta temporal fuera del agregador.
  `mvn -B -ntp package` pasó las 43 pruebas del módulo. El manifiesto
  conserva el punto de entrada `edu.upc.epsevg.prop.bombardment.player.MyPlayer`.
- En esa copia se cambió una puntuación esperada y se eligió la segunda
  jugada en un empate. La prueba rechazó ambos cambios, con dos fallos
  esperados y cero errores. Después se restauró el CSV de la copia.
- Los resultados de Maven y la revisión de enlaces, fuentes y etiquetas
  se resumen en [la evidencia de las comprobaciones](auditoria-i00-i02.json).

Las pruebas nuevas de I02 validan expectativas de un conjunto fijo de
árboles. `MyPlayer.move()` sigue eligiendo al azar. Las decisiones de la
búsqueda, los tiempos de competición y los resultados de partidas
se comprobarán cuando corresponda.
