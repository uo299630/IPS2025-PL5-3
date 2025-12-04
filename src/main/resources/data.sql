
DELETE FROM Administradores;
INSERT INTO Administradores (dniAdministradores, estado) VALUES
('11111111A', 'activo'),
('22222222B', 'activo');

DELETE FROM Monitores;
INSERT INTO Monitores (dniMonitores, nombre, apellido, actividadesQueImparte, estado) VALUES
('77777777G', 'Ana', 'Rodríguez', 'Yoga, Pilates', 'activo'),
('88888888H', 'Miguel', 'Sánchez', 'Fútbol, Baloncesto', 'activo');

DELETE FROM Trimestre;
INSERT INTO Trimestre (
    nombre, fechaIni, fechaFin, numeroActividades, estado,
    fechaIniMatUni, fechaFinMatUni,
    fechaIniMatFam, fechaFinMatFam,
    fechaIniMatPub, fechaFinMatPub
) VALUES
('Trimestre 1', '2025-01-10', '2025-03-31', 3, 'activo',
 '2024-12-01', '2024-12-10',   
 '2024-12-11', '2024-12-18',   
 '2024-12-19', '2025-01-05'
),

('Trimestre 2', '2025-04-01', '2025-06-30', 2, 'activo',
 '2025-02-15', '2025-02-25',
 '2025-02-26', '2025-03-05',
 '2025-03-06', '2025-03-25'
),

('Trimestre 3', '2025-10-01', '2025-12-30', 3, 'activo',
 '2025-08-20', '2025-08-30',
 '2025-08-31', '2025-09-10',
 '2025-11-11', '2025-11-25'
);

DELETE FROM Actividades;
INSERT INTO Actividades (nombre, plazasMin, plazasMax, fechaIni, fechaFin, tipo, dniMonitores, duracion, dias, responsable, anulada, estado, idTrimestre, precio, horaIni,horaFin) VALUES
('Caminata por ciudad', 5, 20, '2025-01-15', '2025-03-15', 'Aire libre', '77777777G', 60,
 'Lunes', 'Ana Rodríguez', 0, 'inactivo', 1, 50.00, '09:00', '10:00'),

('Caminata por montaña', 5, 15, '2025-01-20', '2025-03-25', 'Aire libre', '77777777G', 60,
 'Martes', 'Ana Rodríguez', 0, 'activo', 1, 60.00, '10:00', '11:00'),

('Natación', 10, 25, '2025-04-05', '2025-06-20', 'Deporte', '88888888H', 120,
 'Sábados', 'Miguel Sánchez', 0, 'inactivo', 2, 70.00, '11:00', '13:00'),

('Padel', 10, 25, '2025-04-05', '2025-06-20', 'Deporte', '88888888H', 120,
 'Miercoles', 'Miguel Sánchez', 0, 'activo', 2, 70.00, '11:00', '13:00'),

('Baloncesto', 8, 20, '2025-04-10', '2025-06-25', 'Deporte', '88888888H', 120,
 'Viernes', 'Miguel Sánchez', 0, 'activo', 2, 65.00, '17:00', '19:00'),

('Tenis', 1, 2, '2025-11-10', '2025-12-25', 'Deporte', '88888888H', 60,
 'Viernes', 'Miguel Sánchez', 0, 'activo', 3, 55.00, '19:00', '20:00'),

('Caminata por montaña p2', 1, 10, '2025-10-26', '2025-12-25', 'Aire libre', '88888888H', 60,
 'Viernes', 'Miguel Sánchez', 0, 'activo', 3, 55.00, '09:00', '10:00'),

('Caminata por montaña p3', 1, 10, '2025-11-27', '2025-12-25', 'Aire libre', '88888888H', 120,
 'Viernes', 'Miguel Sánchez', 0, 'activo', 3, 55.00, '10:00', '12:00'),

('Fútbol', 1, 10, '2025-10-10', '2025-12-25', 'Deporte', '88888888H', 120,
 'Martes', 'Miguel Sánchez', 0, 'activo', 3, 75.00, '18:00', '20:00'),
 -- Caso 1: MISMA SALA, MISMO HORARIO → DEBE DETECTAR COLISIÓN
('Yoga conflicto horario', 5, 10, '2025-01-20', '2025-03-25', 'Interior', '77777777G', 60,
 'Martes', 'Ana Rodríguez', 0, 'activo', 1, 40.00, '10:00', '11:00'),

