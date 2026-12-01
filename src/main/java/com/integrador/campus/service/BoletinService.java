package com.integrador.campus.service;

import com.integrador.campus.dao.AnioLectivoDao;
import com.integrador.campus.dao.BoletinDao;
import com.integrador.campus.dao.CalificacionDao;
import com.integrador.campus.dao.CursoDao;
import com.integrador.campus.dao.EstudianteDao;
import com.integrador.campus.dao.PeriodoDao;
import com.integrador.campus.dao.ProcedimientosAlmacenadosDao.ResultadoBoletinSP;
import com.integrador.campus.dao.ProcedimientosAlmacenadosDao.ResultadoOperacionSP;
import com.integrador.campus.model.AnioLectivo;
import com.integrador.campus.model.Boletin;
import com.integrador.campus.model.Calificacion;
import com.integrador.campus.model.Cursos;
import com.integrador.campus.model.Estudiante;
import com.integrador.campus.model.Periodo;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;

import java.io.File;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Capa Service para el módulo de Boletines Académicos.
 * Coordina la generación del consolidado (vía SP o cálculo directo),
 * consultas y la exportación oficial del boletín a formato PDF con iText 7.
 */
public class BoletinService {

    private final BoletinDao boletinDao = new BoletinDao();
    private final CalificacionDao calificacionDao = new CalificacionDao();
    private final CursoDao cursoDao = new CursoDao();
    private final EstudianteDao estudianteDao = new EstudianteDao();
    private final PeriodoDao periodoDao = new PeriodoDao();
    private final AnioLectivoDao anioLectivoDao = new AnioLectivoDao();

    /**
     * Genera y persiste un boletín calculando promedio, materias aprobadas y reprobadas
     * a partir de las calificaciones del estudiante en el periodo y año seleccionados.
     */
    public Boletin generarBoletin(int idUsuario, int idRol, int idEstudiante, int idCurso, int anioLectivo, String periodo) throws Exception {
        if (idEstudiante <= 0 || idCurso <= 0 || anioLectivo <= 0 || periodo == null || periodo.trim().isEmpty()) {
            throw new IllegalArgumentException("Debe seleccionar curso, estudiante, año lectivo y periodo.");
        }

        Boletin boletin = new Boletin();
        boletin.setIdEstudiante(idEstudiante);
        boletin.setIdCurso(idCurso);
        boletin.setAnioLectivo(anioLectivo);
        boletin.setPeriodo(periodo.trim());

        if (idUsuario > 0 && idRol > 0) {
            ResultadoBoletinSP res = boletinDao.generarBoletinSP(idUsuario, idRol, boletin);
            if (!res.isExito()) {
                throw new IllegalArgumentException(res.getMensaje());
            }
            return boletin;
        }

        // Cálculo en capa Service si se invoca sin sesión explícita de usuario
        List<Calificacion> notas = calificacionDao.listarCalificacionesPorPeriodo(idEstudiante, anioLectivo, periodo.trim());
        if (notas.isEmpty()) {
            throw new IllegalArgumentException("No hay calificaciones registradas para este estudiante en el periodo seleccionado.");
        }

        double suma = 0;
        int aprobadas = 0;
        int reprobadas = 0;
        for (Calificacion c : notas) {
            suma += c.getNota();
            if (c.getNota() >= 3.0) {
                aprobadas++;
            } else {
                reprobadas++;
            }
        }
        double promedio = Math.round((suma / notas.size()) * 100.0) / 100.0;
        boletin.setPromedioGeneral(promedio);
        boletin.setAprobadas(aprobadas);
        boletin.setReprobadas(reprobadas);
        boletin.setEstadoBoletin(promedio >= 3.0 ? "Aprobó" : "Reprobó");

        if (!boletinDao.generarBoletin(boletin)) {
            throw new Exception("No fue posible guardar el boletín generado.");
        }
        return boletin;
    }

    /**
     * Actualiza el estado administrativo de un boletín existente.
     */
    public void actualizarEstadoBoletin(int idBoletin, String nuevoEstado) throws Exception {
        if (idBoletin <= 0 || nuevoEstado == null || nuevoEstado.trim().isEmpty()) {
            throw new IllegalArgumentException("Debe seleccionar un boletín y un estado válido.");
        }
        if (!boletinDao.actualizarEstadoBoletin(idBoletin, nuevoEstado.trim())) {
            throw new Exception("No se pudo actualizar el estado del boletín.");
        }
    }

    /**
     * Elimina un boletín por su identificador.
     */
    public void eliminarBoletin(int idBoletin) throws Exception {
        if (idBoletin <= 0) {
            throw new IllegalArgumentException("Identificador de boletín inválido.");
        }
        ResultadoOperacionSP res = boletinDao.eliminarBoletinSP(idBoletin);
        if (!res.isExito() && !boletinDao.eliminarBoletin(idBoletin)) {
            throw new Exception("No fue posible eliminar el boletín.");
        }
    }

