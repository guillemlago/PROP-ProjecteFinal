# I01 · Reglas, API y casos de referencia

## Convenciones del tablero

- En `GameStatus`, `x` es la columna e `y` la fila. Ambas empiezan en cero.
  En una matriz, `board[y][x]` empieza por la fila inferior. Las blancas
  valen `1`, las negras `-1` y una casilla vacía vale `0`.
- En FEN, las filas se escriben de arriba abajo. `W` indica blancas, `B`
  negras, `.` una casilla vacía y el sufijo `w` o `b` indica el turno.
  En las jugadas, `a1` corresponde a `(0, 0)`.
- Las blancas avanzan hacia filas de índice creciente y las negras hacia
  filas de índice decreciente. El avance recto o diagonal exige una casilla
  vacía. Una piedra propia puede explotar incluso si no toca a una rival.
- Para explorar una jugada, copiar el estado con `new GameStatus(estado)`
  y aplicar `movePiece` solo en la copia. La API actualiza turno, última
  jugada y contador de medias jugadas, incluso si el movimiento termina la partida.

## Posiciones comprobadas

El [CSV de casos](../src/test/resources/casos-i01.csv) contiene el estado de
partida, la lista completa de jugadas legales, la jugada que se aplica y
el FEN y resultado esperados. Cada expectativa se deriva de las reglas.
`ModelReferenceTest` comprueba también los recuentos de piedras del padre
y del hijo a partir de los FEN esperados. La copia preserva el estado padre.

| Casos | Resultado esperado y motivo |
| --- | --- |
| `meta-blancas` / `meta-negras` | `a3-b4` y `a2-b1` alcanzan la fila de meta en tableros simétricos. La piedra rival sigue en el tablero. |
| `eliminacion-blancas` / `eliminacion-negras` | `a1*` y `a4*` eliminan las dos rivales y las dos propias de la esquina. La piedra propia de la columna `d` queda fuera de alcance y gana. |
| `tablas-blancas` / `tablas-negras` | Las dos rivales bloquean todos los avances de la única piedra propia de la esquina. La explosión es la única jugada legal y vacía el tablero. |
| `diagonal-blancas` / `diagonal-negras` | El avance recto está ocupado y la piedra está en el borde. Solo se puede avanzar en diagonal a una casilla libre o explotar. Tras el paso siguen jugando ambos colores. |
| `sacrificio-blancas` | `a1*` solo elimina la última blanca. La negra de `d4` sobrevive y gana aunque su rival haya realizado la última jugada. |

Las pruebas adicionales rechazan avances hacia atrás, laterales, sobre
una casilla ocupada y explosiones de piedras rivales. También comparan
una matriz con su FEN y arrancan el motor desde posiciones terminales de
meta, eliminación y tablas.

## Estados terminales y métricas para la búsqueda

`GameRunner.play` pide una jugada solo mientras la partida esté en curso.
En un estado terminal, `getMoves()` devuelve una lista vacía. Dentro de
la futura búsqueda, comprobar `isGameOver()` antes de cortar por profundidad,
obtener el resultado de `getWinner()` y tratar las tablas como valor neutro.
La perspectiva es la del jugador de la raíz, incluso si el turno ha cambiado
en el estado terminal. `getWinner() == null` por sí solo no distingue una
partida en curso de las tablas.

Convención para I02 y las comparaciones posteriores:

- **Nodos explorados:** contar cada entrada a un estado aceptado para
  evaluación o expansión, incluida la raíz una vez por búsqueda, las hojas
  y los aciertos de tabla de transposiciones cuando existan. Un mismo estado
  visitado dos veces cuenta dos veces. Una jugada podada sin visitar su
  hijo no suma. En profundización iterativa, sumar las visitas de todas
  las pasadas del turno, incluidas las ya realizadas de una pasada interrumpida.
- **Profundidad:** medir medias jugadas desde la raíz, con raíz a profundidad
  0. En `PlayerMove`, informar de la profundidad nominal de la última pasada
  completada. Si se devuelve la reserva antes de completar una pasada,
  informar 0. Las extensiones tácticas se medirán aparte si se incorporan.
- **Prueba manual:** el caso `meta-blancas` tiene tres jugadas legales.
  Un minimax de profundidad 1 que expanda todas ellas sin poda visita
  cuatro nodos: la raíz y tres hijos.

La [verificación de I01](evidencias/i01-verificacion.md) recoge los comandos
ejecutados y los resultados. Estas pruebas establecen el comportamiento del
modelo para reutilizarlo cuando se implemente minimax.
La [revisión posterior](evidencias/auditoria-i00-i02.md) repite la compilación
independiente con las pruebas acumuladas hasta I02.
