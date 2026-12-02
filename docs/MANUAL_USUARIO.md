# Manual de Usuario — Campus SIE (I.E. Atanasio Girardot)

Bienvenido al **Sistema de Información Escolar Campus SIE**. Esta guía explica paso a paso cómo utilizar la aplicación según su perfil de acceso.

---

## 1. Inicio de Sesión
1. Al abrir la aplicación se mostrará la pantalla **Login**.
2. Ingrese su **Correo electrónico** y **Contraseña**.
3. Presione **Ingresar**. El sistema validará sus credenciales y cargará únicamente los módulos autorizados para su rol.

---

## 2. Navegación General y Mi Perfil
* **Menú Lateral Izquierdo:** Permite navegar entre los módulos habilitados para su rol y cerrar sesión.
* **Cabecera Superior Derecha:** Muestra su nombre completo, su rol actual y el ícono **Editar Perfil**.
  * Al hacer clic en el ícono de perfil se abre la vista **Mi Perfil**, donde podrá consultar sus datos en modo solo lectura y **cambiar su contraseña** ingresando la clave actual, la nueva clave y su confirmación.
* **Panel de Inicio (Dashboard):**
  * Los usuarios **ADMIN** y **REGISTRO ACADEMICO** visualizan en tiempo real las tarjetas de resumen con el conteo de usuarios por rol y el total de estudiantes matriculados activos.
  * Los demás roles (**DOCENTE**, **PADRE**, **ESTUDIANTE**) visualizan únicamente el panel de bienvenida.

---

## 3. Guía de Módulos Principales

### 3.1 Matrículas (Admin / Registro Académico)
1. Seleccione el **Estudiante** y el **Curso** desde las listas desplegables.
2. Indique el **Estado** (`ACTIVO`, `RETIRADO`, `TRASLADO`) y una observación opcional.
3. Presione **Guardar matrícula**. Use la barra de búsqueda superior derecha para filtrar registros en tiempo real.

### 3.2 Asignaciones Docentes (Admin / Registro Académico)
1. Seleccione **Docente**, **Materia**, **Curso**, **Año lectivo** y **Estado** (`ACTIVA`, `SUSPENDIDA`, `FINALIZADA`).
2. Presione **Guardar asignación**. El sistema evita asignaciones duplicadas para un mismo docente, materia, curso y año.

### 3.3 Carga y Consulta de Notas
* **Para Docentes / Admin / Registro Académico:**
  1. Seleccione el **Curso** (el sistema cargará automáticamente los estudiantes matriculados y las materias asignadas).
  2. Seleccione **Estudiante**, **Materia**, **Periodo académico** y **Año lectivo**.
  3. Ingrese una nota entre `0.0` y `5.0` y presione **Guardar nota** o **Actualizar**.
  4. *Nota:* El sistema bloquea la operación si el **Año lectivo** no está `ACTIVO`, si el **Periodo** no está habilitado o si la fecha actual está fuera del rango permitido (`fecha_inicio` a `fecha_fin`).
* **Para Estudiantes y Padres (Solo lectura):**
  * El estudiante consulta sus propias calificaciones filtrando por **Año lectivo** y **Periodo**.
  * El padre selecciona uno de sus **hijos vinculados**, el **Año lectivo** y el **Periodo** para visualizar cada materia y su nota.

### 3.4 Boletines y Descarga de PDF
* **Admin / Registro Académico:** Pueden generar el boletín consolidado, cambiar su estado y eliminarlo.
* **Estudiantes y Padres:** Visualizan sus boletines (o los de sus hijos vinculados) en modo solo lectura y pueden presionar **Exportar PDF** para descargar el boletín oficial en formato PDF.

### 3.5 Registro de Asistencia
1. Seleccione **Curso**, **Materia** y **Fecha** en el panel izquierdo.
2. En la planilla derecha marque para cada estudiante: `✓ P` (Presente), `✕ A` (Ausente) o `— T` (Justificada) y agregue observaciones si aplica.
3. Presione **REGISTRAR ASISTENCIA** para guardar toda la planilla en un solo paso.

---

## 4. Solución de Errores Comunes
| Mensaje / Situación | Causa Probable | Solución |
| :--- | :--- | :--- |
| *El año lectivo no se encuentra en estado ACTIVO* | El año escolar está `INACTIVO` o `FINALIZADO`. | Solicite a Administración activar el año lectivo en el módulo **Académico**. |
| *El periodo no está habilitado / fuera de rango* | El periodo está deshabilitado o la fecha actual no está entre `fecha_inicio` y `fecha_fin`. | Habilite el periodo o ajuste las fechas de carga en **Académico → Periodos**. |
| *Combo de cursos vacío al iniciar como Docente* | El docente aún no tiene carga académica asignada en `asignacion_docente`. | Asigne al menos un curso y materia al docente en **Asignaciones docentes**. |
| *La nota debe estar entre 0.0 y 5.0* | Valor numérico fuera de escala. | Ingrese una calificación decimal válida entre `0.0` y `5.0`. |
