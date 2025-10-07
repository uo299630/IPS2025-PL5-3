PRAGMA foreign_keys = ON;

-- =============================
-- TABLAS PRINCIPALES
-- =============================
<<<<<<< Upstream, based on origin/30525
=======

DROP TABLE IF EXISTS ListaEspera;
DROP TABLE IF EXISTS Matriculas;
DROP TABLE IF EXISTS Actividades;
DROP TABLE IF EXISTS Instalaciones;
DROP TABLE IF EXISTS Trimestre;
DROP TABLE IF EXISTS Monitores;
DROP TABLE IF EXISTS Solicitantes;
DROP TABLE IF EXISTS Administradores;

CREATE TABLE Administradores (
    dniAdministradores TEXT PRIMARY KEY,
    estado TEXT CHECK (estado IN ('activo','borrado')) NOT NULL DEFAULT 'activo'
);

CREATE TABLE Solicitantes (
    dniSolicitantes TEXT PRIMARY KEY,
    nombre TEXT NOT NULL,
    apellido TEXT NOT NULL,
    tieneTarjeta INTEGER CHECK (tieneTarjeta IN (0,1)) NOT NULL DEFAULT 0,
    estado TEXT CHECK (estado IN ('activo','borrado')) NOT NULL DEFAULT 'activo'
);

CREATE TABLE Monitores (
    dniMonitores TEXT PRIMARY KEY,
    nombre TEXT NOT NULL,
    apellido TEXT NOT NULL,
    actividadesQueImparte TEXT,
    estado TEXT CHECK (estado IN ('activo','borrado')) NOT NULL DEFAULT 'activo'
);

CREATE TABLE Trimestre (
    idTrimestre INTEGER PRIMARY KEY AUTOINCREMENT,
    fechaIni DATE NOT NULL,
    fechaFin DATE NOT NULL,
    numeroActividades INTEGER NOT NULL,
    estado TEXT CHECK (estado IN ('activo','borrado')) NOT NULL DEFAULT 'activo',
    fechaIniMatUni DATE,
    fechaFinMatUni DATE,
    fechaIniMatFam DATE,
    fechaFinMatFam DATE,
    fechaIniMatPub DATE,
    fechaFinMatPub DATE
);

CREATE TABLE Instalaciones (
    idInstalaciones INTEGER PRIMARY KEY AUTOINCREMENT,
    fechaIniReserva DATE NOT NULL,
    fechaFinReserva DATE NOT NULL,
    precio REAL NOT NULL,
    horaIniReserva TIME,
    horaFinReserva TIME,
    estado TEXT CHECK (estado IN ('activo','borrado')) NOT NULL DEFAULT 'activo'
);

CREATE TABLE Actividades (
    idActividad INTEGER PRIMARY KEY AUTOINCREMENT,
    nombre TEXT NOT NULL,
    plazasMin INTEGER NOT NULL,
    plazasMax INTEGER NOT NULL,
    fechaIni DATE NOT NULL,
    fechaFin DATE NOT NULL,
    tipo TEXT,
    dniMonitores TEXT NOT NULL,
    duracion TEXT,
    dias TEXT,
    responsable TEXT,
    anulada INTEGER CHECK (anulada IN (0,1)) DEFAULT 0,
    estado TEXT CHECK (estado IN ('activo','borrado','plazo_libre')) NOT NULL DEFAULT 'activo',
    idTrimestre INTEGER NOT NULL,
    FOREIGN KEY (dniMonitores) REFERENCES Monitores(dniMonitores),
    FOREIGN KEY (idTrimestre) REFERENCES Trimestre(idTrimestre)
);

CREATE TABLE Matriculas (
    idMatricula INTEGER PRIMARY KEY AUTOINCREMENT,
    dniSolicitante TEXT NOT NULL,
    idActividad INTEGER NOT NULL,
    precio REAL NOT NULL,
    fechaIni DATE NOT NULL,
    fechaFin DATE NOT NULL,
    estado TEXT CHECK (estado IN ('activo','borrado')) NOT NULL DEFAULT 'activo',
    FOREIGN KEY (dniSolicitante) REFERENCES Solicitantes(dniSolicitantes),
    FOREIGN KEY (idActividad) REFERENCES Actividades(idActividad)
);

CREATE TABLE ListaEspera (
    dniSolicitante TEXT NOT NULL,
    idActividad INTEGER NOT NULL,
    fechaInicioEspera DATE NOT NULL,
    puesto INTEGER NOT NULL,
    estado TEXT CHECK (estado IN ('activo','borrado')) NOT NULL DEFAULT 'activo',
    PRIMARY KEY (dniSolicitante, idActividad),
    FOREIGN KEY (dniSolicitante) REFERENCES Solicitantes(dniSolicitantes),
    FOREIGN KEY (idActividad) REFERENCES Actividades(idActividad)
);
>>>>>>> 36f3315 Primera historia de usuario acabada