-- Caso 2: MISMA SALA, HORARIO DIFERENTE → NO DEBE HABER COLISIÓN
('Yoga sin conflicto', 5, 10, '2025-01-20', '2025-03-25', 'Interior', '77777777G', 60,
 'Martes', 'Ana Rodríguez', 0, 'activo', 1, 40.00, '11:30', '12:30'),

-- Caso 3: DIFERENTE FECHA, MISMO HORARIO → NO DEBE HABER COLISIÓN
('Pilates otro trimestre', 5, 10, '2025-07-01', '2025-09-30', 'Interior', '77777777G', 60,
 'Martes', 'Ana Rodríguez', 0, 'activo', 2, 45.00, '10:00', '11:00'),

-- Caso 4: MISMA SALA, PARCIALMENTE SOLAPADO → DEBE DETECTAR COLISIÓN
('Pilates parcial conflicto', 5, 10, '2025-01-20', '2025-03-25', 'Interior', '77777777G', 60,
 'Martes', 'Ana Rodríguez', 0, 'activo', 1, 45.00, '10:30', '11:30');
 
INSERT INTO Actividades (nombre, plazasMin, plazasMax, fechaIni, fechaFin, tipo, dniMonitores, duracion, dias, responsable, anulada, estado, idTrimestre, precio, horaIni, horaFin) VALUES
('Caminata matinal', 5, 20, '2025-11-22', '2025-11-22', 'Aire libre', NULL, 120, 'Sábado', 'N/A', 0, 'activo', 3, 50.00, '10:00', '12:00'),
('Senderismo libre', 5, 15, '2025-11-22', '2025-11-22', 'Aire libre', NULL, 120, 'Sábado', 'N/A', 0, 'activo', 3, 60.00, '11:00', '13:00'),
('Yoga sin monitor', 10, 10, '2025-11-22', '2025-11-22', 'Interior', NULL, 60, 'Sábado', 'N/A', 0, 'activo', 3, 40.00, '11:30', '12:30'),
('Pilates parcial libre', 12, 12, '2025-11-22', '2025-11-22', 'Interior', NULL, 60, 'Sábado', 'N/A', 0, 'activo', 3, 45.00, '11:00', '12:00'),
('Baloncesto abierto', 20, 20, '2025-11-22', '2025-11-22', 'Deporte', NULL, 120, 'Sábado', 'N/A', 0, 'activo', 3, 65.00, '16:00', '18:00'); 

DELETE FROM ListaEspera;
INSERT INTO ListaEspera (dniSolicitante, idActividad, fechaInicioEspera, puesto, estado) VALUES
('55555555E', 1, '2025-01-10', 1, 'activo'),
('66666666F', 2, '2025-01-18', 2, 'activo'),
('66666466F', 4, '2025-01-18', 3, 'activo'),
('66663666F', 2, '2025-01-19', 4, 'activo'),
('66616666F', 2, '2025-01-20', 5, 'activo'),
('66669666F', 2, '2025-01-21', 6, 'activo'),
('66669666F', 5, '2025-01-21', 1, 'activo'),
('44444444D', 5, '2025-01-21', 2, 'activo'),
('55555555E', 5, '2025-01-21', 3, 'activo'),

--Aunque haya plazas si hay alguien en lista de espera de dicha actividad lo metera a la lista
('55555555E', 7, '2025-01-21', 3, 'activo');



-- =============================
-- SOLICITANTES
-- =============================
DELETE FROM Solicitantes;
INSERT INTO Solicitantes (dniSolicitantes, nombre, apellido, esUniversitario, tieneTarjeta, estado, telefono, correo, contraseña, esEntidad) VALUES
('33333333C', 'Laura', 'Gómez', 1, 1, 'activo', '600123456', '33333333C@gmail.com', '1234', 0),
('44444444D', 'Carlos', 'Pérez', 1, 0, 'activo', '600234567', '44444444D@gmail.com', '1234', 0),
('55555555E', 'María', 'López', 1, 1, 'activo', '600345678', '55555555E@gmail.com', '1234', 0),
('66666666F', 'Javier', 'Martínez', 1, 0, 'activo', '600456789', '66666666F@gmail.com', '1234', 0),
('77777777I', 'Sofía', 'Hernández', 1, 1, 'activo', '600567890', '77777777I@gmail.com', '1234', 0),
('88888888J', 'Diego', 'Ruiz', 1, 0, 'activo', '(sin teléfono)', '88888888J@gmail.com', '1234', 0),
('99999999K', 'Carmen', 'Torres', 1, 1, 'activo', '600678901', '99999999K@gmail.com', '1234', 0),
('10101010L', 'Pablo', 'Castro', 1, 0, 'activo', '(sin teléfono)', '10101010L@gmail.com', '1234', 0),
('11111112M', 'Elena', 'Navarro', 1, 1, 'activo', '600789012', '11111112M@gmail.com', '1234', 0),
('12121212N', 'Andrés', 'Domínguez', 1, 0, 'activo', '(sin teléfono)', '12121212N@gmail.com', '1234', 0),
('22222222F', 'Cumpleaños Ramon', 'S.L', 0, 0, 'activo', '641234123', 'cRamon@gmail.com', '1234', 1);

