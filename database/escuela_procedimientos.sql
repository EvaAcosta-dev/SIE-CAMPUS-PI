-- Procedimientos almacenados del Sistema de Gestion Escolar (Campus).
-- Cubren los cuatro verbos: insertar, actualizar, borrar y consultar.
-- Se ejecutan despues de los 20 scripts de database/.

USE escuela;

DELIMITER $$

-- ============================================================
-- 1. INSERTAR - sp_registrar_matricula_estudiante (RF.10)
-- ============================================================
DROP PROCEDURE IF EXISTS sp_registrar_matricula_estudiante$$
CREATE PROCEDURE sp_registrar_matricula_estudiante(
    IN  p_nombre           VARCHAR(100),
    IN  p_apellido         VARCHAR(100),
    IN  p_correo           VARCHAR(100),
    IN  p_contrasena       VARCHAR(255),
    IN  p_num_documento    VARCHAR(15),
    IN  p_fecha_nacimiento DATE,
    IN  p_telefono         VARCHAR(15),
    IN  p_id_curso         INT,
    IN  p_anio_lectivo     SMALLINT,
    OUT p_id_estudiante    INT,
    OUT p_mensaje          VARCHAR(255)
)
proc: BEGIN
    DECLARE v_id_rol     INT DEFAULT NULL;
    DECLARE v_id_usuario INT DEFAULT NULL;
    DECLARE v_id_anio    INT DEFAULT NULL;
    DECLARE v_existe     INT DEFAULT 0;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        SET p_id_estudiante = NULL;
        SET p_mensaje = 'No fue posible registrar la matricula. No se guardo ningun dato.';
    END;

    SET p_id_estudiante = NULL;
    SET p_mensaje       = NULL;

    -- Campos obligatorios
    IF p_nombre IS NULL OR TRIM(p_nombre) = ''
       OR p_apellido IS NULL OR TRIM(p_apellido) = ''
       OR p_correo IS NULL OR TRIM(p_correo) = ''
       OR p_contrasena IS NULL OR TRIM(p_contrasena) = ''
       OR p_num_documento IS NULL OR TRIM(p_num_documento) = ''
       OR p_fecha_nacimiento IS NULL
       OR p_id_curso IS NULL OR p_anio_lectivo IS NULL THEN
        SET p_mensaje = 'Debe diligenciar todos los campos obligatorios.';
        LEAVE proc;
    END IF;

    -- Fecha de nacimiento anterior a hoy
    IF p_fecha_nacimiento >= CURDATE() THEN
        SET p_mensaje = 'La fecha de nacimiento no es valida.';
        LEAVE proc;
    END IF;

    -- Correo unico
    SELECT COUNT(*) INTO v_existe FROM usuario WHERE Correo = p_correo;
    IF v_existe > 0 THEN
        SET p_mensaje = 'El correo electronico ya se encuentra registrado.';
        LEAVE proc;
    END IF;

    -- Documento unico
    SELECT COUNT(*) INTO v_existe FROM estudiante WHERE num_documento = p_num_documento;
    IF v_existe > 0 THEN
        SET p_mensaje = 'El numero de documento ya se encuentra registrado.';
        LEAVE proc;
    END IF;

    -- El curso debe existir
    SELECT COUNT(*) INTO v_existe FROM curso WHERE id_curso = p_id_curso;
    IF v_existe = 0 THEN
        SET p_mensaje = 'El curso indicado no existe.';
        LEAVE proc;
    END IF;

    -- El curso debe pertenecer al anio lectivo indicado
    SELECT MAX(al.id_anio) INTO v_id_anio
      FROM curso c
      JOIN anio_lectivo al ON al.id_anio = c.id_anio
     WHERE c.id_curso = p_id_curso
       AND al.anio = p_anio_lectivo;

    IF v_id_anio IS NULL THEN
        SET p_mensaje = 'El curso no pertenece al anio lectivo indicado.';
        LEAVE proc;
    END IF;

    SELECT MAX(id_rol) INTO v_id_rol FROM rol WHERE nombre_rol = 'ESTUDIANTE';
    IF v_id_rol IS NULL THEN
        SET p_mensaje = 'No esta configurado el rol ESTUDIANTE.';
        LEAVE proc;
    END IF;

    START TRANSACTION;

    INSERT INTO usuario (Nombre, Apellido, Correo, Contrasena, id_rol, activo)
    VALUES (p_nombre, p_apellido, p_correo, p_contrasena, v_id_rol, 1);
    SET v_id_usuario = LAST_INSERT_ID();

    INSERT INTO estudiante (id_usuario, nombre, apellido, num_documento,
                            fecha_nacimiento, telefono)
    VALUES (v_id_usuario, p_nombre, p_apellido, p_num_documento,
            p_fecha_nacimiento, p_telefono);
    SET p_id_estudiante = LAST_INSERT_ID();

    -- El vinculo con el curso vive en matricula, no en estudiante.
    INSERT INTO matricula (id_estudiante, id_curso, estado, observacion)
    VALUES (p_id_estudiante, p_id_curso, 'ACTIVO',
            'Matricula creada por sp_registrar_matricula_estudiante');

    COMMIT;

    SET p_mensaje = 'Matricula registrada correctamente.';
