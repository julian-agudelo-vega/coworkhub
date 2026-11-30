-- =====================================================================================
-- CoWorkHub · datos de prueba
-- Hibernate ejecuta este archivo al arrancar, justo después de crear las tablas
-- (spring.jpa.hibernate.ddl-auto=create). Cada sentencia va en una sola línea.
-- Las fechas se calculan desde hoy (CURDATE()) para que las reservas futuras sigan siendo futuras.
-- Con app.reloj.modo=demo la aplicación toma como "ahora" hoy a las 08:00.
-- =====================================================================================

-- ---------- Sedes ----------
INSERT INTO locations (id, name, city, address, opening_time, closing_time) VALUES (1, 'CoWorkHub Centro', 'Bucaramanga', 'Calle 35 # 19-41', '07:00:00', '21:00:00');
INSERT INTO locations (id, name, city, address, opening_time, closing_time) VALUES (2, 'CoWorkHub Cañaveral', 'Floridablanca', 'Carrera 25 # 30-12', '08:00:00', '20:00:00');

-- ---------- Equipamiento ----------
INSERT INTO equipment (id, name) VALUES (1, 'Proyector');
INSERT INTO equipment (id, name) VALUES (2, 'Pantalla TV 65 pulgadas');
INSERT INTO equipment (id, name) VALUES (3, 'Tablero acrílico');
INSERT INTO equipment (id, name) VALUES (4, 'Kit de videoconferencia');

-- ---------- Salas (la 6 está inactiva) ----------
INSERT INTO rooms (id, name, type, capacity, hourly_rate, active, location_id) VALUES (1, 'Sala Andes', 'MEETING_ROOM', 10, 50000.00, true, 1);
INSERT INTO rooms (id, name, type, capacity, hourly_rate, active, location_id) VALUES (2, 'Sala Chicamocha', 'MEETING_ROOM', 6, 40000.00, true, 1);
INSERT INTO rooms (id, name, type, capacity, hourly_rate, active, location_id) VALUES (3, 'Oficina Guane', 'PRIVATE_OFFICE', 4, 35000.00, true, 1);
INSERT INTO rooms (id, name, type, capacity, hourly_rate, active, location_id) VALUES (4, 'Escritorio Flex 1', 'DESK', 1, 12000.00, true, 1);
INSERT INTO rooms (id, name, type, capacity, hourly_rate, active, location_id) VALUES (5, 'Sala Panachi', 'MEETING_ROOM', 8, 45000.00, true, 2);
INSERT INTO rooms (id, name, type, capacity, hourly_rate, active, location_id) VALUES (6, 'Oficina Ruitoque', 'PRIVATE_OFFICE', 3, 30000.00, false, 2);
INSERT INTO rooms (id, name, type, capacity, hourly_rate, active, location_id) VALUES (7, 'Escritorio Flex 2', 'DESK', 1, 10000.00, true, 2);

-- ---------- Equipamiento de cada sala ----------
INSERT INTO room_equipment (room_id, equipment_id) VALUES (1, 1);
INSERT INTO room_equipment (room_id, equipment_id) VALUES (1, 3);
INSERT INTO room_equipment (room_id, equipment_id) VALUES (1, 4);
INSERT INTO room_equipment (room_id, equipment_id) VALUES (2, 2);
INSERT INTO room_equipment (room_id, equipment_id) VALUES (2, 3);
INSERT INTO room_equipment (room_id, equipment_id) VALUES (3, 2);
INSERT INTO room_equipment (room_id, equipment_id) VALUES (4, 3);
INSERT INTO room_equipment (room_id, equipment_id) VALUES (5, 1);
INSERT INTO room_equipment (room_id, equipment_id) VALUES (5, 4);
INSERT INTO room_equipment (room_id, equipment_id) VALUES (6, 2);
INSERT INTO room_equipment (room_id, equipment_id) VALUES (7, 3);

-- ---------- Servicios adicionales ----------
INSERT INTO additional_services (id, name, unit_price) VALUES (1, 'Café ilimitado', 8000.00);
INSERT INTO additional_services (id, name, unit_price) VALUES (2, 'Paquete de 20 impresiones', 5000.00);
INSERT INTO additional_services (id, name, unit_price) VALUES (3, 'Parqueadero', 12000.00);

