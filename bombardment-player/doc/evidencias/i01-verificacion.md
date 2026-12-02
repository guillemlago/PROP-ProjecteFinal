# Verificación de I01

Ejecución del 2026-12-02 en Windows 11 con Eclipse Temurin 21.0.12.1 y
Apache Maven 3.9.11. Maven compiló con `release 17`.

| Comprobación | Comando o método | Resultado |
| --- | --- | --- |
| Proyecto completo | `mvn -B -ntp clean install` desde la raíz con el JDK seleccionado | Cinco proyectos Maven compilados. Pasaron 28 pruebas, 13 de la API/motor y 15 de I01. |
| Jugador independiente | Copia temporal de `bombardment-player/pom.xml` y `src/` fuera del agregador, con la API instalada. Ejecución de `mvn -B -ntp package` en la copia. | Compiló el JAR y pasaron las 15 pruebas de I01. |
| Contenido del JAR independiente | Inspección del manifiesto y del listado de entradas | `Bombardment-Player` apunta a `edu.upc.epsevg.prop.bombardment.player.MyPlayer`. La clase de prueba y el CSV se conservan en las fuentes de prueba. |

Informes de Surefire: [I01 en el proyecto completo](i01-pruebas-reactor.txt) y
[I01 en el módulo independiente](i01-pruebas-independiente.txt).

La validación de esta iteración comprueba reglas, generación de hijos y
terminales. La búsqueda y las mediciones de juego se abordan en las
iteraciones siguientes.
