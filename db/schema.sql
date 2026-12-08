CREATE TABLE IF NOT EXISTS decisiones_adaptativas (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    fecha TEXT NOT NULL,
    rendimiento TEXT NOT NULL,
    estrategia TEXT NOT NULL,
    motivo TEXT NOT NULL
);