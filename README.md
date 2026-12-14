# Examen 1.ª parcial · GiveMeYourMoney SL: buscador de disponibilidad

**Nombre y apellidos:** ______________________________________________

**Módulo:** Desarrollo Web en Entorno Servidor · **Lunes 14 de diciembre** · duración: **2 h 10 min**
**Parte práctica (7 puntos):** en tu repositorio privado `dwes-examen-TUAPELLIDO` · **Parte teórica (3 puntos):** hoja de 5 preguntas de conceptos (0,6 cada una), al final

## Lo que tienes que saber antes de empezar

- Es el **mismo proyecto de apartamentos** del simulacro, y **te lo damos entero con el simulacro ya resuelto**: no uses el tuyo.
  Vas a añadirle un buscador: **qué apartamentos están libres entre dos fechas y reservar el más barato**.
- **Solo tienes que hacer lo del examen.** Los métodos nuevos y el controlador ya están declarados y vacíos
  (`throw new UnsupportedOperationException();`): el proyecto compila desde el primer minuto y tú escribes lo de dentro.
- **No hace falta leer todo el proyecto.** Para cada ítem hay un método ya hecho que hace casi lo mismo: la tabla «Qué leer» te dice cuál. Son las **ocho filas** de esa tabla; lo demás no lo necesitas.
- **Se puede hacer sin asistente de IA.** Puedes usar apuntes, chuletas, ejercicios y asistentes, pero no dependas de ellos: la red del aula es lenta.
- Cada ítem **puntúa por separado**. Si te atascas, pasa al siguiente.
- Trabajo **individual**. Se te puede pedir que expliques tu código.

| Tiempo | Qué se hace |
|---|---|
| 95 min | Práctica |
| 15 min | `git push` y comprobar en GitHub que está subido. Lo que no esté subido no se corrige |
| 20 min | Hoja de 5 preguntas de conceptos, a mano |

## Preparación (5 minutos)

1. Descomprime `examen-dwes.zip` y copia **todo** lo que hay dentro de su carpeta `dwes-examen` a tu repositorio
   `dwes-examen-TUAPELLIDO`. Si tenías allí otro proyecto, bórralo antes: este ya lo trae todo.
2. Carga los datos del apartado A: `./mvnw -o test -Pdatos "-Dexamen.paso=a"`
3. Comprueba: `./mvnw -o test "-Dtest=DisponibilidadDao*"` tiene que compilar y dar tests en rojo. Es lo normal.

En PowerShell, `.\mvnw.cmd` en lugar de `./mvnw`, con las mismas comillas.

**Los datos se cargan tres veces**, una antes de cada apartado (pasos `a`, `b` y `c`). Cada carga cambia los
datos, y los tests de los apartados anteriores **tienen que seguir pasando**. Por eso no sirve escribir a mano un resultado que has
visto por pantalla: deja de valer en la carga siguiente, y se corrige con más datos de los que tú tienes.
Si un test dice «Todavía no hay datos del examen» o «Faltan los datos del apartado…», te falta esa carga.

## El modelo de datos

```mermaid
erDiagram
    APARTAMENTO ||--o{ RESERVA  : "tiene"
    APARTAMENTO ||--o{ SERVICIO : "recibe"
    TRABAJADOR  ||--o{ SERVICIO : "realiza"

    APARTAMENTO {
        Long id PK
        String nombre "único"
        String ciudad
        int plazas
        BigDecimal precioNoche
        boolean petFriendly
    }
    RESERVA {
        Long id PK
        LocalDate entrada
        LocalDate salida
        int huespedes
        Estado estado "CONFIRMADA | CANCELADA"
    }
    TRABAJADOR {
        Long id PK
        String nombre
        String apellidos
        String dni
        String direccion
        String ibanCuenta
        BigDecimal precioHora
    }
    SERVICIO {
        Long id PK
        String nombreServicio
        int minutos "tiempo dedicado"
    }
```

El buscador solo usa `Apartamento` y `Reserva`. Cada reserva es de **un** apartamento (`reserva.getApartamento()`).

## Las reglas del buscador

- Un apartamento está **ocupado** en una estancia si tiene alguna reserva **confirmada** que se pisa con ella. Las canceladas no ocupan.
- Una reserva se pisa con la estancia `[entrada, salida)` si `reserva.entrada < salida` **y** `entrada < reserva.salida`.
  Esa condición ya está escrita en tu proyecto en Java, en SQL y en JPQL (tabla siguiente).
- Lo que cuesta una estancia es `precioNoche × noches`.

## Qué leer: el modelo de cada ítem