END$$


-- ============================================================
-- 2. INSERTAR - sp_registrar_calificacion (RF.12)
-- ============================================================
DROP PROCEDURE IF EXISTS sp_registrar_calificacion$$
CREATE PROCEDURE sp_registrar_calificacion(
    IN  p_id_usuario      INT,
    IN  p_id_estudiante   INT,
    IN  p_id_materia      INT,
    IN  p_nota            DECIMAL(3,2),
    IN  p_fecha_registro  DATE,
    OUT p_id_calificacion INT,
    OUT p_mensaje         VARCHAR(255)
)
proc: BEGIN
    DECLARE v_id_docente INT DEFAULT NULL;
    DECLARE v_id_curso   INT DEFAULT NULL;
    DECLARE v_id_anio    INT DEFAULT NULL;
    DECLARE v_anio       INT DEFAULT NULL;
    DECLARE v_periodo    VARCHAR(30) DEFAULT NULL;
    DECLARE v_existe     INT DEFAULT 0;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        SET p_id_calificacion = NULL;
        SET p_mensaje = 'No fue posible registrar la calificacion. No se guardo ningun dato.';
    END;

    SET p_id_calificacion = NULL;
    SET p_mensaje         = NULL;

    -- Campos obligatorios
    IF p_id_usuario IS NULL OR p_id_estudiante IS NULL OR p_id_materia IS NULL
       OR p_nota IS NULL OR p_fecha_registro IS NULL THEN
        SET p_mensaje = 'Debe diligenciar todos los campos obligatorios.';
        LEAVE proc;
    END IF;

    -- Rango de la nota
    IF p_nota < 0.00 OR p_nota > 5.00 THEN
        SET p_mensaje = 'La nota debe estar entre 0.0 y 5.0.';
        LEAVE proc;
    END IF;

    -- El estudiante debe existir
    SELECT COUNT(*) INTO v_existe FROM estudiante WHERE id_estudiante = p_id_estudiante;
    IF v_existe = 0 THEN
        SET p_mensaje = 'El estudiante indicado no existe.';
        LEAVE proc;
    END IF;

    -- Curso activo del estudiante
    SELECT MAX(id_curso) INTO v_id_curso
      FROM matricula
     WHERE id_estudiante = p_id_estudiante
       AND estado IN ('ACTIVO', 'ACTIVA');

    IF v_id_curso IS NULL THEN
        SET p_mensaje = 'El estudiante no tiene una matricula activa.';
        LEAVE proc;
    END IF;

    -- El docente solo califica materias que tiene asignadas
    SELECT MAX(id_docente) INTO v_id_docente
      FROM docente WHERE id_usuario = p_id_usuario;

    SELECT COUNT(*) INTO v_existe
      FROM asignacion_docente
     WHERE id_docente = v_id_docente
       AND id_materia = p_id_materia
       AND id_curso   = v_id_curso
       AND estado     = 'ACTIVA';

    IF v_id_docente IS NULL OR v_existe = 0 THEN
        SET p_mensaje = 'El docente no tiene asignada esa materia en el curso del estudiante.';
        LEAVE proc;
    END IF;

    -- La fecha debe pertenecer al anio lectivo del curso
    SELECT MAX(al.anio), MAX(al.id_anio)
      INTO v_anio, v_id_anio
      FROM curso c
      JOIN anio_lectivo al ON al.id_anio = c.id_anio
     WHERE c.id_curso = v_id_curso;

    IF v_anio IS NULL OR YEAR(p_fecha_registro) <> v_anio THEN
        SET p_mensaje = 'La fecha no corresponde al anio lectivo del curso.';
        LEAVE proc;
    END IF;

    -- Periodo segun la fecha
    SELECT MAX(p.nombre_periodo) INTO v_periodo
      FROM periodos p
     WHERE p.id_anio = v_id_anio
       AND p.fecha_inicio IS NOT NULL
       AND p.fecha_fin IS NOT NULL
       AND p_fecha_registro BETWEEN p.fecha_inicio AND p.fecha_fin;

    IF v_periodo IS NULL THEN
        SET p_mensaje = 'La fecha no corresponde a un periodo registrado del anio lectivo.';
        LEAVE proc;
    END IF;

    -- Sin duplicar la nota de esa materia en ese periodo
    SELECT COUNT(*) INTO v_existe
      FROM calificacion
     WHERE id_estudiante = p_id_estudiante
       AND id_materia    = p_id_materia
       AND id_curso      = v_id_curso
       AND anio_lectivo  = v_anio
       AND periodo       = v_periodo;

    IF v_existe > 0 THEN
        SET p_mensaje = 'Ya existe una calificacion registrada en este periodo.';
        LEAVE proc;
    END IF;

    START TRANSACTION;

    INSERT INTO calificacion (id_estudiante, id_materia, id_curso, nota, periodo, anio_lectivo)
    VALUES (p_id_estudiante, p_id_materia, v_id_curso, p_nota, v_periodo, v_anio);
    SET p_id_calificacion = LAST_INSERT_ID();

    COMMIT;

    SET p_mensaje = 'Calificacion registrada correctamente.';
