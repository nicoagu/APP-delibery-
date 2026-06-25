USE db_users;
INSERT INTO user_profiles (auth_user_id, nombres, apellidos, telefono, direccion, latitud, longitud, role, vehiculo, placa_vehiculo, disponible, calificacion_promedio) VALUES
(2, 'Juan', 'Pérez', '912345678', 'Av. Providencia 123', -33.4263, -70.6157, 'CLIENTE', NULL, NULL, NULL, 5.0),
(3, 'Carlos', 'Soto', '923456789', 'Calle Maipú 456', -33.4300, -70.6200, 'REPARTIDOR', 'moto', 'AB-1234', true, 4.8),
(4, 'Restaurante', 'Owner', '934567890', 'Av. Vitacura 789', -33.4000, -70.6000, 'RESTAURANTE', NULL, NULL, NULL, 5.0)
ON DUPLICATE KEY UPDATE auth_user_id = auth_user_id;
