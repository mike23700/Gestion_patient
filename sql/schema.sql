CREATE DATABASE IF NOT EXISTS urgences_db;
USE urgences_db;

CREATE TABLE IF NOT EXISTS patients (
    id VARCHAR(64) PRIMARY KEY,
    nom VARCHAR(100) NOT NULL,
    prenom VARCHAR(100) NOT NULL,
    priorite VARCHAR(20) NOT NULL,
    heure_arrivee DATETIME NOT NULL,
    motif_admission TEXT,
    archive BOOLEAN NOT NULL DEFAULT FALSE
);