-- ---------- Planes de membresía ----------
INSERT INTO membership_plans (id, name, included_hours_per_month, overage_discount, max_active_bookings) VALUES (1, 'Básico', 10, 10.00, 2);
INSERT INTO membership_plans (id, name, included_hours_per_month, overage_discount, max_active_bookings) VALUES (2, 'Profesional', 30, 20.00, 4);
INSERT INTO membership_plans (id, name, included_hours_per_month, overage_discount, max_active_bookings) VALUES (3, 'Empresarial', 80, 30.00, 8);

-- ---------- Cuentas (contraseñas BCrypt) ----------
-- admin / Admin123*   recepcion / Recepcion123*   ana / Ana123*   carlos / Carlos123*
INSERT INTO user_accounts (id, username, password, role) VALUES (1, 'admin', '$2a$10$Oe1.h.6Bm8McjWvLMfILO.5/ZRVA/Ifalk0W5IjNhyK2.Wpu1cVZS', 'ADMIN');
INSERT INTO user_accounts (id, username, password, role) VALUES (2, 'recepcion', '$2a$10$lJaftukOR4oe7ZvzNYglouP8sYf8zo2QsEdZeMXW.xonessG85bdW', 'RECEPTIONIST');
INSERT INTO user_accounts (id, username, password, role) VALUES (3, 'ana', '$2a$10$m4j0PowGQaokm8KgfGtAh.4jONVcsENWjIyOHZ5wiTaJX.JFGJgRu', 'MEMBER');
INSERT INTO user_accounts (id, username, password, role) VALUES (4, 'carlos', '$2a$10$EUpMXnsenW2pkVV5hYUCLOaX8UbL3rDiw/gV2Rj/AeCFO0kBgPKkK', 'MEMBER');

-- ---------- Miembros (Jorge está suspendido; Laura, Jorge y Sofía no tienen cuenta) ----------
INSERT INTO members (id, document_number, full_name, email, status, plan_id, user_account_id) VALUES (1, '1098765432', 'Ana Gómez', 'ana.gomez@correo.com', 'ACTIVE', 1, 3);
INSERT INTO members (id, document_number, full_name, email, status, plan_id, user_account_id) VALUES (2, '1095123456', 'Carlos Ruiz', 'carlos.ruiz@correo.com', 'ACTIVE', 2, 4);
INSERT INTO members (id, document_number, full_name, email, status, plan_id, user_account_id) VALUES (3, '63555111', 'Laura Méndez', 'laura.mendez@correo.com', 'ACTIVE', 3, NULL);
INSERT INTO members (id, document_number, full_name, email, status, plan_id, user_account_id) VALUES (4, '91222333', 'Jorge Pérez', 'jorge.perez@correo.com', 'SUSPENDED', 1, NULL);
INSERT INTO members (id, document_number, full_name, email, status, plan_id, user_account_id) VALUES (5, '1102444555', 'Sofía Rincón', 'sofia.rincon@correo.com', 'ACTIVE', 2, NULL);