    /**
     * Lista boletines aplicando reglas de visibilidad por rol.
     */
    public List<Boletin> listarBoletinesPorRol(
            String rol, int idUsuario, Integer idEstudiante, String filtro) throws SQLException {
        return boletinDao.listarBoletinesPorRol(rol, idUsuario, idEstudiante, filtro);
    }

    /**
     * Lista los cursos según el rol (DOCENTE solo ve sus cursos asignados).
     */
    public List<Cursos> listarCursosPorRol(String rol, int idUsuario) throws SQLException {
        String r = rol != null ? rol.trim().toUpperCase() : "";
        if ("DOCENTE".equals(r)) {
            return cursoDao.listarCursosPorUsuarioDocente(idUsuario);
        }
        if ("ESTUDIANTE".equals(r)) {
            Estudiante est = estudianteDao.buscarPorUsuario(idUsuario);
            return est != null ? cursoDao.listarCursosPorEstudiante(est.getIdEstudiante()) : List.of();
        }
        return cursoDao.listarCursos();
    }

    /**
     * Lista los estudiantes según el rol:
     * - ESTUDIANTE: solo él mismo.
     * - PADRE: solo sus hijos vinculados.
     * - Otros: estudiantes matriculados en el curso.
     */
    public List<Estudiante> listarEstudiantesPorRolYCurso(String rol, int idUsuario, int idCurso) throws SQLException {
        String r = rol != null ? rol.trim().toUpperCase() : "";
        if ("ESTUDIANTE".equals(r)) {
            Estudiante est = estudianteDao.buscarPorUsuario(idUsuario);
            return est != null ? List.of(est) : List.of();
        }
        if ("PADRE".equals(r)) {
            return estudianteDao.listarHijosPorUsuarioPadre(idUsuario);
        }
        return listarEstudiantesPorCurso(idCurso);
    }

    /**
     * Valida en el backend que el usuario autenticado tenga permiso para descargar el boletín
     * del estudiante indicado (prevención de vulnerabilidades IDOR para PADRE y ESTUDIANTE).
     */
    public void validarPermisoDescarga(String rol, int idUsuario, int idEstudiante) throws SQLException {
        String r = rol != null ? rol.trim().toUpperCase() : "";
        if ("ESTUDIANTE".equals(r)) {
            Estudiante est = estudianteDao.buscarPorUsuario(idUsuario);
            if (est == null || est.getIdEstudiante() != idEstudiante) {
                throw new IllegalArgumentException("Acceso denegado: solo puede descargar su propio boletín.");
            }
        } else if ("PADRE".equals(r)) {
            List<Estudiante> hijos = estudianteDao.listarHijosPorUsuarioPadre(idUsuario);
            boolean esHijo = hijos.stream().anyMatch(h -> h.getIdEstudiante() == idEstudiante);
            if (!esHijo) {
                throw new IllegalArgumentException("Acceso denegado: el estudiante seleccionado no está vinculado a su cuenta.");
            }
        }
    }

    /**
     * Lista todos los boletines o los filtra por coincidencia de texto.
     */
    public List<Boletin> listarBoletines(String filtro) throws SQLException {
        return boletinDao.listarTodosBoletines(filtro);
    }

    /**
     * Filtro en cascada (Curso -> Estudiantes) para el selector de Boletines.
     */
    public List<Estudiante> listarEstudiantesPorCurso(int idCurso) throws SQLException {
        if (idCurso <= 0) {
            return estudianteDao.listar("");
        }
        return estudianteDao.listarPorCurso(idCurso);
    }

    public List<Cursos> listarCursos() {
        return cursoDao.listarCursos();
    }

    public List<Periodo> listarPeriodos() {
        return periodoDao.listarPeriodos();
    }

    public List<AnioLectivo> listarAniosLectivos() throws SQLException {
        return anioLectivoDao.listaAnioLectivos("");
    }

