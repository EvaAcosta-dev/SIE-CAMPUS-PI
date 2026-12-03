# Arquitectura del Sistema y Matriz de Módulos por Rol — Campus SIE

## 1. Arquitectura por Capas (MVC + Service + DAO)

El proyecto está organizado bajo una separación estricta de responsabilidades en `com.integrador.campus`:

| Capa | Paquete | Responsabilidad |
| :--- | :--- | :--- |
| **Model / Entity** | `com.integrador.campus.model` | Clases POJO puras que representan las entidades de la base de datos (`Usuario`, `Estudiante`, `Docente`, `Cursos`, `Materia`, `Matricula`, `AsignacionDocente`, `Calificacion`, `Boletin`, `Asistencia`, `Convivencia`, `Periodo`, `AnioLectivo`). Sin SQL ni Swing. |
| **DAO / Repository** | `com.integrador.campus.dao` | Acceso exclusivo a datos mediante JDBC (`PreparedStatement`, `CallableStatement`, `ResultSet`). Sin lógica visual ni `JOptionPane`; propagan `SQLException` hacia la capa Service. |
| **Service** | `com.integrador.campus.service` | Centraliza reglas de negocio, validaciones (ej. Triple Validación de carga de notas, prevención IDOR en descarga de boletines, control de duplicados) y generación de PDFs con iText 7. |
| **Controller** | `com.integrador.campus.controller` | Intermediario entre la Vista y el Servicio/DAO; captura eventos y coordina respuestas hacia la interfaz gráfica. |
| **View** | `com.integrador.campus.view` | Construcción de la interfaz gráfica Swing (`DashboardFrame`, `LoginFrame` y paneles en `view.Modulo`). |

---

## 2. Matriz de Módulos y Permisos por Rol

| Módulo / Funcionalidad | ADMIN | REGISTRO ACADEMICO | DOCENTE | PADRE | ESTUDIANTE |
| :--- | :---: | :---: | :---: | :---: | :---: |
| **Dashboard (Métricas en tiempo real)** | Visible | Visible | Oculto | Oculto | Oculto |
| **Mi Perfil (Solo lectura + Cambio de clave)** | Sí | Sí | Sí | Sí | Sí |
| **Usuarios / Roles** | CRUD | No | No | No | No |
| **Estudiantes / Docentes / Acudientes** | CRUD | CRUD | Lectura (Estudiantes) | No | No |
| **Académico (Años, Periodos, Grados, Niveles)** | CRUD | CRUD | No | No | No |
| **Cursos y Materias** | CRUD | CRUD | No | No | No |
| **Matrículas** | CRUD | CRUD | No | No | No |
| **Asignaciones Docentes** | CRUD | CRUD | No | No | No |
| **Notas (Calificaciones)** | CRUD | CRUD | CRUD (solo cursos/materias asignados) | Solo lectura (hijos vinculados) | Solo lectura (propias notas) |
| **Boletines (Consolidado + PDF)** | CRUD + PDF | CRUD + PDF | Lectura (cursos asignados) + PDF | Solo lectura (hijos) + PDF | Solo lectura (propio) + PDF |
| **Asistencia** | CRUD | CRUD | CRUD (cursos asignados) | Solo lectura (hijos vinculados) | Solo lectura (propia) |
| **Convivencia** | CRUD | CRUD | CRUD (cursos asignados) | Solo lectura (hijos vinculados) | No |
| **Notificaciones** | Sí | Sí | Sí | Sí | Sí |

---

## 3. Reglas de Seguridad y Negocio Destacadas
1. **Triple Validación en Carga de Calificaciones (`NotaService.validarVentanaCargaNotas`)**:
   * Año lectivo en estado `ACTIVO`.
   * Periodo académico `HABILITADO` (`activo = true`).
   * Fecha actual dentro del rango `[fecha_inicio, fecha_fin]` del periodo.
2. **Prevención de IDOR (`BoletinService.validarPermisoDescarga`)**:
   * Valida en el backend que un estudiante solo pueda descargar su propio boletín y un padre solo pueda descargar boletines de estudiantes vinculados en `rel_padre_estudiante`.
3. **Aislamiento Docente**:
   * Las consultas filtran cursos y materias mediante `asignacion_docente` con estado `ACTIVA` para el `id_usuario` autenticado.