-- ---------- Reservas pasadas ----------
INSERT INTO bookings (id, room_id, member_id, start_time, end_time, attendees, status, room_cost, services_cost, total_cost, cancellation_fee) VALUES (1, 4, 1, TIMESTAMP(CURDATE() - INTERVAL 10 DAY, '09:00:00'), TIMESTAMP(CURDATE() - INTERVAL 10 DAY, '13:00:00'), 1, 'COMPLETED', 0.00, 0.00, 0.00, 0.00);
INSERT INTO bookings (id, room_id, member_id, start_time, end_time, attendees, status, room_cost, services_cost, total_cost, cancellation_fee) VALUES (2, 2, 1, TIMESTAMP(CURDATE() - INTERVAL 5 DAY, '14:00:00'), TIMESTAMP(CURDATE() - INTERVAL 5 DAY, '16:00:00'), 4, 'COMPLETED', 0.00, 32000.00, 32000.00, 0.00);
INSERT INTO bookings (id, room_id, member_id, start_time, end_time, attendees, status, room_cost, services_cost, total_cost, cancellation_fee) VALUES (3, 1, 2, TIMESTAMP(CURDATE() - INTERVAL 7 DAY, '08:00:00'), TIMESTAMP(CURDATE() - INTERVAL 7 DAY, '10:00:00'), 6, 'COMPLETED', 0.00, 53000.00, 53000.00, 0.00);
INSERT INTO bookings (id, room_id, member_id, start_time, end_time, attendees, status, room_cost, services_cost, total_cost, cancellation_fee) VALUES (4, 5, 3, TIMESTAMP(CURDATE() - INTERVAL 3 DAY, '09:00:00'), TIMESTAMP(CURDATE() - INTERVAL 3 DAY, '12:00:00'), 7, 'COMPLETED', 0.00, 0.00, 0.00, 0.00);
INSERT INTO bookings (id, room_id, member_id, start_time, end_time, attendees, status, room_cost, services_cost, total_cost, cancellation_fee) VALUES (5, 3, 5, TIMESTAMP(CURDATE() - INTERVAL 2 DAY, '10:00:00'), TIMESTAMP(CURDATE() - INTERVAL 2 DAY, '11:00:00'), 2, 'CANCELLED', 0.00, 0.00, 0.00, 0.00);
INSERT INTO bookings (id, room_id, member_id, start_time, end_time, attendees, status, room_cost, services_cost, total_cost, cancellation_fee) VALUES (6, 7, 4, TIMESTAMP(CURDATE() - INTERVAL 20 DAY, '08:00:00'), TIMESTAMP(CURDATE() - INTERVAL 20 DAY, '12:00:00'), 1, 'COMPLETED', 0.00, 0.00, 0.00, 0.00);
INSERT INTO bookings (id, room_id, member_id, start_time, end_time, attendees, status, room_cost, services_cost, total_cost, cancellation_fee) VALUES (7, 1, 3, TIMESTAMP(CURDATE() - INTERVAL 1 DAY, '15:00:00'), TIMESTAMP(CURDATE() - INTERVAL 1 DAY, '17:00:00'), 8, 'CANCELLED', 0.00, 0.00, 0.00, 0.00);

-- ---------- Reservas de hoy y futuras ----------
-- 8: hoy 09:00, a 1 h de las 08:00 → escenario 7 (no se puede cancelar)
INSERT INTO bookings (id, room_id, member_id, start_time, end_time, attendees, status, room_cost, services_cost, total_cost, cancellation_fee) VALUES (8, 1, 2, TIMESTAMP(CURDATE(), '09:00:00'), TIMESTAMP(CURDATE(), '10:00:00'), 4, 'CONFIRMED', 0.00, 0.00, 0.00, 0.00);
-- 9: hoy 13:00, a 5 h → escenario 6 (cargo del 50 % de la sala)
INSERT INTO bookings (id, room_id, member_id, start_time, end_time, attendees, status, room_cost, services_cost, total_cost, cancellation_fee) VALUES (9, 5, 5, TIMESTAMP(CURDATE(), '13:00:00'), TIMESTAMP(CURDATE(), '15:00:00'), 6, 'CONFIRMED', 72000.00, 48000.00, 120000.00, 0.00);
-- 10: mañana 14:00, a 30 h → escenario 5 (sin cargo)
INSERT INTO bookings (id, room_id, member_id, start_time, end_time, attendees, status, room_cost, services_cost, total_cost, cancellation_fee) VALUES (10, 3, 2, TIMESTAMP(CURDATE() + INTERVAL 1 DAY, '14:00:00'), TIMESTAMP(CURDATE() + INTERVAL 1 DAY, '16:00:00'), 3, 'PENDING', 0.00, 0.00, 0.00, 0.00);
-- 11: mañana 09:00-10:00 en la Sala Chicamocha → escenarios 2 y 3
INSERT INTO bookings (id, room_id, member_id, start_time, end_time, attendees, status, room_cost, services_cost, total_cost, cancellation_fee) VALUES (11, 2, 3, TIMESTAMP(CURDATE() + INTERVAL 1 DAY, '09:00:00'), TIMESTAMP(CURDATE() + INTERVAL 1 DAY, '10:00:00'), 5, 'CONFIRMED', 0.00, 0.00, 0.00, 0.00);
INSERT INTO bookings (id, room_id, member_id, start_time, end_time, attendees, status, room_cost, services_cost, total_cost, cancellation_fee) VALUES (12, 4, 1, TIMESTAMP(CURDATE() + INTERVAL 3 DAY, '10:00:00'), TIMESTAMP(CURDATE() + INTERVAL 3 DAY, '12:00:00'), 1, 'PENDING', 0.00, 12000.00, 12000.00, 0.00);
INSERT INTO bookings (id, room_id, member_id, start_time, end_time, attendees, status, room_cost, services_cost, total_cost, cancellation_fee) VALUES (13, 1, 3, TIMESTAMP(CURDATE() + INTERVAL 2 DAY, '14:00:00'), TIMESTAMP(CURDATE() + INTERVAL 2 DAY, '16:00:00'), 9, 'PENDING', 0.00, 72000.00, 72000.00, 0.00);
INSERT INTO bookings (id, room_id, member_id, start_time, end_time, attendees, status, room_cost, services_cost, total_cost, cancellation_fee) VALUES (14, 7, 5, TIMESTAMP(CURDATE() + INTERVAL 4 DAY, '09:00:00'), TIMESTAMP(CURDATE() + INTERVAL 4 DAY, '13:00:00'), 1, 'PENDING', 0.00, 0.00, 0.00, 0.00);
INSERT INTO bookings (id, room_id, member_id, start_time, end_time, attendees, status, room_cost, services_cost, total_cost, cancellation_fee) VALUES (15, 5, 2, TIMESTAMP(CURDATE() + INTERVAL 5 DAY, '10:00:00'), TIMESTAMP(CURDATE() + INTERVAL 5 DAY, '12:00:00'), 5, 'CONFIRMED', 0.00, 10000.00, 10000.00, 0.00);
-- 16: reserva CANCELLED de Ana → escenario 3 del examen (EX-01)
INSERT INTO bookings (id, room_id, member_id, start_time, end_time, attendees, status, room_cost, services_cost, total_cost, cancellation_fee) VALUES (16, 2, 1, TIMESTAMP(CURDATE() - INTERVAL 4 DAY, '10:00:00'), TIMESTAMP(CURDATE() - INTERVAL 4 DAY, '11:00:00'), 2, 'CANCELLED', 0.00, 0.00, 0.00, 0.00);

