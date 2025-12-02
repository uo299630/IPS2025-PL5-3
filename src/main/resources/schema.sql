PRAGMA foreign_keys = ON;

-- =============================
-- TABLAS PRINCIPALES
-- =============================

DROP TABLE IF EXISTS ListaEspera;
DROP TABLE IF EXISTS Matriculas;
DROP TABLE IF EXISTS Actividades;
DROP TABLE IF EXISTS Instalaciones;
DROP TABLE IF EXISTS Trimestre;
DROP TABLE IF EXISTS Monitores;
DROP TABLE IF EXISTS Solicitantes;
DROP TABLE IF EXISTS Administradores;
DROP TABLE IF EXISTS Asistencias;
DROP TABLE IF EXISTS Salas;
DROP TABLE IF EXISTS ReservasSalas;
DROP TABLE IF EXISTS Tarjetas;
DROP TABLE IF EXISTS Avisos;
DROP TABLE IF EXISTS Correos;          
DROP TABLE IF EXISTS CancelacionesActividad;
DROP TABLE IF EXISTS SolicitudesReserva;

CREATE TABLE Administradores (
    dniAdministradores TEXT PRIMARY KEY,
    estado TEXT CHECK (estado IN ('activo','borrado')) NOT NULL DEFAULT 'activo'
);

CREATE TABLE Solicitantes (
    dniSolicitantes TEXT PRIMARY KEY,
    nombre TEXT NOT NULL,
    apellido TEXT NOT NULL,
    esUniversitario INTEGER CHECK (esUniversitario IN (0,1)) NOT NULL DEFAULT 1,
    tieneTarjeta INTEGER CHECK (tieneTarjeta IN (0,1)) NOT NULL DEFAULT 0,
    estado TEXT CHECK (estado IN ('activo','borrado')) NOT NULL DEFAULT 'activo',
    telefono text,
    correo text,
    contraseña text,
    esEntidad INTEGER CHECK (esEntidad IN (0,1)) NOT NULL DEFAULT 0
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
    nombre TEXT NOT NULL,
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
    idActividad INTEGER,
    fechaIniReserva DATE,
    fechaFinReserva DATE,
    precio REAL NOT NULL,
    horaIniReserva TIME,
    horaFinReserva TIME,
    estado TEXT CHECK (estado IN ('reservado','sin reservar')) NOT NULL DEFAULT 'sin reservar',
    FOREIGN KEY (idActividad) REFERENCES Actividades(idActividad)
);

CREATE TABLE Actividades (
    idActividad INTEGER PRIMARY KEY AUTOINCREMENT,
    nombre TEXT NOT NULL,
    plazasMin INTEGER NOT NULL,
    plazasMax INTEGER NOT NULL,
    fechaIni DATE NOT NULL,
    fechaFin DATE NOT NULL,
    tipo TEXT,
    dniMonitores TEXT,
    duracion INTEGER NOT NULL,
    dias TEXT,
    responsable TEXT,
    horaIni TIME,
    horaFin TIME,
    anulada INTEGER CHECK (anulada IN (0,1)) DEFAULT 0,
    estado TEXT CHECK (estado IN ('activo','borrado','plazo_libre','inactivo')) NOT NULL DEFAULT 'inactivo',
    idTrimestre INTEGER NOT NULL,
    precio REAL NOT NULL,
    FOREIGN KEY (dniMonitores) REFERENCES Monitores(dniMonitores),
    FOREIGN KEY (idTrimestre) REFERENCES Trimestre(idTrimestre)
);

CREATE TABLE Salas(
	idSala INTEGER PRIMARY KEY AUTOINCREMENT,
	nombre text not null,
	idActividad INTEGER,
	idInstalaciones INTEGER NOT NULL,
	estado TEXT CHECK (estado IN ('reservado','sin reservar')) NOT NULL DEFAULT 'sin reservar',
	FOREIGN KEY (idInstalaciones) References Instalaciones(idInstalaciones)
);

CREATE TABLE ReservasSalas (
    idReservaSala INTEGER PRIMARY KEY AUTOINCREMENT,
    idSala INTEGER NOT NULL,
    idActividad INTEGER,
    fechaIni DATE NOT NULL,
    fechaFin DATE NOT NULL,
    horaInicio TIME NOT NULL,
    horaFin TIME NOT NULL,
    idSolicitante text,
    estado TEXT CHECK (estado IN ('reservado','cancelado','finalizado')) NOT NULL DEFAULT 'reservado',
    FOREIGN KEY (idSala) REFERENCES Salas(idSala),
    FOREIGN KEY (idActividad) REFERENCES Actividades(idActividad)
);