DROP TABLE IF EXISTS ListaEspera;
DROP TABLE IF EXISTS Matriculas;
DROP TABLE IF EXISTS Actividades;
DROP TABLE IF EXISTS Instalaciones;
DROP TABLE IF EXISTS Trimestre;
DROP TABLE IF EXISTS Monitores;
DROP TABLE IF EXISTS Solicitantes;
DROP TABLE IF EXISTS Administradores;

CREATE TABLE Administradores (
dniAdministradores TEXT PRIMARY KEY,
estado TEXT CHECK (estado IN ('activo','borrado')) NOT NULL DEFAULT 'activo'
);

CREATE TABLE Solicitantes (
dniSolicitantes TEXT PRIMARY KEY,
nombre TEXT NOT NULL,
apellido TEXT NOT NULL,
tieneTarjeta INTEGER CHECK (tieneTarjeta IN (0,1)) NOT NULL DEFAULT 0,
estado TEXT CHECK (estado IN ('activo','borrado')) NOT NULL DEFAULT 'activo'
);

CREATE TABLE Monitores (
dniMonitores TEXT PRIMARY KEY,
nombre TEXT NOT NULL,
apellido TEXT NOT NULL,
actividadesQueImparte TEXT,
estado TEXT CHECK (estado IN ('activo','borrado')) NOT NULL DEFAULT 'activo'
);

CREATE TABLE Trimestre (
idTrimestre INTEGER PRIMARY KEY AUTOINCREMENT,
fechaIni DATE NOT NULL,
fechaFin DATE NOT NULL,
numeroActividades INTEGER NOT NULL,
estado TEXT CHECK (estado IN ('activo','borrado')) NOT NULL DEFAULT 'activo',
fechaIniMatUni DATE,
fechaFinMatUni DATE,
fechaIniMatFam DATE,
fechaFinMatFam DATE,
fechaIniMatPub DATE,
fechaFinMatPub DATE
);

CREATE TABLE Instalaciones (
idInstalaciones INTEGER PRIMARY KEY AUTOINCREMENT,
fechaIniReserva DATE NOT NULL,
fechaFinReserva DATE NOT NULL,
precio REAL NOT NULL,
horaIniReserva TIME,
horaFinReserva TIME,
estado TEXT CHECK (estado IN ('activo','borrado')) NOT NULL DEFAULT 'activo'
);

CREATE TABLE Actividades (
idActividad INTEGER PRIMARY KEY AUTOINCREMENT,
nombre TEXT NOT NULL,
plazasMin INTEGER NOT NULL,
plazasMax INTEGER NOT NULL,
fechaIni DATE NOT NULL,
fechaFin DATE NOT NULL,
tipo TEXT,
dniMonitores TEXT NOT NULL,
duracion TEXT,
dias TEXT,
responsable TEXT,
anulada INTEGER CHECK (anulada IN (0,1)) DEFAULT 0,
estado TEXT CHECK (estado IN ('activo','borrado','plazo_libre')) NOT NULL DEFAULT 'activo',
idTrimestre INTEGER NOT NULL,
FOREIGN KEY (dniMonitores) REFERENCES Monitores(dniMonitores),
FOREIGN KEY (idTrimestre) REFERENCES Trimestre(idTrimestre)
);

CREATE TABLE Matriculas (
idMatricula INTEGER PRIMARY KEY AUTOINCREMENT,
dniSolicitante TEXT NOT NULL,
idActividad INTEGER NOT NULL,
precio REAL NOT NULL,
fechaIni DATE NOT NULL,
fechaFin DATE NOT NULL,
estado TEXT CHECK (estado IN ('activo','borrado')) NOT NULL DEFAULT 'activo',
FOREIGN KEY (dniSolicitante) REFERENCES Solicitantes(dniSolicitantes),
FOREIGN KEY (idActividad) REFERENCES Actividades(idActividad)
);

CREATE TABLE ListaEspera (
dniSolicitante TEXT NOT NULL,
idActividad INTEGER NOT NULL,
fechaInicioEspera DATE NOT NULL,
puesto INTEGER NOT NULL,
estado TEXT CHECK (estado IN ('activo','borrado')) NOT NULL DEFAULT 'activo',
PRIMARY KEY (dniSolicitante, idActividad),
FOREIGN KEY (dniSolicitante) REFERENCES Solicitantes(dniSolicitantes),
FOREIGN KEY (idActividad) REFERENCES Actividades(idActividad)
);