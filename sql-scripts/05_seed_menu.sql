USE db_menu;
INSERT INTO menu_items (restaurant_id, nombre, descripcion, categoria, precio, stock_diario, disponible, activo) VALUES
(1, 'Hamburguesa Clásica', 'Carne, queso, lechuga, tomate', 'Plato fuerte', 6500, 50, true, true),
(1, 'Papas Fritas', 'Porción grande', 'Acompañamiento', 2500, 100, true, true),
(1, 'Coca-Cola 350ml', 'Bebida helada', 'Bebida', 1500, 200, true, true),
(2, 'Roll California', '8 piezas de sushi', 'Plato fuerte', 7000, 30, true, true),
(2, 'Sashimi Salmón', '6 piezas', 'Plato fuerte', 8500, 20, true, true)
ON DUPLICATE KEY UPDATE nombre = nombre;
