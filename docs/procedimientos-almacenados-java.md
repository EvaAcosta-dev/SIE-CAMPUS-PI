# Acceso a procedimientos almacenados desde Java

**Proyecto Integrador — Sistema de Gestión Escolar (Campus)**
Fase de desarrollo: llamados a procedimientos almacenados desde la aplicación Java.

---

## 1. ¿Cómo se accede a un procedimiento almacenado desde Java?

Un procedimiento almacenado se invoca por **JDBC**, igual que una sentencia SQL, pero
con una sintaxis propia: en lugar de `prepareStatement()` se usa **`prepareCall()`**, y
la cadena SQL lleva la forma de escape `{CALL ...}`.

```java
Connection con = BDConnection.getConnection();
CallableStatement cs = con.prepareCall("{CALL sp_generar_boletin(?,?,?,?,?,?,?,?,?,?,?)}");
```

Los signos `?` son **parámetros posicionales**: cada uno corresponde, en orden, a un
parámetro del procedimiento. Los que son de entrada se llenan con `setXxx()` y los de
salida se declaran con `registerOutParameter()` antes de ejecutar.

---

## 2. ¿Qué clase de Java facilita el acceso?

**`java.sql.CallableStatement`** (paquete `java.sql`).

Extiende `PreparedStatement`, así que hereda todo su manejo de parámetros, y añade lo
necesario para trabajar con procedimientos y funciones almacenadas:

| Necesidad | Herramienta |
|---|---|
| Preparar el llamado | `Connection.prepareCall("{CALL ...}")` |
| Declarar un parámetro de salida | `registerOutParameter(indice, Types.X)` |
| Ejecutar | `execute()`, `executeQuery()`, `executeUpdate()` |
| Leer un parámetro de salida | `getInt()`, `getString()`, `getBigDecimal()`, `getObject()` |
| Saber si una salida vino `NULL` | `wasNull()` |
| Leer filas que devuelve el procedimiento | `getResultSet()` + `getMoreResults()` |

Se obtiene siempre a partir de una `Connection`, no se construye con `new`.

---

## 3. Métodos de `CallableStatement` según el tipo de procedimiento

La clase ofrece los mismos métodos para todos los casos; lo que cambia es **cuáles se
usan** y **cómo se ejecuta**:

### Insertar

Se envían los datos de entrada, se registran las salidas (normalmente el id generado y
un mensaje) y se ejecuta con `execute()`.

```java
cs = con.prepareCall("{CALL sp_registrar_matricula_estudiante(?,?,?,?,?,?,?,?,?,?,?)}");
cs.setString(1, nombre);          // entradas
cs.setDate(6, fechaNacimiento);
cs.setInt(8, idCurso);
cs.registerOutParameter(10, Types.INTEGER);   // salida: id generado
cs.registerOutParameter(11, Types.VARCHAR);   // salida: mensaje
cs.execute();

int id = cs.getInt(10);
boolean idEsNulo = cs.wasNull();
String mensaje = cs.getString(11);
```

### Actualizar

Igual que insertar, pero la salida típica es el número de filas afectadas en vez de un
id. El valor se obtiene con `ROW_COUNT()` dentro del procedimiento y se lee con
`getInt()`.

```java
cs = con.prepareCall("{CALL sp_actualizar_calificacion(?,?,?,?,?)}");
cs.setInt(1, idCalificacion);
cs.setDouble(2, nota);
cs.registerOutParameter(4, Types.INTEGER);    // filas afectadas
cs.registerOutParameter(5, Types.VARCHAR);    // mensaje
cs.execute();
int filas = cs.getInt(4);
```

### Borrar

Mismo patrón que actualizar: entrada el id, salida las filas borradas y el mensaje.

```java
cs = con.prepareCall("{CALL sp_eliminar_calificacion(?,?,?)}");
cs.setInt(1, idCalificacion);
cs.registerOutParameter(2, Types.INTEGER);
cs.registerOutParameter(3, Types.VARCHAR);
cs.execute();
```

### Consultar

Es el caso especial: además de parámetros de salida, el procedimiento devuelve **filas**.
Se usa `execute()` y luego se recorre el `ResultSet` con `getResultSet()`.

**Orden importante:** primero se agotan los resultados y solo después se leen los
parámetros de salida. En MySQL Connector/J leer una salida antes de consumir el
`ResultSet` lanza una excepción.

