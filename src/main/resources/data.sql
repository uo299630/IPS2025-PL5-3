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
('88888888H', 'Miguel', 'Sánchez', 'Natación, Baloncesto, Tenis', 'activo');

DELETE FROM Trimestre;
INSERT INTO Trimestre (fechaIni, fechaFin, numeroActividades, estado) VALUES
('2025-01-10', '2025-03-31', 3, 'activo'),
('2025-04-01', '2025-06-30', 2, 'activo');

DELETE FROM Actividades;
INSERT INTO Actividades (nombre, plazasMin, plazasMax, fechaIni, fechaFin, tipo, dniMonitores, duracion, dias, responsable, anulada, estado, idTrimestre) VALUES
('Caminata por ciudad', 5, 20, '2025-01-15', '2025-03-15', 'Aire libre', '77777777G', 60, 'Lunes', 'Ana Rodríguez', 0, 'activo', 1),
('Caminata por montaña', 5, 15, '2025-01-20', '2025-03-25', 'Aire libre', '77777777G', 60, 'Martes', 'Ana Rodríguez', 0, 'activo', 1),
('Natacion', 10, 25, '2025-04-05', '2025-06-20', 'Deporte', '88888888H', 90, 'Sábados', 'Miguel Sánchez', 0, 'activo', 2),
('Baloncesto', 8, 20, '2025-04-10', '2025-06-25', 'Deporte', '88888888H', 90, 'Viernes', 'Miguel Sánchez', 0, 'activo', 2),
('Tenis', 1, 2, '2025-04-10', '2025-06-25', 'Deporte', '88888888H', 90, 'Viernes', 'Miguel Sánchez', 0, 'activo', 2);

DELETE FROM ListaEspera;
INSERT INTO ListaEspera (dniSolicitante, idActividad, fechaInicioEspera, puesto, estado) VALUES
('55555555E', 1, '2025-01-10', 1, 'activo'),
('66666666F', 2, '2025-01-18', 2, 'activo');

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
INSERT INTO Matriculas (dniSolicitante, idActividad, precio, fechaIni, fechaFin, estado, estadoActSolicitante) VALUES
-- Actividad 1: Yoga para principiantes
('33333333C', 1, 50.00, '2025-01-15', '2025-03-15', 'activo', 'matriculada'),
('44444444D', 1, 50.00, '2025-01-15', '2025-03-15', 'activo', 'matriculada'),
('77777777I', 1, 50.00, '2025-01-16', '2025-03-15', 'activo', 'matriculada'),
('88888888J', 1, 50.00, '2025-01-17', '2025-03-15', 'activo', 'matriculada'),
('99999999K', 1, 50.00, '2025-01-17', '2025-03-15', 'activo', 'matriculada'),

-- Actividad 2: Pilates avanzado
('55555555E', 2, 60.00, '2025-01-20', '2025-03-25', 'activo', 'matriculada'),
('11111112M', 2, 60.00, '2025-01-21', '2025-03-25', 'activo', 'matriculada'),
('12121212N', 2, 60.00, '2025-01-22', '2025-03-25', 'activo', 'matriculada'),

-- Actividad 3: Natación infantil
('66666666F', 3, 45.00, '2025-04-05', '2025-06-20', 'activo', 'matriculada'),
('77777777I', 3, 45.00, '2025-04-06', '2025-06-20', 'activo', 'matriculada'),
('88888888J', 3, 45.00, '2025-04-07', '2025-06-20', 'activo', 'matriculada'),
('10101010L', 3, 45.00, '2025-04-07', '2025-06-20', 'activo', 'matriculada'),

-- Actividad 4: Baloncesto juvenil
('99999999K', 4, 55.00, '2025-04-10', '2025-06-25', 'activo', 'matriculada'),
('11111112M', 4, 55.00, '2025-04-11', '2025-06-25', 'activo', 'matriculada'),
('12121212N', 4, 55.00, '2025-04-12', '2025-06-25', 'activo', 'matriculada'),
('33333333C', 4, 55.00, '2025-04-12', '2025-06-25', 'activo', 'matriculada'),

-- Tenis
('12121212N', 5, 55.00, '2025-04-12', '2025-06-25', 'activo', 'matriculada'),
('33333333C', 5, 55.00, '2025-04-12', '2025-06-25', 'activo', 'matriculada');