    /**
     * Genera y exporta un documento PDF con el boletín de calificaciones del estudiante
     * utilizando la librería iText 7 incluida en el proyecto.
     */
    public File exportarBoletinPDF(
            File archivoDestino,
            int idEstudiante, String nombreEstudiante,
            String nombreCurso, int anioLectivo, String periodo) throws Exception {

        if (archivoDestino == null) {
            throw new IllegalArgumentException("Debe especificar la ruta de destino del archivo PDF.");
        }
        if (idEstudiante <= 0 || periodo == null || periodo.trim().isEmpty()) {
            throw new IllegalArgumentException("Debe seleccionar un estudiante y un periodo válido para exportar.");
        }

        List<Calificacion> notas = calificacionDao.listarCalificacionesPorPeriodo(idEstudiante, anioLectivo, periodo.trim());
        if (notas.isEmpty()) {
            throw new IllegalArgumentException("El estudiante no posee calificaciones registradas en el periodo " + periodo + " del año " + anioLectivo + ".");
        }

        DeviceRgb azulInstitucional = new DeviceRgb(25, 45, 80);
        DeviceRgb grisClaro = new DeviceRgb(245, 247, 251);

        try (PdfWriter writer = new PdfWriter(archivoDestino);
             PdfDocument pdfDoc = new PdfDocument(writer);
             Document doc = new Document(pdfDoc)) {

            // Encabezado institucional
            doc.add(new Paragraph("INSTITUCIÓN EDUCATIVA ATANASIO GIRARDOT")
                    .setFontSize(16)
                    .setBold()
                    .setFontColor(azulInstitucional)
                    .setTextAlignment(TextAlignment.CENTER));

            doc.add(new Paragraph("SISTEMA DE INFORMACIÓN ESCOLAR - CAMPUS SIE\nBOLETÍN DE CALIFICACIONES ACADÉMICAS")
                    .setFontSize(11)
                    .setTextAlignment(TextAlignment.CENTER)
                    .setMarginBottom(15));

            // Datos generales del estudiante
            Table infoTable = new Table(UnitValue.createPercentArray(new float[]{1, 2})).useAllAvailableWidth();
            infoTable.addCell(celdaInfo("Estudiante:", true, grisClaro));
            infoTable.addCell(celdaInfo(nombreEstudiante != null ? nombreEstudiante : "ID " + idEstudiante, false, ColorConstants.WHITE));
            infoTable.addCell(celdaInfo("Curso:", true, grisClaro));
            infoTable.addCell(celdaInfo(nombreCurso != null ? nombreCurso : "N/A", false, ColorConstants.WHITE));
            infoTable.addCell(celdaInfo("Año Lectivo / Periodo:", true, grisClaro));
            infoTable.addCell(celdaInfo(anioLectivo + " - " + periodo, false, ColorConstants.WHITE));
            infoTable.addCell(celdaInfo("Fecha de Emisión:", true, grisClaro));
            infoTable.addCell(celdaInfo(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")), false, ColorConstants.WHITE));
            doc.add(infoTable.setMarginBottom(15));

            // Tabla de calificaciones por asignatura
            Table notasTable = new Table(UnitValue.createPercentArray(new float[]{3, 1, 2, 3})).useAllAvailableWidth();
            String[] headers = {"Asignatura / Materia", "Nota", "Desempeño", "Observación"};
            for (String h : headers) {
                notasTable.addHeaderCell(new Cell()
                        .add(new Paragraph(h).setBold().setFontColor(ColorConstants.WHITE))
                        .setBackgroundColor(azulInstitucional)
                        .setTextAlignment(TextAlignment.CENTER));
            }

            double suma = 0;
            int aprobadas = 0;
            int reprobadas = 0;

            for (Calificacion c : notas) {
                double nota = c.getNota();
                suma += nota;
                if (nota >= 3.0) aprobadas++;
                else reprobadas++;

                String desempeno = nota >= 4.6 ? "Superior" : nota >= 4.0 ? "Alto" : nota >= 3.0 ? "Básico" : "Bajo";

                notasTable.addCell(new Cell().add(new Paragraph(c.getNombreMateria() != null ? c.getNombreMateria() : "Materia " + c.getIdMateria())));
                notasTable.addCell(new Cell().add(new Paragraph(String.format("%.2f", nota))).setTextAlignment(TextAlignment.CENTER));
                notasTable.addCell(new Cell().add(new Paragraph(desempeno)).setTextAlignment(TextAlignment.CENTER));
                notasTable.addCell(new Cell().add(new Paragraph(c.getObservacion() != null ? c.getObservacion() : "")));
            }
            doc.add(notasTable.setMarginBottom(15));

            double promedio = Math.round((suma / notas.size()) * 100.0) / 100.0;
            String estadoFinal = promedio >= 3.0 ? "APROBADO" : "REPROBADO";

            // Resumen académico
            Paragraph resumen = new Paragraph(String.format(
                    "RESUMEN DEL PERIODO   |   Promedio General: %.2f   |   Aprobadas: %d   |   Reprobadas: %d   |   Estado: %s",
                    promedio, aprobadas, reprobadas, estadoFinal))
                    .setBold()
                    .setFontSize(11)
                    .setFontColor(azulInstitucional)
                    .setTextAlignment(TextAlignment.CENTER)
                    .setBackgroundColor(grisClaro)
                    .setPadding(8);

            doc.add(resumen);
        }

        return archivoDestino;
    }

    private Cell celdaInfo(String texto, boolean negrita, com.itextpdf.kernel.colors.Color bg) {
        Paragraph p = new Paragraph(texto);
        if (negrita) p.setBold();
        return new Cell().add(p).setBackgroundColor(bg).setPadding(5);
    }
}