END$$


-- ============================================================
-- 3. ACTUALIZAR - sp_actualizar_calificacion
-- ============================================================
DROP PROCEDURE IF EXISTS sp_actualizar_calificacion$$
CREATE PROCEDURE sp_actualizar_calificacion(
    IN  p_id_calificacion INT,
    IN  p_nota            DECIMAL(3,2),
    IN  p_observacion     TEXT,
    OUT p_filas           INT,
    OUT p_mensaje         VARCHAR(255)
)
proc: BEGIN
    DECLARE v_existe INT DEFAULT 0;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        SET p_filas   = 0;
        SET p_mensaje = 'No fue posible actualizar la calificacion.';
    END;

    SET p_filas   = 0;
    SET p_mensaje = NULL;

    IF p_id_calificacion IS NULL OR p_nota IS NULL THEN
        SET p_mensaje = 'Debe indicar la calificacion y la nota.';
        LEAVE proc;
    END IF;

    IF p_nota < 0.00 OR p_nota > 5.00 THEN
        SET p_mensaje = 'La nota debe estar entre 0.0 y 5.0.';
        LEAVE proc;
    END IF;

    SELECT COUNT(*) INTO v_existe FROM calificacion WHERE id_calificacion = p_id_calificacion;
    IF v_existe = 0 THEN
        SET p_mensaje = 'La calificacion indicada no existe.';
        LEAVE proc;
    END IF;

    START TRANSACTION;

    UPDATE calificacion
       SET nota        = p_nota,
           observacion = p_observacion
     WHERE id_calificacion = p_id_calificacion;
    SET p_filas = ROW_COUNT();

    COMMIT;

    SET p_mensaje = 'Calificacion actualizada correctamente.';
