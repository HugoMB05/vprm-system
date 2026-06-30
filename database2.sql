-- =====================================================================
-- SCRIPT DE DESPLIEGUE OFICIAL CORREGIDO - BASE DE DATOS: VPRM_DB
-- =====================================================================

USE master;
GO

-- 1. Creación de la Base de Datos con el nombre exacto de tu configuración Java
IF NOT EXISTS (SELECT name FROM sys.databases WHERE name = N'VPRM_DB')
BEGIN
    CREATE DATABASE VPRM_DB;
    PRINT '¡Base de datos VPRM_DB creada con éxito!';
END
GO

USE VPRM_DB;
GO

-- =====================================================================
-- 2. CREACIÓN DE LA INFRAESTRUCTURA DE TABLAS (DDL)
-- =====================================================================

-- Tabla: estudiantes
CREATE TABLE dbo.estudiantes (
    codigo_estudiante VARCHAR(50) NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    huella_id INT NULL,
    CONSTRAINT PK_estudiantes PRIMARY KEY (codigo_estudiante)
);
GO

-- Tabla: sesiones (CORREGIDA PARA SPRING BOOT/HIBERNATE)
CREATE TABLE dbo.sesiones (
    id_sesion INT IDENTITY(1,1) NOT NULL,
    nombre_sesion VARCHAR(100) NOT NULL, -- <-- CAMBIADO DE 'nombre' A 'nombre_sesion'
    duracion_minutos INT NOT NULL,
    fecha_inicio DATETIME NOT NULL DEFAULT GETDATE(),
    fecha_fin DATETIME NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'Activa', -- 'Activa' o 'Inactiva'
    CONSTRAINT PK_sesiones PRIMARY KEY (id_sesion)
);
GO

-- Tabla: asistencia_puestos
CREATE TABLE dbo.asistencia_puestos (
    id_asistencia INT IDENTITY(1,1) NOT NULL,
    id_sesion INT NOT NULL,
    id_modulo INT NOT NULL, -- 1 para Módulo 01, 2 para Módulo 02
    codigo_estudiante VARCHAR(50) NULL,
    hora_registro_huella DATETIME NULL,
    tiempo_presente_seg INT NOT NULL DEFAULT 0,
    tiempo_ausencia_seg INT NOT NULL DEFAULT 0,
    estado_actual VARCHAR(50) NOT NULL DEFAULT 'Disponible', -- 'Disponible', 'Presente', 'Ausencia temporal'
    CONSTRAINT PK_asistencia_puestos PRIMARY KEY (id_asistencia),
    CONSTRAINT FK_asistencia_sesion FOREIGN KEY (id_sesion) 
        REFERENCES dbo.sesiones (id_sesion) ON DELETE CASCADE,
    CONSTRAINT FK_asistencia_estudiante FOREIGN KEY (codigo_estudiante) 
        REFERENCES dbo.estudiantes (codigo_estudiante) ON DELETE SET NULL
);
GO

-- =====================================================================
-- 3. CARGA DE DATOS OFICIALES DE EXPOSITORES (DML)
-- =====================================================================
INSERT INTO dbo.estudiantes (codigo_estudiante, nombre, huella_id)
VALUES 
('20241209J', 'Hugo Brayan Melgarejo Blanco', 1),
('20241106F', 'Walter Rodrigo Vargas Melgar', 2);
('20241054F', 'Christopher Joshua Pérez Puma', 3),
('20241052C', 'Adriano Nicolas Reyes Valdivia', 4);
GO

PRINT '¡Estructura completa corregida y datos maestros cargados correctamente en VPRM_DB!';
GO
