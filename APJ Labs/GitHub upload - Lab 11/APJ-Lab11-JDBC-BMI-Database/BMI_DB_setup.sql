-- Lab 11: create the database and the BMI table
CREATE DATABASE IF NOT EXISTS BMI_DB;
USE BMI_DB;

CREATE TABLE IF NOT EXISTS BMI (
    PersonID   INT           PRIMARY KEY,           -- unique identifier for each person
    PersonName VARCHAR(50)   NOT NULL,              -- name of the person
    Weight     DECIMAL(5, 2) NOT NULL CHECK (Weight > 0),   -- kilograms, e.g. 72.50
    Height     DECIMAL(5, 2) NOT NULL CHECK (Height > 0)    -- centimetres, e.g. 178.00
);

-- a few sample rows to start with
INSERT INTO BMI (PersonID, PersonName, Weight, Height) VALUES
    (1, 'Amir Pulatov', 72.50, 178.00),
    (2, 'Sara Karimova', 55.00, 163.50),
    (3, 'Bekzod Aliyev', 88.20, 181.00);

SELECT * FROM BMI;
