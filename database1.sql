USE VPRM_DB;
GO

-- 1. Si el usuario de base de datos ya existe dentro de VPRM_DB, lo remapeamos al login global
IF EXISTS (SELECT * FROM sys.database_principals WHERE name = N'vprm_user')
BEGIN
    ALTER USER vprm_user WITH LOGIN = vprm_user;
END
ELSE
BEGIN
    -- 2. Si no existe en la base de datos, lo creamos a partir del login existente
    CREATE USER vprm_user FOR LOGIN vprm_user;
END
GO

-- 3. Le asignamos los permisos de lectura, escritura y administración de tablas (DDL)
ALTER ROLE db_owner ADD MEMBER vprm_user;
GO

PRINT '¡Permisos asignados correctamente a vprm_user sobre VPRM_DB!';
GO
