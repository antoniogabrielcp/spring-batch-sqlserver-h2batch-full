-- Cria o banco (se não existir)
IF NOT EXISTS(SELECT * FROM sys.databases WHERE name = 'AppDB')
BEGIN
    CREATE DATABASE AppDB;
END
GO

USE AppDB;

IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='person' AND xtype='U')
BEGIN
    CREATE TABLE person (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        name NVARCHAR(255),
        age INT
    );
END
GO