| Ítem | Lee solo esto | Qué cambia |
|---|---|---|
| A, memoria | `ReservaDaoMemoria.confirmadasQueSolapan` | No filtras por un apartamento: recorres todas las reservas |
| A, JDBC | `ReservaDaoJdbc.confirmadasQueSolapan` | Quitas del `WHERE` la condición que no te haga falta |
| A, JPA | `ReservaDaoJpa.confirmadasQueSolapan` | Lo mismo, en JPQL. Deja el `join fetch r.apartamento` |
| B1 | `ReservaService.validar` (sus tres primeras comprobaciones: **cópialas**, no se puede llamar a `validar`) | Recorres `apartamentos.todos()` y te quedas con los libres |
| B2 | `ReservaService.reservar` | Lo llamas con el primero de `disponibles` |
| B3 | `BaseServicioTest` (crea los DAO de memoria y guarda apartamentos) y `ReservaServiceTest` | Tu caso, con tus datos |
| C1 | `ReservasServlet.doGet` y `ValidadorReserva` (**copia** las comprobaciones de `entrada`, `salida` y `huespedes`) | Otra ruta, otra vista, tres parámetros |
| C2 | `ReservaFormServlet.doPost` | Llamas a `reservarElMasBarato` y rediriges |

## Apartado A · Capa de datos (3 puntos)

Ya están declarados en `ReservaDao`. Escríbelos en `ReservaDaoMemoria`, `ReservaDaoJdbc` y `ReservaDaoJpa`:

```java
/** Los apartamentos con alguna reserva CONFIRMADA que se pisa con [entrada, salida):
 *  cada uno una sola vez, ordenados por nombre. Si no hay ninguno, lista vacía. */
List<Apartamento> apartamentosOcupados(LocalDate entrada, LocalDate salida);

/** Noches que suman las reservas CONFIRMADAS de ese apartamento. Si no tiene ninguna, 0. */
long nochesConfirmadas(long apartamentoId);
```

- **Camino sencillo, que vale:** pide a la base de datos las reservas que cumplen la condición y saca el resultado en Java
  (de cada reserva, su apartamento, sin repetir y ordenando por nombre; o la suma de `reserva.noches()`).
  Ojo: dos objetos `Apartamento` del mismo apartamento no son `equals`; para no repetir, compara su `getId()`
  (por ejemplo, guardando en una lista los id que ya has añadido y mirando con `contains` antes de añadir otro).
- En JDBC y JPA, la condición (estado, fechas, apartamento) va **en la consulta**, con parámetros. No vale traer todas las reservas sin `WHERE`.
- Cada clase escribe sus métodos: un `default` en la interfaz no vale.

## Apartado B · Servicio (1,5 puntos)

*Antes: carga los datos del paso `b` y vuelve a pasar los tests del A.* En `ReservaService`:

1. **`List<DisponibleDto> disponibles(LocalDate entrada, LocalDate salida, int huespedes)`**
    - Primero, las tres comprobaciones de `validar` sobre fechas, noches y huéspedes, con los mismos mensajes y en el mismo orden.
    - Devuelve los apartamentos **no ocupados** en esas fechas y con **plazas suficientes**, del más barato al más caro y, a igual precio, por nombre.
    - El `record` `DisponibleDto` ya existe. Sus campos: los datos del apartamento, `noches` (las de la estancia pedida),
      `total` (`precioNoche × noches`) y `nochesConfirmadas` (tu método del apartado A).
2. **`ReservaDto reservarElMasBarato(LocalDate entrada, LocalDate salida, int huespedes)`**
    - Llama a `disponibles`. Si no hay ninguno: `ReglaDeNegocioException("No queda ningún apartamento libre para esas fechas y esos huéspedes.")`
    - Si hay, reserva el primero con `reservar` y devuelve esa reserva.
3. **Test propio y Javadoc** (se corrige a mano): un test de `disponibles` en una **clase de test nueva tuya**, con sus propios datos,
   y Javadoc en los dos métodos (qué hacen y qué lanzan).

## Apartado C · Controlador (2,5 puntos)

*Antes: carga los datos del paso `c` y vuelve a pasar los tests del A y del B.*

Escribe `doGet` y `doPost` en `DisponibilidadServlet` (paquete `web`, ruta `/disponibilidad`; la clase ya existe, vacía). **La vista `disponibilidad.jsp` ya está hecha.**
El servicio está en el contexto de la aplicación con el nombre `reservaService`.

