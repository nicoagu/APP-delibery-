USE db_restaurants;
INSERT INTO restaurants (owner_auth_user_id, nombre, categoria, descripcion, direccion, latitud, longitud, radio_cobertura_km, hora_apertura, hora_cierre, costo_envio, pedido_minimo, estado, activo) VALUES
(4, 'Burger House', 'Comida rápida', 'Las mejores hamburguesas artesanales', 'Av. Vitacura 789', -33.4000, -70.6000, 5.0, '10:00:00', '23:00:00', 2500, 8000, 'ABIERTO', true),
(4, 'Sushi Master', 'Japonesa', 'Sushi fresco preparado al momento', 'Av. Apoquindo 456', -33.4100, -70.6050, 6.0, '12:00:00', '22:00:00', 3000, 12000, 'ABIERTO', true)
ON DUPLICATE KEY UPDATE nombre = nombre;
