PRAGMA foreign_keys = ON;

-- =============================
-- LIMPIEZA COMPLETA
-- =============================
DELETE FROM ListaEspera;
DELETE FROM Matriculas;
DELETE FROM Actividades;
DELETE FROM Instalaciones;
DELETE FROM Trimestre;
DELETE FROM Monitores;
DELETE FROM Solicitantes;
DELETE FROM Administradores;
DELETE FROM Salas;
DELETE FROM ReservasSalas;

-- =============================
-- ADMINISTRADORES Y MONITORES
-- =============================
INSERT INTO Administradores VALUES ('11111111A','activo');
INSERT INTO Monitores VALUES ('77777777G','Ana','Rodríguez','Yoga, Pilates','activo');
INSERT INTO Monitores VALUES ('88888888H','Miguel','Sánchez','Fútbol, Baloncesto','activo');

-- =============================
-- TRIMESTRES
-- =============================
INSERT INTO Trimestre (nombre,fechaIni,fechaFin,numeroActividades,estado) VALUES
('Trimestre Invierno','2025-11-01','2025-12-31',5,'activo');

-- =============================
-- ACTIVIDADES (franjas de 1 hora)
-- =============================
INSERT INTO Actividades (nombre, plazasMin, plazasMax, fechaIni, fechaFin, tipo, dniMonitores, duracion, dias, responsable, anulada, estado, idTrimestre, precio, horaIni, horaFin) VALUES
('Yoga Mañana',5,20,'2025-11-01','2025-12-31','Interior','77777777G',60,'Lunes','Ana Rodríguez',0,'activo',1,40.00,'09:00','10:00'),
('Pilates Medio Día',5,15,'2025-11-01','2025-12-31','Interior','77777777G',60,'Martes','Ana Rodríguez',0,'activo',1,45.00,'12:00','13:00'),
('Natación Adultos',8,20,'2025-11-01','2025-12-31','Deporte','88888888H',60,'Miércoles','Miguel Sánchez',0,'activo',1,60.00,'17:00','18:00'),
('Baloncesto Nocturno',10,25,'2025-11-01','2025-12-31','Deporte','88888888H',120,'Viernes','Miguel Sánchez',0,'activo',1,70.00,'19:00','21:00'),
('Tenis Avanzado',6,12,'2025-11-01','2025-12-31','Deporte','88888888H',60,'Jueves','Miguel Sánchez',0,'activo',1,55.00,'10:00','11:00');

-- =============================
-- INSTALACIONES (coherentes)
-- =============================
INSERT INTO Instalaciones (idActividad, fechaIniReserva, fechaFinReserva, precio, horaIniReserva, horaFinReserva, estado) VALUES
(1,'2025-11-01','2025-12-31',40.00,'09:00','10:00','reservado'),
(2,'2025-11-01','2025-12-31',45.00,'12:00','13:00','reservado'),
(3,'2025-11-01','2025-12-31',60.00,'17:00','18:00','reservado'),
(4,'2025-11-01','2025-12-31',70.00,'19:00','21:00','reservado'),
(5,'2025-11-01','2025-12-31',55.00,'10:00','11:00','reservado'),
(NULL,NULL,NULL,25.00,NULL,NULL,'sin reservar'),
(NULL,NULL,NULL,30.00,NULL,NULL,'sin reservar'),
(NULL,NULL,NULL,40.00,NULL,NULL,'sin reservar'),
(NULL,NULL,NULL,50.00,NULL,NULL,'sin reservar'),
(NULL,NULL,NULL,60.00,NULL,NULL,'sin reservar');

-- =============================
-- SALAS
-- =============================
INSERT INTO Salas (nombre,idActividad,idInstalaciones,estado) VALUES
('Sala Yoga & Pilates',1,1,'reservado'),
('Sala Pilates Medio Día',2,2,'reservado'),
('Sala Natación Cubierta',3,3,'reservado'),
('Sala Baloncesto Principal',4,4,'reservado'),
('Sala Tenis Exterior',5,5,'reservado'),
('Sala Fitness',NULL,6,'sin reservar'),
('Sala Polideportiva',NULL,7,'sin reservar'),
('Sala de Reuniones',NULL,8,'sin reservar'),
('Sala Entrenamiento Personal',NULL,9,'sin reservar'),
('Sala Gimnasio',NULL,10,'sin reservar');

-- =============================
-- RESERVAS (rango ajustado)
-- =============================

-- 1️⃣ Yoga (mañana)
INSERT INTO ReservasSalas (idSala,idActividad,fechaIni,fechaFin,horaInicio,horaFin,estado)
VALUES (1,1,'2025-11-01','2025-12-31','09:00','10:00','reservado');

-- 2️⃣ Pilates (medio día)
INSERT INTO ReservasSalas (idSala,idActividad,fechaIni,fechaFin,horaInicio,horaFin,estado)
VALUES (2,2,'2025-11-01','2025-12-31','12:00','13:00','reservado');

-- 3️⃣ Natación (tarde)
INSERT INTO ReservasSalas (idSala,idActividad,fechaIni,fechaFin,horaInicio,horaFin,estado)
VALUES (3,3,'2025-11-01','2025-12-31','17:00','18:00','reservado');

-- 4️⃣ Baloncesto (noche)
INSERT INTO ReservasSalas (idSala,idActividad,fechaIni,fechaFin,horaInicio,horaFin,estado)
VALUES (4,4,'2025-11-01','2025-12-31','19:00','21:00','reservado');

-- 5️⃣ Tenis (mañana)
INSERT INTO ReservasSalas (idSala,idActividad,fechaIni,fechaFin,horaInicio,horaFin,estado)
VALUES (5,5,'2025-11-01','2025-12-31','10:00','11:00','reservado');