```java
cs = con.prepareCall("{CALL sp_generar_boletin(?,?,?,?,?,?,?,?,?,?,?)}");
cs.setInt(1, idUsuario);
cs.setInt(3, idEstudiante);
cs.registerOutParameter(5, Types.VARCHAR);    // nombre
cs.registerOutParameter(7, Types.DECIMAL);    // promedio
cs.registerOutParameter(10, Types.VARCHAR);   // estado
cs.registerOutParameter(11, Types.VARCHAR);   // mensaje
cs.execute();

// 1) las filas
ResultSet rs = cs.getResultSet();
while (rs != null && rs.next()) { ... }

// 2) agotar los resultados
while (cs.getMoreResults() || cs.getUpdateCount() != -1) { }

// 3) ahora si, las salidas
String nombre = cs.getString(5);
BigDecimal promedio = cs.getBigDecimal(7);
```

---

## 4. Clases creadas en el proyecto

La conexión ya existía y se **reutilizó sin cambios**; lo nuevo es la capa de acceso y
los modelos de resultado.

| Archivo | Papel |
|---|---|
| `config/BDConnection.java` | *(ya existía)* Establece la conexión leyendo `config.properties` del classpath. Es la clase que cumple el primer punto del enunciado. |
| `dao/ProcedimientoDao.java` | **Nuevo.** Único punto de acceso a los 5 procedimientos. Cada método arma el `CallableStatement`, llena las entradas, registra las salidas y las lee. |
| `model/ResultadoOperacion.java` | **Nuevo.** Resultado común de insertar/actualizar/borrar: mensaje, id generado, filas afectadas y bandera de éxito. |
| `model/BoletinConsolidado.java` | **Nuevo.** Resultado completo del boletín: datos del estudiante, promedio, aprobadas, reprobadas, estado y la lista de notas. |
| `model/ItemBoletin.java` | **Nuevo.** Una fila del boletín (materia, periodo, nota, estado). |
| `PruebaProcedimientos.java` | **Nuevo.** Ejecuta los casos de prueba de los 5 procedimientos e imprime los resultados. |

### Servicios externos que se usaron

- **Parámetros de salida:** `Types.INTEGER`, `Types.VARCHAR`, `Types.DECIMAL` de
  `java.sql.Types`.
- **Transacciones:** los procedimientos abren su propia transacción con `START
  TRANSACTION` / `COMMIT` y un `EXIT HANDLER` que hace `ROLLBACK` si algo falla. La
  atomicidad queda dentro de la base, que es la razón por la que se eligió resolver
  estas reglas en el motor y no en Java.

---

## 5. Los cinco procedimientos

Cubren los cuatro verbos del enunciado:

| Verbo | Procedimiento | Requerimiento |
|---|---|---|
| Insertar | `sp_registrar_matricula_estudiante` | RF.10 Matrícula de estudiantes |
| Insertar | `sp_registrar_calificacion` | RF.12 Registro de calificaciones |
| Actualizar | `sp_actualizar_calificacion` | RF.12 |
| Borrar | `sp_eliminar_calificacion` | RF.12 |
| Consultar | `sp_generar_boletin` | RF.16 Generación de boletines |

Los tres primeros procedimientos del documento de diseño original eran insertar,
insertar y consultar. Para cubrir el verbo **actualizar** y el verbo **borrar**, que el
enunciado pide expresamente, se añadieron `sp_actualizar_calificacion` y
`sp_eliminar_calificacion` sobre la misma tabla de calificaciones.

### Adaptación al esquema vigente

Los procedimientos se reescribieron porque los del documento de diseño estaban hechos
sobre el **esquema heredado**, que los módulos académicos ya habían reemplazado. Las
diferencias que obligaron al cambio:

| El diseño original asumía | El esquema del código |
|---|---|
| `estudiante.id_curso` vincula al curso | ya no existe; el vínculo vive en `matricula` |
| `curso.anio_escolar` | `curso.id_anio` → `anio_lectivo.anio` |
| `calificacion` con `id_periodo` | `periodo` es `varchar`, más `id_curso` y `anio_lectivo` |
| `doc_materia_curso` | `asignacion_docente` |
| `usuarios`, `estudiantes`, `cursos` (plural) | `usuario`, `estudiante`, `curso` (singular) |
| Acudiente = 4, Estudiante = 3 | `PADRE` = 3, `ESTUDIANTE` = 4 |
| `padres`, `relacion_padre_estudiante` | `padre`, `rel_padre_estudiante` |

---

## 6. Pruebas y resultados

Las pruebas se ejecutan con:

```bash
mvn exec:java -Dexec.mainClass=com.integrador.campus.PruebaProcedimientos
```