Parámetros: `entrada`, `salida` (fechas `AAAA-MM-DD`) y `huespedes` (entero). Se comprueban como en `ValidadorReserva`, con los mismos mensajes,
y se convierten con `.trim()`, como hace `ReservaFormServlet`.
El `POST` recibe y comprueba **solo esos tres**, igual que el `GET`: el apartamento no llega como parámetro, lo elige `reservarElMasBarato`.
La vista espera dos atributos en la petición: `disponibles` (la lista, solo si se ha buscado sin errores) y `errores`
(un `Map<String, String>` campo → mensaje, solo si hay fallos; los del servicio, con la clave `general`).

| Petición | Situación | Respuesta |
|---|---|---|
| `GET` | Sin ningún parámetro: `getParameter` da `null` en los tres | 200 y `forward` a `/WEB-INF/vistas/disponibilidad.jsp` (solo el formulario) |
| `GET` | Algún parámetro falta o está mal | 400, `errores` y `forward` a la vista |
| `GET` | El servicio lanza `ReglaDeNegocioException` | 400, `errores` con `general` y `forward` |
| `GET` | Todo bien | 200, `disponibles` y `forward` |
| `POST` | Algún parámetro falta o está mal | 400, `errores` y `forward`. No se reserva |
| `POST` | El servicio lanza `ReglaDeNegocioException` | 400, `errores` con `general` y `forward`. No se reserva |
| `POST` | Todo bien | `sendRedirect` a `/reservas?apartamento=ID` (el del apartamento reservado), con el contexto de la aplicación delante |

## Puntos

| Ítem | Puntos | Se corrige con |
|---|---|---|
| A, memoria: `apartamentosOcupados` · `nochesConfirmadas` | 0,25 · 0,25 | Tests |
| A, JDBC: `apartamentosOcupados` · `nochesConfirmadas` | 0,75 · 0,5 | Tests y revisión del código |
| A, JPA: `apartamentosOcupados` · `nochesConfirmadas` | 0,75 · 0,5 | Tests y revisión del código |
| B1 `disponibles` · B2 `reservarElMasBarato` | 0,5 · 0,5 | Tests |
| B3 test propio y Javadoc | 0,5 | A mano |
| C1 `GET` · C2 `POST` | 1,0 · 1,5 | Tests |
| Hoja de preguntas: 5 × 0,6 (dos partes de 0,3) | 3,0 | A mano |

- Un ítem suma si pasan **todos sus tests**. Al terminar cada ejecución se imprime una tabla con lo que llevas (orientativa: la oficial se calcula con más datos).
- **El C no depende de nada tuyo:** sus tests usan un servicio de prueba, así que puedes hacer el controlador aunque no te hayan salido el A ni el B. El B solo usa el A de memoria.
- No cambies lo que ya funciona: los tests que ya pasaban tienen que seguir pasando. El proyecto tiene que compilar.
- Necesitas **al menos un 4 sobre 10 en el examen**; por debajo, la nota de la parcial no pasa de 4. El examen cuenta el 60 % y las entregas el 40 %.

| Parte | RA y CE que evidencia |
|---|---|
| A | RA6 a, b, c, e · RA5 g |
| B | RA5 b, g, h · RA6 e, f, g · RA3 g |
| C | RA3 a, e, f · RA5 b, c, d · RA6 f · RA8 d, e |
| Preguntas | RA1 a–d, f · RA2 a, h · RA3 f · RA5 a, b, e, g · RA6 a, f · RA8 a, b, d |

## Órdenes

| Para | Orden |
|---|---|
| Cargar datos (paso `a`, `b` o `c`) | `./mvnw -o test -Pdatos "-Dexamen.paso=a"` |
| Probar el A | `./mvnw -o test "-Dtest=DisponibilidadDao*"` |
| Probar el B | `./mvnw -o test "-Dtest=DisponibilidadServiceTest"` |
| Probar el C | `./mvnw -o test "-Dtest=DisponibilidadWebTest"` |
| Todo, al final | `./mvnw -o test` |
| Verlo en el navegador (opcional) | `./mvnw -o package cargo:run -Pweb` y `http://localhost:8080/apartamentos/disponibilidad` |

Los datos también se pueden cargar desde la página `/examen` de la aplicación, con un botón por apartado.
Los datos van cifrados: se cargan con estas órdenes, no se abren.

## Entrega

Un commit por apartado y `git push`. Comprueba en GitHub que ves tus últimos commits. La carpeta `datos/` no se sube.

# examenDWES
Examen practico de James Álvarez Álvarez  del 14/12/2026
Ordenador -> PC-18
Curso: D.A.W Diurno 26/27