CREATE TABLE Matriculas (
    idMatricula INTEGER PRIMARY KEY AUTOINCREMENT,
    dniSolicitante TEXT NOT NULL,
    idActividad INTEGER NOT NULL,
    precio REAL NOT NULL,
    fechaIni DATE NOT NULL,
    fechaFin DATE NOT NULL,
    estado TEXT CHECK (estado IN ('activo','borrado')) NOT NULL DEFAULT 'activo',
    estadoActSolicitante TEXT CHECK (estadoActSolicitante IN ('matriculada', 'anulada', 'admitida')) NOT NULL DEFAULT 'matriculada',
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

CREATE TABLE Asistencias (
	idAsistencia INTEGER PRIMARY KEY AUTOINCREMENT,
	idActividad INTEGER NOT NULL,
	dniSolicitante TEXT NOT NULL,
	fecha DATE NOT NULL,
	presente INTEGER CHECK (presente IN (0,1)) DEFAULT 0,
	estado TEXT CHECK (estado IN ('activo','borrado')) NOT NULL DEFAULT 'activo',
	FOREIGN KEY (idActividad) REFERENCES Actividades(idActividad),
    FOREIGN KEY (dniSolicitante) REFERENCES Solicitantes(dniSolicitantes)
);

CREATE TABLE Tarjetas (
    idTarjeta INTEGER PRIMARY KEY AUTOINCREMENT,
    dniSolicitante TEXT NOT NULL,
    numeroTarjeta TYPE VARCHAR(16) NOT NULL,
    fechaCaducidad TEXT NOT NULL,
    cvv INTEGER NOT NULL,
    titular TEXT NOT NULL,
    FOREIGN KEY (dniSolicitante) REFERENCES Solicitantes(dniSolicitantes)
);

CREATE TABLE Avisos (
    idAviso INTEGER PRIMARY KEY AUTOINCREMENT,
    dniSolicitante TEXT NOT NULL,
    telefono TEXT NOT NULL,
    idActividad INTEGER NOT NULL,
    fechaAviso DATETIME NOT NULL DEFAULT (datetime('now')),
     tipoAviso TEXT CHECK (tipoAviso IN 
        ('CAMBIO_GLOBAL', 'CANCELACION_DIA', 'CANCELACION_ACTIVIDAD','OTRO')
    ) NOT NULL,
    fechaAfectada DATE,   
    mensaje TEXT NOT NULL,
    notificado BOOLEAN NOT NULL DEFAULT 0,
    FOREIGN KEY (dniSolicitante) REFERENCES Solicitantes(dniSolicitantes),
    FOREIGN KEY (idActividad) REFERENCES Actividades(idActividad)
);

CREATE TABLE Correos (
    idCorreo INTEGER PRIMARY KEY AUTOINCREMENT,
    dniSolicitante TEXT NOT NULL,
    asunto TEXT NOT NULL,
    mensaje TEXT NOT NULL,
    fechaEnvio DATETIME NOT NULL DEFAULT (datetime('now', 'localtime')),
    leido INTEGER CHECK (leido IN (0,1)) NOT NULL DEFAULT 0,
    estado TEXT CHECK (estado IN ('enviado','borrado')) NOT NULL DEFAULT 'enviado',
    FOREIGN KEY (dniSolicitante) REFERENCES Solicitantes(dniSolicitantes)
);

CREATE TABLE CancelacionesActividad (
    idCancelacion INTEGER PRIMARY KEY AUTOINCREMENT,
    idActividad INTEGER NOT NULL,
    fecha DATE NOT NULL,
    motivo TEXT,
    FOREIGN KEY (idActividad) REFERENCES Actividades(idActividad)
);

CREATE TABLE SolicitudesReserva (
	idSolicitud INTEGER PRIMARY KEY AUTOINCREMENT,
	dniSolicitante TEXT NOT NULL,
	idSala INTEGER NOT NULL,
    fechaIni DATE NOT NULL,
    fechaFin DATE NOT NULL,
    horaInicio TIME NOT NULL,
    horaFin TIME NOT NULL,
    estado TEXT CHECK (estado IN ('pendiente','aceptada','rechazada')) NOT NULL DEFAULT 'pendiente',
    FOREIGN KEY (dniSolicitante) REFERENCES Solicitantes(dniSolicitantes),
    FOREIGN KEY (idSala) REFERENCES Salas(idSala)
);