-- Insertamos los casos especiales (No universitarios)
-- Añadimos correo y contrasena al final. El teléfono se quedará NULL al no especificarlo.
INSERT INTO Solicitantes (dniSolicitantes, nombre, apellido, tieneTarjeta, estado, esUniversitario, correo, contraseña) VALUES
-- Caso no uni si tarjeta:
('14141414A', 'Pedro', 'Domínguez', 1, 'activo', 0, '14141414A@gmail.com', '1234'),
-- Caso no uni no tarjeta
('13131313A', 'Pablo', 'Domínguez', 0, 'activo', 0, '13131313A@gmail.com', '1234');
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
('12121212N', 3, 70.00, '2025-04-07', '2025-06-20', 'activo'),

-- Actividad 4: Padel
('99999999K', 4, 65.00, '2025-04-10', '2025-06-20', 'activo'),
('11111112M', 4, 65.00, '2025-04-11', '2025-06-20', 'activo'),
('12121212N', 4, 65.00, '2025-04-12', '2025-06-20', 'activo'),
('33333333C', 4, 65.00, '2025-04-12', '2025-06-20', 'activo'),

-- Baloncesto
('12121212N', 5, 55.00, '2025-04-12', '2025-06-25', 'activo'),
('11111112M', 5, 55.00, '2025-04-12', '2025-06-25', 'activo'),

--PRueba
('11111112M', 7, 55.00, '2025-04-12', '2025-06-25', 'activo'),

-- Futbol
('12121212N', 9, 75.00, '2025-11-12', '2025-12-25', 'activo'),
('99999999K', 9, 75.00, '2025-10-12', '2025-12-25', 'activo');

INSERT INTO Matriculas (dniSolicitante, idActividad, precio, fechaIni, fechaFin, estado, estadoActSolicitante) VALUES

('33333333C', 5, 50.00, '2025-11-16', '2025-11-20', 'activo', 'matriculada');

DELETE FROM Salas;

INSERT INTO Salas (nombre, idActividad, idInstalaciones, estado) VALUES
-- Sala asociada a instalación reservada (Actividad 2 - Caminata por montaña)
('Sala Multiusos 1', 2, 1, 'reservado'),

-- Salas asociadas a instalaciones libres
('Sala Yoga & Pilates', NULL, 2, 'sin reservar'),
('Sala Fitness', NULL, 3, 'sin reservar'),
('Sala Polideportiva', NULL, 4, 'sin reservar'),
('Sala Natación Cubierta', NULL, 5, 'sin reservar'),
('Sala Tenis Exterior', NULL, 6, 'sin reservar'),
('Sala Baloncesto Principal', NULL, 7, 'sin reservar'),
('Sala de Reuniones', NULL, 8, 'sin reservar'),
('Sala Entrenamiento Personal', NULL, 9, 'sin reservar'),
('Sala Gimnasio', NULL, 10, 'sin reservar');

DELETE FROM ReservasSalas;


-- Caso 1: Reservas vinculadas a actividad 7 (MARTES)
INSERT INTO ReservasSalas (idSala, idActividad, fechaIni, fechaFin, horaInicio, horaFin, estado, idSolicitante)
VALUES (2, 7, '2025-11-18', '2025-11-25', '10:00', '12:00', 'reservado', NULL);

INSERT INTO ReservasSalas (idSala, idActividad, fechaIni, fechaFin, horaInicio, horaFin, estado, idSolicitante)
VALUES (2, 4, '2025-12-03', '2025-12-09', '09:00', '10:30', 'reservado', NULL);

