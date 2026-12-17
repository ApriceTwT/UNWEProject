-- Run in SSMS as a database administrator. Safe to run again.
IF DB_ID(N'GameCollectionDB') IS NULL
    CREATE DATABASE GameCollectionDB;
GO
USE GameCollectionDB;
GO
IF OBJECT_ID(N'dbo.Games', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.Games (
        GameID INT IDENTITY(1,1) PRIMARY KEY,
        Title NVARCHAR(100) NOT NULL,
        Platform NVARCHAR(50) NOT NULL,
        Rating INT NOT NULL CHECK (Rating BETWEEN 1 AND 10)
    );
END;
GO
SELECT * FROM dbo.Games;
GO
