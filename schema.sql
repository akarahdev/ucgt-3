CREATE DATABASE IF NOT EXISTS ucgt3;
USE ucgt3;

CREATE TABLE IF NOT EXISTS inventory_slots (
    id INT PRIMARY KEY AUTO_INCREMENT,
    player UUID,
    item VARCHAR(255)
);

CREATE INDEX IF NOT EXISTS idx_player_slots ON inventory_slots (player);

CREATE TABLE IF NOT EXISTS equipment (
    player UUID PRIMARY KEY,
    sword INT,
    bow INT,
    helmet INT,
    chestplate INT,
    leggings INT,
    boots INT
);

CREATE INDEX IF NOT EXISTS idx_player_equipment ON equipment (player);

CREATE TABLE IF NOT EXISTS players (
    player UUID PRIMARY KEY,
    username VARCHAR(16)
);

CREATE INDEX IF NOT EXISTS idx_player_data ON players (player);

CREATE TABLE IF NOT EXISTS coins (
    player UUID PRIMARY KEY,
    amount INT NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_player_coins ON coins (player);