-- Caso 2: Reserva de actividad 7 pero OTRO martes
INSERT INTO ReservasSalas (idSala, idActividad, fechaIni, fechaFin, horaInicio, horaFin, estado, idSolicitante)
VALUES (3, 5, '2025-12-02', '2025-12-12', '11:00', '12:00', 'reservado', NULL);

-- Caso 3: Reserva personal (sin actividad)
INSERT INTO ReservasSalas (idSala, idActividad, fechaIni, fechaFin, horaInicio, horaFin, estado, idSolicitante)
VALUES (4, NULL, '2025-12-01', '2025-12-02', '17:00', '18:00', 'reservado', '55555555E');

-- Caso 4: Reserva de rango vinculada a actividad 7
INSERT INTO ReservasSalas (idSala, idActividad, fechaIni, fechaFin, horaInicio, horaFin, estado, idSolicitante)
VALUES (5, 7, '2025-12-04', '2025-12-06', '10:00', '11:00', 'reservado', NULL);

-- Caso 5: Reserva ya cancelada
INSERT INTO ReservasSalas (idSala, idActividad, fechaIni, fechaFin, horaInicio, horaFin, estado, idSolicitante)
VALUES (6, 1, '2025-11-25', '2025-11-25', '15:00', '16:00', 'cancelado', NULL);

INSERT INTO ReservasSalas (idSala, idActividad, fechaIni, fechaFin, horaInicio, horaFin, estado, idSolicitante)
VALUES 
--Caso prueba una sala reservada en una hora no se podra reservar
(1, 4, '2025-11-12', '2025-11-12','16:00', '18:00', 'reservado', '33333333C'),
(1, 4, '2025-11-12', '2025-11-12','12:00', '13:00', 'reservado', null),
(1, 4, '2025-11-12', '2025-11-12','11:00', '12:00', 'reservado', '11111112M'),

(1, 4, '2025-03-10', '2025-06-10','16:00', '18:00', 'reservado', null);

DELETE FROM Instalaciones;

INSERT INTO Instalaciones (idActividad, fechaIniReserva, fechaFinReserva, precio, horaIniReserva, horaFinReserva, estado) VALUES
-- Reservada (ya en uso)
(2, '2025-01-20', '2025-03-25', 60.00, '10:00', '11:00', 'sin reservar'),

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



DELETE FROM Avisos;
DELETE FROM Correos;

-- Actividad 2: Caminata por montaña (ACTIVA)
-- Varios avisos, para varios solicitantes
INSERT INTO Avisos 
(dniSolicitante, telefono, idActividad, tipoAviso, fechaAfectada, mensaje, notificado)
VALUES
('55555555E', '600111000', 2, 'CAMBIO_GLOBAL', NULL,
 'Se ha actualizado el horario de la actividad.', 0),

('11111112M', '600222000', 2, 'CANCELACION_DIA', '2025-02-10',
 'La sesión del día 10/02 ha sido cancelada.', 0),

('12121212N', '600333000', 2, 'CANCELACION_DIA', '2025-02-17',
 'La clase del día 17/02 ha sido cancelada por mantenimiento.', 0);

-- Actividad 8: Fútbol (ACTIVA)
-- Un único aviso
INSERT INTO Avisos 
(dniSolicitante, telefono, idActividad, tipoAviso, fechaAfectada, mensaje, notificado)
VALUES
('12121212N', '600777000', 8, 'CAMBIO_GLOBAL', NULL,
 'Se ha cambiado el lugar de entrenamiento.', 0);



-- Actividad 1: "Caminata por ciudad" (INACTIVA → NO DEBERÍA APARECER)
-- Aunque tenga avisos, no deben mostrarse porque actividad no está activa
INSERT INTO Avisos 
(dniSolicitante, telefono, idActividad, tipoAviso, fechaAfectada, mensaje, notificado)
VALUES
('33333333C', '600888000', 1, 'CAMBIO_GLOBAL', NULL,
 'Mensaje de prueba para actividad inactiva.', 0);



-- Actividad 7: Para probar solicitantes con datos raros
INSERT INTO Avisos
(dniSolicitante, telefono, idActividad, tipoAviso, fechaAfectada, mensaje, notificado)
VALUES
('11111112M', 'SIN_TELEFONO', 7, 'CAMBIO_GLOBAL', NULL,
 'Aviso sin teléfono (placeholder).', 0),

