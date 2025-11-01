
-- Datos para carga inicial de la base de datos

-- Para giis.demo.tkrun:
-- =============================
-- RESET Y DATOS DE PRUEBA
-- =============================

DELETE FROM Administradores;
INSERT INTO Administradores (dniAdministradores, estado) VALUES
('11111111A', 'activo'),
('22222222B', 'activo');

DELETE FROM Monitores;
INSERT INTO Monitores (dniMonitores, nombre, apellido, actividadesQueImparte, estado) VALUES
('77777777G', 'Ana', 'Rodríguez', 'Yoga, Pilates', 'activo'),
('88888888H', 'Miguel', 'Sánchez', 'Fútbol, Baloncesto', 'activo');

DELETE FROM Trimestre;
INSERT INTO Trimestre (nombre,fechaIni, fechaFin, numeroActividades, estado) VALUES
('Trimestre 1','2025-01-10', '2025-03-31', 3, 'activo'),
('Trimestre 2','2025-04-01', '2025-06-30', 2, 'activo'),
('Trimestre 3','2025-10-01', '2025-12-30', 3, 'activo');

DELETE FROM Actividades;
INSERT INTO Actividades (nombre, plazasMin, plazasMax, fechaIni, fechaFin, tipo, dniMonitores, duracion, dias, responsable, anulada, estado, idTrimestre, precio) VALUES
('Caminata por ciudad', 5, 20, '2025-01-15', '2025-03-15', 'Aire libre', '77777777G', '60', 'Lunes', 'Ana Rodríguez', 0, 'activo', 1, 50.00),
('Caminata por montaña', 5, 15, '2025-01-20', '2025-03-25', 'Aire libre', '77777777G', '60', 'Martes', 'Ana Rodríguez', 0, 'activo', 1, 60.00),
('Natacion', 10, 25, '2025-04-05', '2025-06-20', 'Deporte', '88888888H', '90', 'Sábados', 'Miguel Sánchez', 0, 'inactivo', 2, 70.00),
('Baloncesto', 8, 20, '2025-04-10', '2025-06-25', 'Deporte', '88888888H', '90', 'Viernes', 'Miguel Sánchez', 0, 'inactivo', 2, 65.00),
('Tenis', 1, 2, '2025-04-10', '2025-06-25', 'Deporte', '88888888H', '90', 'Viernes', 'Miguel Sánchez', 0, 'activo', 2, 55.00),
('Caminata por montaña p2', 1, 10, '2025-10-26', '2025-12-25', 'Aire libre', '88888888H', '90', 'Viernes', 'Miguel Sánchez', 0, 'inactivo', 3, 55.00),
('Caminata por montaña p3', 1, 10, '2025-10-27', '2025-12-25', 'Aire libre', '88888888H', '90', 'Viernes', 'Miguel Sánchez', 0, 'activo', 3, 55.00),
('Futbol', 1, 10, '2025-10-10', '2025-12-25', 'Deporte', '88888888H', '90', 'Martes, Jueves', 'Miguel Sánchez', 0, 'activo', 3, 75.00);

DELETE FROM ListaEspera;
INSERT INTO ListaEspera (dniSolicitante, idActividad, fechaInicioEspera, puesto, estado) VALUES
('55555555E', 1, '2025-01-10', 1, 'activo'),
('66666666F', 2, '2025-01-18', 2, 'activo'),
('66666466F', 4, '2025-01-18', 3, 'activo'),
('66663666F', 2, '2025-01-19', 4, 'activo'),
('66616666F', 2, '2025-01-20', 5, 'activo'),
('66669666F', 2, '2025-01-21', 6, 'activo');