La suite cubre **19 comprobaciones** sobre los 5 procedimientos, incluyendo los caminos
de error, porque las reglas de negocio están implementadas dentro de la base: si el
procedimiento rechaza un dato inválido, la prueba pasa.

```
Pruebas ejecutadas: 19
Pruebas con resultado inesperado: 0
TODAS LAS PRUEBAS PASARON
```

Los casos agrupados por verbo (el caso 4.1 comprueba dos cosas, por eso son 19
comprobaciones en 18 casos):

| Verbo | Caso | Resultado esperado | Obtenido |
|---|---|---|---|
| Insertar | 1.1 Matrícula con datos válidos | registra y devuelve id | ✅ id devuelto |
| Insertar | 1.2 Correo duplicado | rechaza | ✅ rechazado |
| Insertar | 1.3 Documento duplicado | rechaza | ✅ rechazado |
| Insertar | 1.4 Curso inexistente | rechaza | ✅ rechazado |
| Insertar | 1.5 Campo obligatorio vacío | rechaza | ✅ rechazado |
| Insertar | 2.1 Nota válida 4.50 | registra | ✅ registrada |
| Insertar | 2.2 Nota 6.0 fuera de rango | rechaza | ✅ rechazado |
| Insertar | 2.3 Segunda materia válida | registra | ✅ registrada |
| Insertar | 2.4 Materia no asignada al docente | rechaza | ✅ rechazado |
| Actualizar | 3.1 Cambiar nota a 2.80 | 1 fila | ✅ 1 fila |
| Actualizar | 3.2 Nota 7.0 fuera de rango | rechaza | ✅ rechazado |
| Actualizar | 3.3 Calificación inexistente | rechaza | ✅ rechazado |
| Consultar | 4.1 Admin consulta boletín | autoriza y devuelve notas | ✅ promedio 3.00, 2 materias |
| Consultar | 4.2 Docente del curso consulta | autoriza por asignación | ✅ autorizado |
| Consultar | 4.3 Rol inexistente | rechaza | ✅ rechazado |
| Consultar | 4.4 Año sin calificaciones | rechaza | ✅ rechazado |
| Borrar | 5.1 Eliminar calificación | 1 fila | ✅ 1 fila |
| Borrar | 5.2 Eliminar la misma otra vez | rechaza | ✅ rechazado |

### Ejemplo de salida real (boletín)

```
>> Caso 4.1  Administrador consulta el boletin (debe autorizar)
  [OK] Boletin generado correctamente.
  Estudiante : Ana Gomez
  Curso      : 6-1 - Transicion
  Promedio   : 3.00
  Aprobadas  : 1
  Reprobadas : 1
  Estado     : APROBADO
  Notas por materia:
  Ciencias Naturales     PERIODO 1    3.20  APROBADA
  Matematicas            PERIODO 1    2.80  REPROBADA
  [PASA] el administrador debia tener acceso
  [PASA] debia devolver las notas por materia
```

La suite **crea sus propios datos de apoyo** (año lectivo, periodo, docente, curso,
materias y asignaciones) al arrancar y **borra al terminar solo lo que ella creó**, de
modo que puede ejecutarse repetidas veces sin reiniciar la base, sin acumular registros
y sin tocar los datos que ya existían.

---

## 7. Archivo SQL añadido

| Archivo | Contenido |
|---|---|
| `database/escuela_procedimientos.sql` | Los 5 procedimientos, adaptados al esquema vigente. |

Orden de ejecución sobre la base `escuela`: los 20 scripts del README →
`escuela_procedimientos.sql`. No hace falta cargar datos de prueba: la suite los
prepara sola.

---

## 8. Observación sobre los scripts del repositorio

Al cargar la base se encontró un **defecto real en dos scripts del repositorio**:
`escuela_rol.sql` y `escuela_usuario.sql` contienen comentarios escritos como
`--Agrega registros` y `--valores iniciales`, **sin espacio** después de los dos guiones.
MySQL no reconoce esa forma como comentario, así que interpreta la línea siguiente como
parte de la misma sentencia y **los `INSERT` de roles y del usuario administrador fallan
en silencio**.

Consecuencia práctica: en una instalación limpia siguiendo el README, la tabla `rol`
queda vacía y el login no funciona aunque el script «se haya ejecutado sin errores
visibles». La corrección es agregar el espacio (`-- Agrega ...`). Durante esta entrega
la base se cargó con copias corregidas, pero **el defecto sigue en el repositorio** y
conviene arreglarlo ahí.