('55555555E', '000000000', 7, 'CANCELACION_DIA', '2025-11-15',
 'Cancelación del día 15/11.', 0),

('77777777I', ' ', 7, 'CAMBIO_GLOBAL', NULL,
 'Horario ajustado para noviembre.', 0);
 

INSERT INTO Correos (dniSolicitante, asunto, mensaje, fechaEnvio, leido, estado) VALUES
-- 1. Correo antiguo, ya leído (Bienvenida)
('33333333C', 'Bienvenida al Centro Deportivo', 
 'Hola Laura,\nGracias por registrarte en nuestra aplicación. Ya puedes acceder a todas las funcionalidades, reservar pistas y matricularte en actividades.\nAtentamente,\nAdministración.', 
 '2025-01-10 09:00:00', 1, 'enviado'),

-- 2. Confirmación de matrícula (Leído)
('33333333C', 'Confirmación Matrícula: Padel', 
 'Estimado/a usuario/a,\nSu matrícula en la actividad "Padel" ha sido procesada correctamente.\nEl curso comienza el 05/04/2025.\nUn saludo.', 
 '2025-04-12 10:30:00', 1, 'enviado'),

-- 3. Aviso reciente (Sin leer)
('33333333C', 'Cambio de normativa en reservas', 
 'Informamos a todos los usuarios que a partir del próximo mes, las reservas de instalaciones deberán abonarse con 24h de antelación.\nDisculpe las molestias.', 
 '2025-10-01 08:15:00', 0, 'enviado'),

-- 4. Aviso muy reciente (Sin leer) - Aviso de una reserva que hizo
('33333333C', 'Confirmación de Reserva de Sala', 
 'Su reserva para la "Sala Multiusos 1" el día 12/11/2025 ha sido confirmada.\nRecuerde traer su tarjeta de acceso.', 
 datetime('now', '-2 hours'), 0, 'enviado');
 
 INSERT INTO Asistencias (idActividad, dniSolicitante, fecha, presente) VALUES
 (2, '55555555E', '2025-01-21', 1),
 (2, '55555555E', '2025-01-28', 1),
 (4, '12121212N', '2025-04-09', 1),
 (5, '12121212N', '2025-04-11', 1);
 
 -- =============================
-- ASISTENCIAS AÑADIDAS PARA 12121212N
-- =============================

-- ===== TRIMESTRE 1 =====
-- Actividad 2: Caminata por montaña (20/01/2025 – 25/03/2025)
INSERT INTO Asistencias (idActividad, dniSolicitante, fecha, presente) VALUES
(2, '12121212N', '2025-01-22', 1),
(2, '12121212N', '2025-02-05', 1),
(2, '12121212N', '2025-03-10', 1);

-- ===== TRIMESTRE 2 =====
-- Actividad 3: Natación (05/04/2025 – 20/06/2025)
INSERT INTO Asistencias (idActividad, dniSolicitante, fecha, presente) VALUES
(3, '12121212N', '2025-04-10', 1),
(3, '12121212N', '2025-05-15', 1),
(3, '12121212N', '2025-06-12', 1);

-- Actividad 4: Padel (10/04/2025 – 25/06/2025)
INSERT INTO Asistencias (idActividad, dniSolicitante, fecha, presente) VALUES
(4, '12121212N', '2025-04-18', 1),
(4, '12121212N', '2025-05-09', 1),
(4, '12121212N', '2025-06-20', 1);

-- Actividad 5: Baloncesto (10/04/2025 – 25/06/2025)
INSERT INTO Asistencias (idActividad, dniSolicitante, fecha, presente) VALUES
(5, '12121212N', '2025-04-19', 1),
(5, '12121212N', '2025-05-17', 1),
(5, '12121212N', '2025-06-21', 1);

-- ===== TRIMESTRE 3 =====
-- Actividad 9: Fútbol (10/10/2025 – 25/12/2025)
INSERT INTO Asistencias (idActividad, dniSolicitante, fecha, presente) VALUES
(9, '12121212N', '2025-10-15', 1),
(9, '12121212N', '2025-11-12', 1),
(9, '12121212N', '2025-12-19', 1);

INSERT INTO SolicitudesReserva (dniSolicitante, idSala, fechaIni, fechaFin, horaInicio, horaFin, estado) VALUES
('22222222F', 2, '2025-12-03', '2025-12-05', '11:00', '13:00', 'pendiente');