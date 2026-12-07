-- Jeu de démo, chargé uniquement avec le profil "demo". Rejoué à chaque modification du fichier.
TRUNCATE vol, avion, hangar, piste RESTART IDENTITY CASCADE;

INSERT INTO hangar (identifier, capacite, etat) VALUES
    ('H1', 3, 'DISPONIBLE'),
    ('H2', 2, 'DISPONIBLE'),
    ('H3', 4, 'MAINTENANCE');

INSERT INTO piste (identifier, longueur, etat) VALUES
    ('09L', 3200, 'OCCUPEE'),
    ('27R', 2700, 'OCCUPEE'),
    ('14', 1800, 'LIBRE'),
    ('32', 1800, 'MAINTENANCE');

INSERT INTO avion (immatriculation, type, capacite, etat, hangar_id) VALUES
    ('F-GKXA', 'Airbus A320', 180, 'DISPONIBLE', 'H1'),
    ('F-HBNC', 'Airbus A321neo', 220, 'DISPONIBLE', NULL),
    ('F-GSPZ', 'Boeing 777-200', 312, 'EN_VOL', NULL),
    ('F-HPJE', 'ATR 72-600', 70, 'MAINTENANCE', 'H2'),
    ('F-GRHZ', 'Embraer E190', 100, 'DISPONIBLE', 'H1');

INSERT INTO vol (origine, destination, heure_depart, heure_arrivee, statut, avion_id, piste_decollage_id, piste_atterrissage_id) VALUES
    ('GNB', 'CDG', now()::date + time '07:10', now()::date + time '08:20', 'PREVU', 'F-GKXA', '09L', NULL),
    ('GNB', 'BCN', now()::date + time '09:45', now()::date + time '11:15', 'PREVU', 'F-HBNC', NULL, NULL),
    ('JFK', 'GNB', now()::date + time '05:30', now()::date + time '13:40', 'EN_VOL', 'F-GSPZ', NULL, '27R'),
    ('GNB', 'NCE', now()::date - 1 + time '18:00', now()::date - 1 + time '19:05', 'TERMINE', 'F-GRHZ', NULL, NULL),
    ('GNB', 'AJA', now()::date + time '16:20', now()::date + time '17:30', 'ANNULE', 'F-GRHZ', NULL, NULL);
