-- Active: 1782128378064@@127.0.0.1@3306@urgences_db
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

INSERT INTO patients (id, nom, prenom, priorite, heure_arrivee, motif_admission, archive) 
VALUES 
('P001', 'Martin', 'Lucas', 'ROUGE', '2026-07-04 08:30:00', 'Douleurs thoraciques intenses et dyspnée.', FALSE),
('P002', 'Dupont', 'Chloé', 'ORANGE', '2026-07-04 08:45:00', 'Suspicion de fracture du poignet droit après une chute.', FALSE),
('P003', 'Lefebvre', 'Thomas', 'VERT', '2026-07-04 09:15:00', 'Fièvre persistante à 39°C et vomissements.', FALSE),
('P004', 'Moreau', 'Sarah', 'VERT', '2026-07-04 09:20:00', 'Renouvellement d''ordonnance et légère coupure au doigt.', FALSE),
('P005', 'Rousseau', 'Julien', 'ROUGE', '2026-07-04 09:35:00', 'Perte de connaissance brève et état confusionnel.', FALSE);