-- ---------- Servicios de las reservas ----------
INSERT INTO booking_items (id, booking_id, additional_service_id, quantity, applied_unit_price) VALUES (1, 2, 1, 4, 8000.00);
INSERT INTO booking_items (id, booking_id, additional_service_id, quantity, applied_unit_price) VALUES (2, 3, 1, 6, 8000.00);
INSERT INTO booking_items (id, booking_id, additional_service_id, quantity, applied_unit_price) VALUES (3, 3, 2, 1, 5000.00);
INSERT INTO booking_items (id, booking_id, additional_service_id, quantity, applied_unit_price) VALUES (4, 9, 1, 6, 8000.00);
INSERT INTO booking_items (id, booking_id, additional_service_id, quantity, applied_unit_price) VALUES (5, 12, 3, 1, 12000.00);
INSERT INTO booking_items (id, booking_id, additional_service_id, quantity, applied_unit_price) VALUES (6, 13, 1, 9, 8000.00);
INSERT INTO booking_items (id, booking_id, additional_service_id, quantity, applied_unit_price) VALUES (7, 15, 2, 2, 5000.00);

-- ---------- Incidencias (examen) ----------
-- Sala Panachi (5): 1 EQUIPMENT + 1 NOISE · Escritorio Flex 2 (7): 1 CLEANING
INSERT INTO incidents (id, booking_id, type, description, created_at) VALUES (1, 4, 'EQUIPMENT', 'El kit de videoconferencia no tenía audio', TIMESTAMP(CURDATE() - INTERVAL 3 DAY, '12:30:00'));
INSERT INTO incidents (id, booking_id, type, description, created_at) VALUES (2, 9, 'NOISE', 'Ruido de obra en la sala contigua', TIMESTAMP(CURDATE() - INTERVAL 1 DAY, '18:00:00'));
INSERT INTO incidents (id, booking_id, type, description, created_at) VALUES (3, 6, 'CLEANING', 'El escritorio estaba sucio al llegar', TIMESTAMP(CURDATE() - INTERVAL 20 DAY, '08:15:00'));