-- =============================
-- SOLICITANTES
-- =============================
DELETE FROM Solicitantes;
INSERT INTO Solicitantes (dniSolicitantes, nombre, apellido, tieneTarjeta, estado) VALUES
('33333333C', 'Laura', 'Gómez', 1, 'activo'),
('44444444D', 'Carlos', 'Pérez', 0, 'activo'),
('55555555E', 'María', 'López', 1, 'activo'),
('66666666F', 'Javier', 'Martínez', 0, 'activo'),
('77777777I', 'Sofía', 'Hernández', 1, 'activo'),
('88888888J', 'Diego', 'Ruiz', 0, 'activo'),
('99999999K', 'Carmen', 'Torres', 1, 'activo'),
('10101010L', 'Pablo', 'Castro', 0, 'activo'),
('11111112M', 'Elena', 'Navarro', 1, 'activo'),
('12121212N', 'Andrés', 'Domínguez', 0, 'activo');

-- =============================
-- MATRICULAS
-- =============================
DELETE FROM Matriculas;
INSERT INTO Matriculas (dniSolicitante, idActividad, precio, fechaIni, fechaFin, estado) VALUES
-- Actividad 1: Yoga para principiantes
('33333333C', 1, 50.00, '2025-01-15', '2025-03-15', 'activo'),
('44444444D', 1, 50.00, '2025-01-15', '2025-03-15', 'activo'),
('77777777I', 1, 50.00, '2025-01-16', '2025-03-15', 'activo'),
('88888888J', 1, 50.00, '2025-01-17', '2025-03-15', 'activo'),
('99999999K', 1, 50.00, '2025-01-17', '2025-03-15', 'activo'),

-- Actividad 2: Pilates avanzado
('55555555E', 2, 60.00, '2025-01-20', '2025-03-25', 'activo'),
('11111112M', 2, 60.00, '2025-01-21', '2025-03-25', 'activo'),
('12121212N', 2, 60.00, '2025-01-22', '2025-03-25', 'activo'),

-- Actividad 3: Natación
('66666666F', 3, 70.00, '2025-04-05', '2025-06-20', 'activo'),
('77777777I', 3, 70.00, '2025-04-06', '2025-06-20', 'activo'),
('88888888J', 3, 70.00, '2025-04-07', '2025-06-20', 'activo'),
('10101010L', 3, 70.00, '2025-04-07', '2025-06-20', 'activo'),

-- Actividad 4: Baloncesto
('99999999K', 4, 65.00, '2025-04-10', '2025-06-25', 'activo'),
('11111112M', 4, 65.00, '2025-04-11', '2025-06-25', 'activo'),
('12121212N', 4, 65.00, '2025-04-12', '2025-06-25', 'activo'),
('33333333C', 4, 65.00, '2025-04-12', '2025-06-25', 'activo'),

-- Tenis
('12121212N', 5, 55.00, '2025-04-12', '2025-06-25', 'activo'),
('11111112M', 5, 55.00, '2025-04-12', '2025-06-25', 'activo'),

-- Futbol
('12121212N', 8, 75.00, '2025-11-12', '2025-12-25', 'activo'),
('99999999K', 8, 75.00, '2025-10-12', '2025-12-25', 'activo');



DELETE FROM Instalaciones;

INSERT INTO Instalaciones (idActividad, fechaIniReserva, fechaFinReserva, precio, horaIniReserva, horaFinReserva, estado) VALUES
-- Reservada (ya en uso)
(2, '2025-01-20', '2025-03-25', 60.00, '10:00', '11:00', 'reservado'),

-- Instalaciones sin reservar (disponibles)
(NULL, NULL, NULL, 25.00, NULL, NULL, 'sin reservar'),
(NULL, NULL, NULL, 30.00, NULL, NULL, 'sin reservar'),
(NULL, NULL, NULL, 40.00, NULL, NULL, 'sin reservar'),
(NULL, NULL, NULL, 50.00, NULL, NULL, 'sin reservar'),
(NULL, NULL, NULL, 35.00, NULL, NULL, 'sin reservar'),
(NULL, NULL, NULL, 45.00, NULL, NULL, 'sin reservar'),
(NULL, NULL, NULL, 55.00, NULL, NULL, 'sin reservar'),
(NULL, NULL, NULL, 60.00, NULL, NULL, 'sin reservar'),
(NULL, NULL, NULL, 70.00, NULL, NULL, 'sin reservar');