END$$


-- ============================================================
-- 4. BORRAR - sp_eliminar_calificacion
-- ============================================================
DROP PROCEDURE IF EXISTS sp_eliminar_calificacion$$
CREATE PROCEDURE sp_eliminar_calificacion(
    IN  p_id_calificacion INT,
    OUT p_filas           INT,
    OUT p_mensaje         VARCHAR(255)
)
proc: BEGIN
    DECLARE v_existe INT DEFAULT 0;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        SET p_filas   = 0;
        SET p_mensaje = 'No fue posible eliminar la calificacion.';
    END;

    SET p_filas   = 0;
    SET p_mensaje = NULL;

    IF p_id_calificacion IS NULL THEN
        SET p_mensaje = 'Debe indicar la calificacion a eliminar.';
        LEAVE proc;
    END IF;

    SELECT COUNT(*) INTO v_existe FROM calificacion WHERE id_calificacion = p_id_calificacion;
    IF v_existe = 0 THEN
        SET p_mensaje = 'La calificacion indicada no existe.';
        LEAVE proc;
    END IF;

    START TRANSACTION;

    DELETE FROM calificacion WHERE id_calificacion = p_id_calificacion;
    SET p_filas = ROW_COUNT();

    COMMIT;

    SET p_mensaje = 'Calificacion eliminada correctamente.';
END$$


