# I02 · Casos de referencia para minimax

Las decisiones esperadas corresponden a minimax sin poda y a profundidad
fija. Se reutilizan las reglas y métricas de los [casos de I01](casos-i01.md).
El [CSV de I02](../src/test/resources/casos-i02.csv) contiene los FEN, la
profundidad, la primera jugada óptima, el valor de la raíz y el número de
nodos esperado. La columna `ramas` documenta cada jugada de la raíz y su
puntuación. Cuando hay una respuesta rival de victoria, se escribe como
`jugada/respuesta:valor`.

## Valoración y desempate

`MyPlayer.evaluate` devuelve `1000` si gana el jugador raíz, `-1000`
si pierde y `0` si hay tablas. En una hoja no terminal devuelve las piedras
propias menos las rivales. En el tamaño máximo admitido por el constructor
de tableros iniciales, 16 × 16, la diferencia absoluta de material no puede
superar 256.

Para reproducir el CSV, conservar el orden de `getMoves()` y elegir la
primera jugada entre las de mayor valor. Evaluar las hojas desde la misma
perspectiva durante toda la búsqueda y resolver los terminales aunque
coincidan con el límite de profundidad. En caso de derrota inevitable,
la primera jugada legal sirve como elección inicial.

## Resultados calculados a mano

| Posición | Profundidad | Primera jugada óptima | Valor | Nodos |
| --- | ---: | --- | ---: | ---: |
| Meta de las blancas | 1 | `a3-a4` | 1000 | 4 |
| Meta de las negras | 1 | `a2-a1` | 1000 | 4 |
| Explosión decisiva | 1 | `a1*` | 1000 | 7 |
| Tablas forzadas | 1 | `a1*` | 0 | 2 |
| Defensa de las blancas | 1 | `b2-a3` | 0 | 5 |
| Defensa de las blancas | 2 | `b2*` | 0 | 14 |
| Defensa de las negras | 1 | `b3-a2` | 0 | 5 |
| Defensa de las negras | 2 | `b3*` | 0 | 14 |
| Derrota inevitable | 2 | `a1-a2` | -1000 | 10 |

- En las posiciones de meta hay dos avances ganadores. El orden de la
  lista selecciona el avance recto. En la explosión decisiva, `a1*` y
  `b1*` ganan y el resto de jugadas solo conserva o pierde material.
- En la defensa de las blancas hay tres avances con diferencia de material
  cero y una explosión que produce tablas. A profundidad 1 empatan. A
  profundidad 2, tras cualquiera de los avances, las negras pueden jugar
  `a2-a1` y ganar. La explosión es la única jugada que evita la derrota.
  La posición de las negras refleja este caso. En ambas hay raíz, cuatro
  hijos y tres respuestas a cada avance. La explosión termina la partida
  inmediatamente. Total: `1 + 4 + 3 × 3 = 14`.
- En la derrota inevitable, tras `a1-a2` o `a1-b2`, las negras ganan con
  `d2-c1`. La explosión `a1*` también da la victoria a las negras. La
  primera jugada legal gana el desempate. El árbol tiene raíz, tres hijos
  y tres respuestas a cada avance. Total: `1 + 3 + 2 × 3 = 10`.

## Comprobación al conectar la búsqueda

`ReferenceEvaluationTest` comprueba todas las jugadas de la raíz en orden,
reproduce cada línea anotada y verifica el valor, la primera jugada óptima
y el número de nodos. A profundidad 2, cada rama con una respuesta rival
ganadora queda acotada exactamente por `-1000`. La prueba también comprueba
el cambio de signo entre perspectivas en hojas concretas.

Estas pruebas validan el CSV. Para cerrar la iteración, el equipo ejecutará
su minimax a ambas profundidades y comparará su jugada, valor y nodos con
cada fila, comprobando que el FEN de entrada se mantiene intacto.