-- ============================================================
-- 5. CONSULTAR - sp_generar_boletin (RF.16)
-- Devuelve parametros OUT y ademas un conjunto de resultados con
-- las notas por materia.
-- ============================================================
DROP PROCEDURE IF EXISTS sp_generar_boletin$$
CREATE PROCEDURE sp_generar_boletin(
    IN  p_id_usuario        INT,
    IN  p_id_rol            INT,
    IN  p_id_estudiante     INT,
    IN  p_anio_lectivo      SMALLINT,
    OUT p_nombre_estudiante VARCHAR(200),
    OUT p_curso             VARCHAR(200),
    OUT p_promedio          DECIMAL(4,2),
    OUT p_aprobadas         INT,
    OUT p_reprobadas        INT,
    OUT p_estado            VARCHAR(20),
    OUT p_mensaje           VARCHAR(255)
)
proc: BEGIN
    DECLARE v_autorizado INT DEFAULT 0;
    DECLARE v_id_curso   INT DEFAULT NULL;
    DECLARE v_id_docente INT DEFAULT NULL;
    DECLARE v_id_padre   INT DEFAULT NULL;
    DECLARE v_id_rol_doc INT DEFAULT NULL;
    DECLARE v_id_rol_est INT DEFAULT NULL;
    DECLARE v_id_rol_pad INT DEFAULT NULL;
    DECLARE v_existe     INT DEFAULT 0;
    DECLARE v_total      INT DEFAULT 0;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        SET p_mensaje = 'No fue posible generar el boletin.';
    END;

    SET p_nombre_estudiante = NULL;
    SET p_curso             = NULL;
    SET p_promedio          = NULL;
    SET p_aprobadas         = NULL;
    SET p_reprobadas        = NULL;
    SET p_estado            = NULL;
    SET p_mensaje           = NULL;

    IF p_id_usuario IS NULL OR p_id_rol IS NULL
       OR p_id_estudiante IS NULL OR p_anio_lectivo IS NULL THEN
        SET p_mensaje = 'Debe indicar el estudiante y el anio lectivo.';
        LEAVE proc;
    END IF;

    SELECT COUNT(*) INTO v_existe
      FROM usuario WHERE id_usuario = p_id_usuario AND id_rol = p_id_rol;
    IF v_existe = 0 THEN
        SET p_mensaje = 'Usuario o rol no valido.';
        LEAVE proc;
    END IF;

    SELECT MAX(id_curso) INTO v_id_curso
      FROM matricula
     WHERE id_estudiante = p_id_estudiante
       AND estado IN ('ACTIVO', 'ACTIVA');

    SELECT MAX(id_rol) INTO v_id_rol_doc FROM rol WHERE nombre_rol = 'DOCENTE';
    SELECT MAX(id_rol) INTO v_id_rol_est FROM rol WHERE nombre_rol = 'ESTUDIANTE';
    SELECT MAX(id_rol) INTO v_id_rol_pad FROM rol WHERE nombre_rol = 'PADRE';

    -- Permiso segun el rol (RNF.05)
    IF p_id_rol = 1 THEN
        SET v_autorizado = 1;

    ELSEIF p_id_rol = v_id_rol_doc THEN
        SELECT MAX(id_docente) INTO v_id_docente
          FROM docente WHERE id_usuario = p_id_usuario;
        SELECT COUNT(*) INTO v_existe
          FROM asignacion_docente
         WHERE id_docente = v_id_docente AND id_curso = v_id_curso;
        IF v_existe > 0 THEN SET v_autorizado = 1; END IF;

    ELSEIF p_id_rol = v_id_rol_est THEN
        SELECT COUNT(*) INTO v_existe
          FROM estudiante
         WHERE id_estudiante = p_id_estudiante AND id_usuario = p_id_usuario;
        IF v_existe > 0 THEN SET v_autorizado = 1; END IF;

    ELSEIF p_id_rol = v_id_rol_pad THEN
        SELECT MAX(id_padre) INTO v_id_padre
          FROM padre WHERE id_usuario = p_id_usuario;
        SELECT COUNT(*) INTO v_existe
          FROM rel_padre_estudiante
         WHERE id_padre = v_id_padre AND id_estudiante = p_id_estudiante;
        IF v_existe > 0 THEN SET v_autorizado = 1; END IF;

    ELSE
        SET p_mensaje = 'Rol no autorizado.';
        LEAVE proc;
    END IF;

    IF v_autorizado = 0 THEN
        SET p_mensaje = 'No tiene permisos para consultar la informacion de este estudiante.';
        LEAVE proc;
    END IF;

    SELECT MAX(CONCAT(e.nombre, ' ', e.apellido)) INTO p_nombre_estudiante
      FROM estudiante e WHERE e.id_estudiante = p_id_estudiante;

    SELECT MAX(CONCAT(c.nombre_curso, ' - ', g.nombre_visible)) INTO p_curso
      FROM curso c
      JOIN grado g ON g.id_grado = c.id_grado
     WHERE c.id_curso = v_id_curso;

    -- Debe haber calificaciones
    SELECT COUNT(*) INTO v_total
      FROM calificacion
     WHERE id_estudiante = p_id_estudiante AND anio_lectivo = p_anio_lectivo;

    IF v_total = 0 THEN
        SET p_mensaje = 'No hay calificaciones registradas para generar el boletin.';
        LEAVE proc;
    END IF;

    -- Consolidado
    SELECT ROUND(AVG(nota), 2),
           SUM(CASE WHEN nota >= 3.0 THEN 1 ELSE 0 END),
           SUM(CASE WHEN nota <  3.0 THEN 1 ELSE 0 END)
      INTO p_promedio, p_aprobadas, p_reprobadas
      FROM calificacion
     WHERE id_estudiante = p_id_estudiante AND anio_lectivo = p_anio_lectivo;

    IF p_promedio >= 3.0 THEN
        SET p_estado = 'APROBADO';
    ELSE
        SET p_estado = 'REPROBADO';
    END IF;

    SET p_mensaje = 'Boletin generado correctamente.';

    -- Conjunto de resultados: notas por materia
    SELECT m.nombre_materia AS materia,
           c.periodo        AS periodo,
           c.nota           AS nota,
           CASE WHEN c.nota >= 3.0 THEN 'APROBADA' ELSE 'REPROBADA' END AS estado_materia
      FROM calificacion c
      JOIN materia m ON m.id_materia = c.id_materia
     WHERE c.id_estudiante = p_id_estudiante
       AND c.anio_lectivo  = p_anio_lectivo
     ORDER BY m.nombre_materia;
END$$

DELIMITER ;
