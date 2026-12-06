-- ============================================================================
-- V2: Catálogo base completo D&D 5e  manual de jugador
-- Resumen: 7 clases, 3 tipos de daño, 27 categorías, 257 ítems
-- ============================================================================

-- 1. Clases de ítem
INSERT INTO item_classes (name) VALUES
    ('Armaduras'),
    ('Armas'),
    ('Equipo de aventureros'),
    ('Herramientas'),
    ('Monturas y vehículos'),
    ('Mercancías'),
    ('Comida, bebida y alojamiento');

-- 2. Tipos de daño
INSERT INTO damage_types (name) VALUES
    ('Cortante'),
    ('Perforante'),
    ('Contundente');

-- 3. Categorías
INSERT INTO categories (name, enable, item_class_id) VALUES
    -- Armaduras
    ('Armaduras ligeras',               TRUE, (SELECT id FROM item_classes WHERE name = 'Armaduras')),
    ('Armaduras medias',                TRUE, (SELECT id FROM item_classes WHERE name = 'Armaduras')),
    ('Armaduras pesadas',               TRUE, (SELECT id FROM item_classes WHERE name = 'Armaduras')),
    ('Escudos',                         TRUE, (SELECT id FROM item_classes WHERE name = 'Armaduras')),
    -- Armas
    ('Armas cuerpo a cuerpo sencillas', TRUE, (SELECT id FROM item_classes WHERE name = 'Armas')),
    ('Armas a distancia sencillas',     TRUE, (SELECT id FROM item_classes WHERE name = 'Armas')),
    ('Armas cuerpo a cuerpo marciales', TRUE, (SELECT id FROM item_classes WHERE name = 'Armas')),
    ('Armas a distancia marciales',     TRUE, (SELECT id FROM item_classes WHERE name = 'Armas')),
    -- Equipo de aventureros
    ('Equipo general',                  TRUE, (SELECT id FROM item_classes WHERE name = 'Equipo de aventureros')),
    ('Canalizadores arcanos',           TRUE, (SELECT id FROM item_classes WHERE name = 'Equipo de aventureros')),
    ('Canalizadores druídicos',         TRUE, (SELECT id FROM item_classes WHERE name = 'Equipo de aventureros')),
    ('Munición',                        TRUE, (SELECT id FROM item_classes WHERE name = 'Equipo de aventureros')),
    ('Símbolos sagrados',               TRUE, (SELECT id FROM item_classes WHERE name = 'Equipo de aventureros')),
    -- Herramientas
    ('Herramientas de artesano',        TRUE, (SELECT id FROM item_classes WHERE name = 'Herramientas')),
    ('Herramientas generales',          TRUE, (SELECT id FROM item_classes WHERE name = 'Herramientas')),
    ('Instrumentos musicales',          TRUE, (SELECT id FROM item_classes WHERE name = 'Herramientas')),
    ('Juegos',                          TRUE, (SELECT id FROM item_classes WHERE name = 'Herramientas')),
    -- Monturas y vehículos
    ('Monturas y otros animales',       TRUE, (SELECT id FROM item_classes WHERE name = 'Monturas y vehículos')),
    ('Arreos, arneses y vehículos',     TRUE, (SELECT id FROM item_classes WHERE name = 'Monturas y vehículos')),
    ('Sillas',                          TRUE, (SELECT id FROM item_classes WHERE name = 'Monturas y vehículos')),
    ('Vehículos acuáticos',             TRUE, (SELECT id FROM item_classes WHERE name = 'Monturas y vehículos')),
    -- Mercancías
    ('Mercancías',                      TRUE, (SELECT id FROM item_classes WHERE name = 'Mercancías')),
    -- Comida, bebida y alojamiento
    ('Alimentos',                       TRUE, (SELECT id FROM item_classes WHERE name = 'Comida, bebida y alojamiento')),
    ('Cerveza',                         TRUE, (SELECT id FROM item_classes WHERE name = 'Comida, bebida y alojamiento')),
    ('Comidas (por día)',               TRUE, (SELECT id FROM item_classes WHERE name = 'Comida, bebida y alojamiento')),
    ('Estancia en posada (por día)',    TRUE, (SELECT id FROM item_classes WHERE name = 'Comida, bebida y alojamiento')),
    ('Vino',                            TRUE, (SELECT id FROM item_classes WHERE name = 'Comida, bebida y alojamiento'));

-- ============================================================================
-- 4. ARMADURAS (13 ítems -> ItemType.ARMOR)
-- ============================================================================
INSERT INTO items (name, description, price, weight, enable, category_id) VALUES
    -- Armaduras ligeras
    ('Acolchada',           'CA: 11 + modificador por Des.',           500,    8.00, TRUE, (SELECT id FROM categories WHERE name = 'Armaduras ligeras')),
    ('Cuero',               'CA: 11 + modificador por Des.',          1000,   10.00, TRUE, (SELECT id FROM categories WHERE name = 'Armaduras ligeras')),
    ('Cuero tachonado',     'CA: 12 + modificador por Des.',          4500,   13.00, TRUE, (SELECT id FROM categories WHERE name = 'Armaduras ligeras')),
    -- Armaduras medias
    ('Camisa de malla',     'CA: 13 + modificador por Des (máx. 2).', 5000,   20.00, TRUE, (SELECT id FROM categories WHERE name = 'Armaduras medias')),
    ('Cota de escamas',     'CA: 14 + modificador por Des (máx. 2).', 5000,   45.00, TRUE, (SELECT id FROM categories WHERE name = 'Armaduras medias')),
    ('Coraza',              'CA: 14 + modificador por Des (máx. 2).',40000,   20.00, TRUE, (SELECT id FROM categories WHERE name = 'Armaduras medias')),
    ('Media armadura',      'CA: 15 + modificador por Des (máx. 2).',75000,   40.00, TRUE, (SELECT id FROM categories WHERE name = 'Armaduras medias')),
    ('Pieles',              'CA: 12 + modificador por Des (máx. 2).', 1000,   12.00, TRUE, (SELECT id FROM categories WHERE name = 'Armaduras medias')),
    -- Armaduras pesadas
    ('Armadura de bandas',  'CA fija: 17.',                          20000,   60.00, TRUE, (SELECT id FROM categories WHERE name = 'Armaduras pesadas')),
    ('Armaduras de placas', 'CA fija: 18.',                         150000,   65.00, TRUE, (SELECT id FROM categories WHERE name = 'Armaduras pesadas')),
    ('Cota guarnecida',     'CA fija: 14.',                           3000,   40.00, TRUE, (SELECT id FROM categories WHERE name = 'Armaduras pesadas')),
    ('Cota de malla',       'CA fija: 16.',                           7500,   55.00, TRUE, (SELECT id FROM categories WHERE name = 'Armaduras pesadas')),
    -- Escudos
    ('Escudo',              'Bonificador de +2 a la Clase de Armadura.', 1000, 6.00, TRUE, (SELECT id FROM categories WHERE name = 'Escudos'));

INSERT INTO armors (item_id, armor_class, strength_requirement, stealth_disadvantage)
SELECT i.id, v.armor_class, v.strength_requirement, v.stealth_disadvantage
FROM (VALUES
    ('Acolchada',           11, NULL::INTEGER, TRUE),
    ('Cuero',               11, NULL::INTEGER, FALSE),
    ('Cuero tachonado',     12, NULL::INTEGER, FALSE),
    ('Camisa de malla',     13, NULL::INTEGER, FALSE),
    ('Cota de escamas',     14, NULL::INTEGER, TRUE),
    ('Coraza',              14, NULL::INTEGER, FALSE),
    ('Media armadura',      15, NULL::INTEGER, TRUE),
    ('Pieles',              12, NULL::INTEGER, FALSE),
    ('Armadura de bandas',  17, 15,            TRUE),
    ('Armaduras de placas', 18, 15,            TRUE),
    ('Cota guarnecida',     14, NULL::INTEGER, TRUE),
    ('Cota de malla',       16, 13,            TRUE),
    ('Escudo',               2, NULL::INTEGER, FALSE)
) AS v(name, armor_class, strength_requirement, stealth_disadvantage)
JOIN items i ON i.name = v.name;

-- ============================================================================
-- 5. ARMAS (37 ítems -> ItemType.WEAPON)
-- ============================================================================
INSERT INTO items (name, description, price, weight, enable, category_id) VALUES
    -- Armas cuerpo a cuerpo sencillas
    ('Bastón',              NULL,   20,  4.00, TRUE, (SELECT id FROM categories WHERE name = 'Armas cuerpo a cuerpo sencillas')),
    ('Daga',                NULL,  200,  1.00, TRUE, (SELECT id FROM categories WHERE name = 'Armas cuerpo a cuerpo sencillas')),
    ('Garrote',             NULL,   10,  2.00, TRUE, (SELECT id FROM categories WHERE name = 'Armas cuerpo a cuerpo sencillas')),
    ('Garrote grande',      NULL,   20, 10.00, TRUE, (SELECT id FROM categories WHERE name = 'Armas cuerpo a cuerpo sencillas')),
    ('Hacha de mano',       NULL,  500,  2.00, TRUE, (SELECT id FROM categories WHERE name = 'Armas cuerpo a cuerpo sencillas')),
    ('Hoz',                 NULL,  100,  2.00, TRUE, (SELECT id FROM categories WHERE name = 'Armas cuerpo a cuerpo sencillas')),
    ('Jabalina',            NULL,   50,  2.00, TRUE, (SELECT id FROM categories WHERE name = 'Armas cuerpo a cuerpo sencillas')),
    ('Lanza',               NULL,  100,  3.00, TRUE, (SELECT id FROM categories WHERE name = 'Armas cuerpo a cuerpo sencillas')),
    ('Martillo ligero',     NULL,  200,  2.00, TRUE, (SELECT id FROM categories WHERE name = 'Armas cuerpo a cuerpo sencillas')),
    ('Maza',                NULL,  500,  4.00, TRUE, (SELECT id FROM categories WHERE name = 'Armas cuerpo a cuerpo sencillas')),
    -- Armas a distancia sencillas
    ('Arco corto',          NULL, 2500,  2.00, TRUE, (SELECT id FROM categories WHERE name = 'Armas a distancia sencillas')),
    ('Ballesta ligera',     NULL, 2500,  5.00, TRUE, (SELECT id FROM categories WHERE name = 'Armas a distancia sencillas')),
    ('Dardo',               NULL,    5,  0.25, TRUE, (SELECT id FROM categories WHERE name = 'Armas a distancia sencillas')),
    ('Honda',               NULL,   10,  NULL, TRUE, (SELECT id FROM categories WHERE name = 'Armas a distancia sencillas')),
    -- Armas cuerpo a cuerpo marciales
    ('Alabarda',            NULL, 2000,  6.00, TRUE, (SELECT id FROM categories WHERE name = 'Armas cuerpo a cuerpo marciales')),
    ('Cimitarra',           NULL, 2500,  3.00, TRUE, (SELECT id FROM categories WHERE name = 'Armas cuerpo a cuerpo marciales')),
    ('Espada corta',        NULL, 1000,  2.00, TRUE, (SELECT id FROM categories WHERE name = 'Armas cuerpo a cuerpo marciales')),
    ('Espada larga',        NULL, 1500,  3.00, TRUE, (SELECT id FROM categories WHERE name = 'Armas cuerpo a cuerpo marciales')),
    ('Espadón',             NULL, 5000,  6.00, TRUE, (SELECT id FROM categories WHERE name = 'Armas cuerpo a cuerpo marciales')),
    ('Estoque',             NULL, 2500,  2.00, TRUE, (SELECT id FROM categories WHERE name = 'Armas cuerpo a cuerpo marciales')),
    ('Flagelo',             NULL, 1000,  2.00, TRUE, (SELECT id FROM categories WHERE name = 'Armas cuerpo a cuerpo marciales')),
    ('Guja',                NULL, 2000,  6.00, TRUE, (SELECT id FROM categories WHERE name = 'Armas cuerpo a cuerpo marciales')),
    ('Hacha a dos manos',   NULL, 3000,  7.00, TRUE, (SELECT id FROM categories WHERE name = 'Armas cuerpo a cuerpo marciales')),
    ('Hacha de guerra',     NULL, 1000,  4.00, TRUE, (SELECT id FROM categories WHERE name = 'Armas cuerpo a cuerpo marciales')),
    ('Lanza de caballería', NULL, 1000,  6.00, TRUE, (SELECT id FROM categories WHERE name = 'Armas cuerpo a cuerpo marciales')),
    ('Látigo',              NULL,  200,  3.00, TRUE, (SELECT id FROM categories WHERE name = 'Armas cuerpo a cuerpo marciales')),
    ('Lucero del alba',     NULL, 1500,  4.00, TRUE, (SELECT id FROM categories WHERE name = 'Armas cuerpo a cuerpo marciales')),
    ('Martillo de guerra',  NULL, 1500,  2.00, TRUE, (SELECT id FROM categories WHERE name = 'Armas cuerpo a cuerpo marciales')),
    ('Maza a dos manos',    NULL, 1000, 10.00, TRUE, (SELECT id FROM categories WHERE name = 'Armas cuerpo a cuerpo marciales')),
    ('Pica',                NULL,  500, 18.00, TRUE, (SELECT id FROM categories WHERE name = 'Armas cuerpo a cuerpo marciales')),
    ('Pico de guerra',      NULL,  500,  2.00, TRUE, (SELECT id FROM categories WHERE name = 'Armas cuerpo a cuerpo marciales')),
    ('Tridente',            NULL,  500,  4.00, TRUE, (SELECT id FROM categories WHERE name = 'Armas cuerpo a cuerpo marciales')),
    -- Armas a distancia marciales
    ('Arco largo',          NULL, 5000,  2.00, TRUE, (SELECT id FROM categories WHERE name = 'Armas a distancia marciales')),
    ('Ballesta de mano',    NULL, 7500,  3.00, TRUE, (SELECT id FROM categories WHERE name = 'Armas a distancia marciales')),
    ('Ballesta pesada',     NULL, 5000, 18.00, TRUE, (SELECT id FROM categories WHERE name = 'Armas a distancia marciales')),
    ('Cerbatana',           NULL, 1000,  1.00, TRUE, (SELECT id FROM categories WHERE name = 'Armas a distancia marciales')),
    ('Red',                 'No inflige daño directo; atrapa al objetivo al impactar.', 100, 3.00, TRUE, (SELECT id FROM categories WHERE name = 'Armas a distancia marciales'));

INSERT INTO weapons (item_id, damage_dice, damage_type_id, properties)
SELECT i.id, v.damage_dice, dt.id, v.properties
FROM (VALUES
    ('Bastón',              '1d6',  'Contundente', 'Versátil (1d8)'),
    ('Daga',                '1d4',  'Perforante',  'Arrojadiza (alcance 20/60), ligera, sutil'),
    ('Garrote',             '1d4',  'Contundente', 'Ligero'),
    ('Garrote grande',      '1d8',  'Contundente', 'A dos manos'),
    ('Hacha de mano',       '1d6',  'Cortante',    'Arrojadiza (alcance 20/60), ligera'),
    ('Hoz',                 '1d4',  'Cortante',    'Ligera'),
    ('Jabalina',            '1d6',  'Perforante',  'Arrojadiza (alcance 30/120)'),
    ('Lanza',               '1d6',  'Perforante',  'Arrojadiza (alcance 20/60), versátil (1d8)'),
    ('Martillo ligero',     '1d4',  'Contundente', 'Arrojadizo (alcance 20/60), ligero'),
    ('Maza',                '1d6',  'Contundente', NULL::TEXT),
    ('Arco corto',          '1d6',  'Perforante',  'A dos manos, munición (alcance 80/320)'),
    ('Ballesta ligera',     '1d8',  'Perforante',  'A dos manos, munición (alcance 80/320), recarga'),
    ('Dardo',               '1d4',  'Perforante',  'Arrojadizo (alcance 20/60), sutil'),
    ('Honda',               '1d4',  'Contundente', 'Munición (alcance 30/120)'),
    ('Alabarda',            '1d10', 'Cortante',    'A dos manos, gran alcance, pesada'),
    ('Cimitarra',           '1d6',  'Cortante',    'Ligera, sutil'),
    ('Espada corta',        '1d6',  'Perforante',  'Ligera, sutil'),
    ('Espada larga',        '1d8',  'Cortante',    'Versátil (1d10)'),
    ('Espadón',             '2d6',  'Cortante',    'A dos manos, pesada'),
    ('Estoque',             '1d8',  'Perforante',  'Sutil'),
    ('Flagelo',             '1d8',  'Contundente', NULL::TEXT),
    ('Guja',                '1d10', 'Cortante',    'A dos manos, gran alcance, pesada'),
    ('Hacha a dos manos',   '1d12', 'Cortante',    'A dos manos, pesada'),
    ('Hacha de guerra',     '1d8',  'Cortante',    'Versátil (1d10)'),
    ('Lanza de caballería', '1d12', 'Perforante',  'Gran alcance, especial'),
    ('Látigo',              '1d4',  'Cortante',    'Gran alcance, sutil'),
    ('Lucero del alba',     '1d8',  'Perforante',  NULL::TEXT),
    ('Martillo de guerra',  '1d8',  'Contundente', 'Versátil (1d10)'),
    ('Maza a dos manos',    '2d6',  'Contundente', 'A dos manos, pesada'),
    ('Pica',                '1d10', 'Perforante',  'A dos manos, gran alcance, pesada'),
    ('Pico de guerra',      '1d8',  'Perforante',  NULL::TEXT),
    ('Tridente',            '1d6',  'Perforante',  'Arrojadiza (alcance 20/60), versátil (1d8)'),
    ('Arco largo',          '1d8',  'Perforante',  'A dos manos, munición (alcance 150/600), pesada'),
    ('Ballesta de mano',    '1d6',  'Perforante',  'Ligera, munición (alcance 30/120), recarga'),
    ('Ballesta pesada',     '1d10', 'Perforante',  'A dos manos, munición (alcance 100/400), pesada, recarga'),
    ('Cerbatana',           '1',    'Perforante',  'Munición (alcance 25/100), recarga'),
    ('Red',                 '—',    NULL::VARCHAR, 'Arrojadiza (alcance 5/15), especial')
) AS v(name, damage_dice, damage_type, properties)
JOIN items i ON i.name = v.name
LEFT JOIN damage_types dt ON dt.name = v.damage_type;

-- ============================================================================
-- 6. EQUIPO DE AVENTUREROS (99 ítems -> ItemType.GENERAL)
-- ============================================================================
INSERT INTO items (name, description, price, weight, enable, category_id) VALUES
    -- Equipo general (83 ítems)
    ('Ábaco',                            NULL,                                  200,  2.00, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Abrojos (bolsa de 20)',            NULL,                                  100,  2.00, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Aceite (frasco)',                  NULL,                                   10,  1.00, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Ácido (vial)',                     NULL,                                 2500,  1.00, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Agua bendita (frasco)',            NULL,                                 2500,  1.00, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Aljaba',                           NULL,                                  100,  1.00, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Anillo de sellar',                 NULL,                                  500,  NULL, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Antitoxina (vial)',                NULL,                                 5000,  NULL, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Antorcha',                         NULL,                                    1,  1.00, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Ariete portátil',                  NULL,                                  400, 35.00, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Balanza de mercader',              NULL,                                  500,  3.00, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Barril',                           NULL,                                  200, 70.00, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Bolas de metal (bolsa de 1.000)',  NULL,                                  100,  2.00, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Bolsa',                            NULL,                                   50,  1.00, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Botella de cristal',               NULL,                                  200,  2.00, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Cadena (10 pies)',                 NULL,                                  500, 10.00, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Campana',                          NULL,                                  100,  NULL, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Cantimplora',                      'Peso indicado de 5 lb cuando está llena.', 20, 5.00, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Caña de pescar',                   NULL,                                  100,  4.00, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Catalejo',                         NULL,                               100000,  1.00, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Cerradura',                        NULL,                                 1000,  1.00, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Cesta',                            NULL,                                   40,  2.00, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Cofre',                            NULL,                                  500, 25.00, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Cuerda de cáñamo (50 pies)',       NULL,                                  100, 10.00, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Cuerda de seda (50 pies)',         NULL,                                 1000,  5.00, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Cubo',                             NULL,                                    5,  2.00, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Escalera (10 pies)',               NULL,                                   10, 25.00, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Espejito de acero',                NULL,                                  500,  0.50, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Esposas',                          NULL,                                  200,  6.00, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Estuche para mapa o pergamino',    NULL,                                  100,  1.00, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Estuche para virotes de ballesta', NULL,                                  100,  1.00, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Frasco o jarra',                   NULL,                                    2,  1.00, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Fuego de alquimista (frasco)',     NULL,                                 5000,  1.00, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Garfio de escalada',               NULL,                                  200,  4.00, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Jabón',                            NULL,                                    2,  NULL, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Jarro o cántaro',                  NULL,                                    2,  4.00, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Lacre',                            NULL,                                   50,  NULL, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Lámpara',                          NULL,                                   50,  1.00, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Libro',                            NULL,                                 2500,  5.00, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Libro de conjuros',                NULL,                                 5000,  3.00, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Linterna de ojo de buey',          NULL,                                 1000,  2.00, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Linterna sorda',                   NULL,                                  500,  2.00, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Lupa',                             NULL,                                10000,  NULL, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Manta',                            NULL,                                   50,  3.00, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Martillo',                         NULL,                                  100,  3.00, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Mazo',                             NULL,                                  200, 10.00, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Mochila',                          NULL,                                  200,  5.00, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Olla de hierro',                   NULL,                                  200, 10.00, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Pala',                             NULL,                                  200,  5.00, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Palanqueta',                       NULL,                                  200,  5.00, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Papel (una hoja)',                 NULL,                                   20,  NULL, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Perfume (un vial)',                NULL,                                  500,  NULL, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Pergamino (una hoja)',             NULL,                                   10,  NULL, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Petate',                           NULL,                                  100,  7.00, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Pico de minero',                   NULL,                                  200, 10.00, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Piedra de afilar',                 NULL,                                    1,  1.00, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Pinchos de hierro (10)',           NULL,                                  100,  5.00, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Pitón',                            NULL,                                    5,  0.25, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Pluma (para escribir)',            NULL,                                    2,  NULL, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Poción de curación',               NULL,                                 5000,  0.50, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Polipasto',                        NULL,                                  100,  5.00, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Raciones (1 día)',                 NULL,                                   50,  2.00, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Reloj de arena',                   NULL,                                 2500,  1.00, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Ropas comunes',                    NULL,                                   50,  3.00, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Ropas de calidad',                 NULL,                                 1500,  6.00, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Ropas de viaje',                   NULL,                                  200,  4.00, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Ropas, disfraz',                   NULL,                                  500,  4.00, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Saco',                             NULL,                                    1,  0.50, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Saquito de componentes',           NULL,                                 2500,  2.00, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Silbato de supervivencia',         NULL,                                    5,  NULL, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Tienda para dos personas',         NULL,                                  200, 20.00, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Tinta, botella de 1 onza',         NULL,                                 1000,  NULL, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Tiza (1 trozo)',                   NULL,                                    1,  NULL, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Trampa para cazar',                NULL,                                  500, 25.00, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Túnica',                           NULL,                                  100,  4.00, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Utensilios de cocina',             NULL,                                   20,  1.00, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Útiles de escalada',               NULL,                                 2500, 12.00, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Útiles de sanador',                NULL,                                  500,  3.00, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Vara (10 pies)',                   NULL,                                    5,  7.00, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Vela',                             NULL,                                    1,  NULL, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Veneno básico (vial)',             NULL,                                10000,  NULL, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Vial',                             NULL,                                  100,  NULL, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    ('Yesquero',                         NULL,                                   50,  1.00, TRUE, (SELECT id FROM categories WHERE name = 'Equipo general')),
    -- Canalizadores arcanos (5 ítems)
    ('Cristal',                          NULL,                                 1000,  1.00, TRUE, (SELECT id FROM categories WHERE name = 'Canalizadores arcanos')),
    ('Bastón (canalizador arcano)',      NULL,                                  500,  4.00, TRUE, (SELECT id FROM categories WHERE name = 'Canalizadores arcanos')),
    ('Orbe',                             NULL,                                 2000,  3.00, TRUE, (SELECT id FROM categories WHERE name = 'Canalizadores arcanos')),
    ('Vara',                             NULL,                                 1000,  2.00, TRUE, (SELECT id FROM categories WHERE name = 'Canalizadores arcanos')),
    ('Varita',                           NULL,                                 1000,  1.00, TRUE, (SELECT id FROM categories WHERE name = 'Canalizadores arcanos')),
    -- Canalizadores druídicos (4 ítems)
    ('Bastón de madera',                 NULL,                                  500,  4.00, TRUE, (SELECT id FROM categories WHERE name = 'Canalizadores druídicos')),
    ('Rama de muérdago',                 NULL,                                  100,  NULL, TRUE, (SELECT id FROM categories WHERE name = 'Canalizadores druídicos')),
    ('Tótem',                            NULL,                                  100,  NULL, TRUE, (SELECT id FROM categories WHERE name = 'Canalizadores druídicos')),
    ('Varita de tejo',                   NULL,                                 1000,  1.00, TRUE, (SELECT id FROM categories WHERE name = 'Canalizadores druídicos')),
    -- Munición (4 ítems)
    ('Balas de honda (20)',              NULL,                                    4,  1.50, TRUE, (SELECT id FROM categories WHERE name = 'Munición')),
    ('Dardos de cerbatana (50)',         NULL,                                  100,  1.00, TRUE, (SELECT id FROM categories WHERE name = 'Munición')),
    ('Flechas (20)',                     NULL,                                  100,  1.00, TRUE, (SELECT id FROM categories WHERE name = 'Munición')),
    ('Virotes de ballesta (20)',         NULL,                                  100,  1.50, TRUE, (SELECT id FROM categories WHERE name = 'Munición')),
    -- Símbolos sagrados (3 ítems)
    ('Amuleto',                          NULL,                                  500,  1.00, TRUE, (SELECT id FROM categories WHERE name = 'Símbolos sagrados')),
    ('Emblema',                          NULL,                                  500,  NULL, TRUE, (SELECT id FROM categories WHERE name = 'Símbolos sagrados')),
    ('Relicario',                        NULL,                                  500,  2.00, TRUE, (SELECT id FROM categories WHERE name = 'Símbolos sagrados'));

-- ============================================================================
-- 7. HERRAMIENTAS (37 ítems -> ItemType.GENERAL)
-- ============================================================================
INSERT INTO items (name, description, price, weight, enable, category_id) VALUES
    -- Herramientas de artesano (17 ítems)
    ('Herramientas de albañil',            NULL, 1000,  8.00, TRUE, (SELECT id FROM categories WHERE name = 'Herramientas de artesano')),
    ('Herramientas de alfarero',           NULL, 1000,  3.00, TRUE, (SELECT id FROM categories WHERE name = 'Herramientas de artesano')),
    ('Herramientas de carpintero',         NULL,  800,  6.00, TRUE, (SELECT id FROM categories WHERE name = 'Herramientas de artesano')),
    ('Herramientas de cartógrafo',         NULL, 1500,  6.00, TRUE, (SELECT id FROM categories WHERE name = 'Herramientas de artesano')),
    ('Herramientas de curtidor',           NULL,  500,  5.00, TRUE, (SELECT id FROM categories WHERE name = 'Herramientas de artesano')),
    ('Herramientas de ebanista',           NULL,  100,  5.00, TRUE, (SELECT id FROM categories WHERE name = 'Herramientas de artesano')),
    ('Herramientas de herrero',            NULL, 2000,  8.00, TRUE, (SELECT id FROM categories WHERE name = 'Herramientas de artesano')),
    ('Herramientas de joyero',             NULL, 2500,  2.00, TRUE, (SELECT id FROM categories WHERE name = 'Herramientas de artesano')),
    ('Herramientas de manitas',            NULL, 5000, 10.00, TRUE, (SELECT id FROM categories WHERE name = 'Herramientas de artesano')),
    ('Herramientas de soplador de vidrio', NULL, 3000,  5.00, TRUE, (SELECT id FROM categories WHERE name = 'Herramientas de artesano')),
    ('Herramientas de tejedor',            NULL,  100,  5.00, TRUE, (SELECT id FROM categories WHERE name = 'Herramientas de artesano')),
    ('Herramientas de zapatero',           NULL,  500,  5.00, TRUE, (SELECT id FROM categories WHERE name = 'Herramientas de artesano')),
    ('Suministros de alquimista',          NULL, 5000,  8.00, TRUE, (SELECT id FROM categories WHERE name = 'Herramientas de artesano')),
    ('Suministros de calígrafo',           NULL, 1000,  5.00, TRUE, (SELECT id FROM categories WHERE name = 'Herramientas de artesano')),
    ('Suministros de cervecero',           NULL, 2000,  9.00, TRUE, (SELECT id FROM categories WHERE name = 'Herramientas de artesano')),
    ('Suministros de pintor',              NULL, 1000,  5.00, TRUE, (SELECT id FROM categories WHERE name = 'Herramientas de artesano')),
    ('Útiles de cocinero',                 NULL,  100,  8.00, TRUE, (SELECT id FROM categories WHERE name = 'Herramientas de artesano')),
    -- Herramientas generales (6 ítems)
    ('Herramientas de ladrón',             NULL, 2500,  1.00, TRUE, (SELECT id FROM categories WHERE name = 'Herramientas generales')),
    ('Herramientas de navegante',          NULL, 2500,  2.00, TRUE, (SELECT id FROM categories WHERE name = 'Herramientas generales')),
    ('Útiles de envenenador',              NULL, 5000,  2.00, TRUE, (SELECT id FROM categories WHERE name = 'Herramientas generales')),
    ('Útiles de herborista',               NULL,  500,  3.00, TRUE, (SELECT id FROM categories WHERE name = 'Herramientas generales')),
    ('Útiles para disfrazarse',            NULL, 2500,  3.00, TRUE, (SELECT id FROM categories WHERE name = 'Herramientas generales')),
    ('Útiles para falsificar',             NULL, 1500,  5.00, TRUE, (SELECT id FROM categories WHERE name = 'Herramientas generales')),
    -- Instrumentos musicales (10 ítems)
    ('Chirimía',                           NULL,  200,  1.00, TRUE, (SELECT id FROM categories WHERE name = 'Instrumentos musicales')),
    ('Cuerno',                             NULL,  300,  2.00, TRUE, (SELECT id FROM categories WHERE name = 'Instrumentos musicales')),
    ('Dulcémele',                          NULL, 2500, 10.00, TRUE, (SELECT id FROM categories WHERE name = 'Instrumentos musicales')),
    ('Flauta',                             NULL,  200,  1.00, TRUE, (SELECT id FROM categories WHERE name = 'Instrumentos musicales')),
    ('Flauta de pan',                      NULL, 1200,  2.00, TRUE, (SELECT id FROM categories WHERE name = 'Instrumentos musicales')),
    ('Gaita',                              NULL, 3000,  6.00, TRUE, (SELECT id FROM categories WHERE name = 'Instrumentos musicales')),
    ('Laúd',                               NULL, 3500,  2.00, TRUE, (SELECT id FROM categories WHERE name = 'Instrumentos musicales')),
    ('Lira',                               NULL, 3000,  2.00, TRUE, (SELECT id FROM categories WHERE name = 'Instrumentos musicales')),
    ('Tambor',                             NULL,  600,  3.00, TRUE, (SELECT id FROM categories WHERE name = 'Instrumentos musicales')),
    ('Viola',                              NULL, 3000,  1.00, TRUE, (SELECT id FROM categories WHERE name = 'Instrumentos musicales')),
    -- Juegos (4 ítems)
    ('Ajedrez Dragón',                     NULL,  100,  0.50, TRUE, (SELECT id FROM categories WHERE name = 'Juegos')),
    ('Apuesta de los Tres Dragones',       NULL,  100,  NULL, TRUE, (SELECT id FROM categories WHERE name = 'Juegos')),
    ('Dados',                              NULL,   10,  NULL, TRUE, (SELECT id FROM categories WHERE name = 'Juegos')),
    ('Naipes',                             NULL,   50,  NULL, TRUE, (SELECT id FROM categories WHERE name = 'Juegos'));

-- ============================================================================
-- 8. MONTURAS, ARREOS Y VEHÍCULOS (28 ítems: 14 TravelOption + 14 GENERAL)
-- ============================================================================
-- 8a. Monturas y otros animales + Vehículos acuáticos (14 ítems -> ItemType.TRAVEL_OPTION)
INSERT INTO items (name, description, price, weight, enable, category_id) VALUES
    -- Monturas y otros animales (8 ítems)
    ('Burro o mula',       NULL,     800, NULL, TRUE, (SELECT id FROM categories WHERE name = 'Monturas y otros animales')),
    ('Caballo de guerra',  NULL,   40000, NULL, TRUE, (SELECT id FROM categories WHERE name = 'Monturas y otros animales')),
    ('Caballo de monta',   NULL,    7500, NULL, TRUE, (SELECT id FROM categories WHERE name = 'Monturas y otros animales')),
    ('Caballo de tiro',    NULL,    5000, NULL, TRUE, (SELECT id FROM categories WHERE name = 'Monturas y otros animales')),
    ('Camello',            NULL,    5000, NULL, TRUE, (SELECT id FROM categories WHERE name = 'Monturas y otros animales')),
    ('Elefante',           NULL,   20000, NULL, TRUE, (SELECT id FROM categories WHERE name = 'Monturas y otros animales')),
    ('Mastín',             NULL,    2500, NULL, TRUE, (SELECT id FROM categories WHERE name = 'Monturas y otros animales')),
    ('Poni',               NULL,    3000, NULL, TRUE, (SELECT id FROM categories WHERE name = 'Monturas y otros animales')),
    -- Vehículos acuáticos (6 ítems)
    ('Barcaza',            NULL,  300000, NULL, TRUE, (SELECT id FROM categories WHERE name = 'Vehículos acuáticos')),
    ('Bote de remos',      NULL,    5000, NULL, TRUE, (SELECT id FROM categories WHERE name = 'Vehículos acuáticos')),
    ('Drakkar',            NULL, 1000000, NULL, TRUE, (SELECT id FROM categories WHERE name = 'Vehículos acuáticos')),
    ('Galera',             NULL, 3000000, NULL, TRUE, (SELECT id FROM categories WHERE name = 'Vehículos acuáticos')),
    ('Navío de guerra',    NULL, 2500000, NULL, TRUE, (SELECT id FROM categories WHERE name = 'Vehículos acuáticos')),
    ('Velero',             NULL, 1000000, NULL, TRUE, (SELECT id FROM categories WHERE name = 'Vehículos acuáticos'));

INSERT INTO travel_options (item_id, speed, carrying_capacity)
SELECT i.id, v.speed, v.carrying_capacity
FROM (VALUES
    ('Burro o mula',       '40 pies',           420),
    ('Caballo de guerra',  '60 pies',           540),
    ('Caballo de monta',   '60 pies',           480),
    ('Caballo de tiro',    '40 pies',           540),
    ('Camello',            '50 pies',           480),
    ('Elefante',           '40 pies',          1320),
    ('Mastín',             '40 pies',           195),
    ('Poni',               '40 pies',           225),
    ('Barcaza',            '1 milla/hora',      NULL::INTEGER),
    ('Bote de remos',      '1 1/2 millas/hora', NULL::INTEGER),
    ('Drakkar',            '3 millas/hora',     NULL::INTEGER),
    ('Galera',             '4 millas/hora',     NULL::INTEGER),
    ('Navío de guerra',    '2 1/2 millas/hora', NULL::INTEGER),
    ('Velero',             '2 millas/hora',     NULL::INTEGER)
) AS v(name, speed, carrying_capacity)
JOIN items i ON i.name = v.name;

-- 8b. Arreos, arneses, vehículos tirados por animales y sillas (14 ítems -> ItemType.GENERAL)
INSERT INTO items (name, description, price, weight, enable, category_id) VALUES
    ('Alforjas',             NULL,   400,   8.00, TRUE, (SELECT id FROM categories WHERE name = 'Arreos, arneses y vehículos')),
    ('Alimento (por día)',   NULL,     5,  10.00, TRUE, (SELECT id FROM categories WHERE name = 'Arreos, arneses y vehículos')),
    ('Barda',                'Armadura para monturas. Precio: x4 del coste de la armadura equivalente; Peso: x2.', 0, NULL, TRUE, (SELECT id FROM categories WHERE name = 'Arreos, arneses y vehículos')),
    ('Bocado y bridas',      NULL,   200,   1.00, TRUE, (SELECT id FROM categories WHERE name = 'Arreos, arneses y vehículos')),
    ('Carreta',              NULL,  1500, 200.00, TRUE, (SELECT id FROM categories WHERE name = 'Arreos, arneses y vehículos')),
    ('Carro',                NULL,  3500, 400.00, TRUE, (SELECT id FROM categories WHERE name = 'Arreos, arneses y vehículos')),
    ('Carro de guerra',      NULL, 25000, 100.00, TRUE, (SELECT id FROM categories WHERE name = 'Arreos, arneses y vehículos')),
    ('Carruaje',             NULL, 10000, 600.00, TRUE, (SELECT id FROM categories WHERE name = 'Arreos, arneses y vehículos')),
    ('Estabulado (por día)', NULL,    50,   NULL, TRUE, (SELECT id FROM categories WHERE name = 'Arreos, arneses y vehículos')),
    ('Trineo',               NULL,  2000, 300.00, TRUE, (SELECT id FROM categories WHERE name = 'Arreos, arneses y vehículos')),
    -- Sillas
    ('Silla de tiro',        NULL,   500,  15.00, TRUE, (SELECT id FROM categories WHERE name = 'Sillas')),
    ('Silla de monta',       NULL,  1000,  25.00, TRUE, (SELECT id FROM categories WHERE name = 'Sillas')),
    ('Silla exótica',        NULL,  6000,  40.00, TRUE, (SELECT id FROM categories WHERE name = 'Sillas')),
    ('Silla militar',        NULL,  2000,  30.00, TRUE, (SELECT id FROM categories WHERE name = 'Sillas'));

-- ============================================================================
-- 9. MERCANCÍAS (23 ítems -> ItemType.GENERAL)
-- ============================================================================
INSERT INTO items (name, description, price, weight, enable, category_id) VALUES
    ('Trigo (1 lb)',               NULL,     1, 1.00, TRUE, (SELECT id FROM categories WHERE name = 'Mercancías')),
    ('Harina (1 lb)',              NULL,     2, 1.00, TRUE, (SELECT id FROM categories WHERE name = 'Mercancías')),
    ('Pollo',                      NULL,     2, NULL, TRUE, (SELECT id FROM categories WHERE name = 'Mercancías')),
    ('Sal (1 lb)',                 NULL,     5, 1.00, TRUE, (SELECT id FROM categories WHERE name = 'Mercancías')),
    ('Hierro (1 lb)',              NULL,    10, 1.00, TRUE, (SELECT id FROM categories WHERE name = 'Mercancías')),
    ('Lona (1 yarda cuadrada)',    NULL,    10, NULL, TRUE, (SELECT id FROM categories WHERE name = 'Mercancías')),
    ('Cobre (1 lb)',               NULL,    50, 1.00, TRUE, (SELECT id FROM categories WHERE name = 'Mercancías')),
    ('Algodón (1 yarda cuadrada)', NULL,    50, NULL, TRUE, (SELECT id FROM categories WHERE name = 'Mercancías')),
    ('Jengibre (1 lb)',            NULL,   100, 1.00, TRUE, (SELECT id FROM categories WHERE name = 'Mercancías')),
    ('Cabra',                      NULL,   100, NULL, TRUE, (SELECT id FROM categories WHERE name = 'Mercancías')),
    ('Canela (1 lb)',              NULL,   200, 1.00, TRUE, (SELECT id FROM categories WHERE name = 'Mercancías')),
    ('Pimienta (1 lb)',            NULL,   200, 1.00, TRUE, (SELECT id FROM categories WHERE name = 'Mercancías')),
    ('Oveja',                      NULL,   200, NULL, TRUE, (SELECT id FROM categories WHERE name = 'Mercancías')),
    ('Clavo (1 lb)',               NULL,   300, 1.00, TRUE, (SELECT id FROM categories WHERE name = 'Mercancías')),
    ('Cerdo',                      NULL,   300, NULL, TRUE, (SELECT id FROM categories WHERE name = 'Mercancías')),
    ('Plata (1 lb)',               NULL,   500, 1.00, TRUE, (SELECT id FROM categories WHERE name = 'Mercancías')),
    ('Lino (1 yarda cuadrada)',    NULL,   500, NULL, TRUE, (SELECT id FROM categories WHERE name = 'Mercancías')),
    ('Seda (1 yarda cuadrada)',    NULL,  1000, NULL, TRUE, (SELECT id FROM categories WHERE name = 'Mercancías')),
    ('Vaca',                       NULL,  1000, NULL, TRUE, (SELECT id FROM categories WHERE name = 'Mercancías')),
    ('Azafrán (1 lb)',             NULL,  1500, 1.00, TRUE, (SELECT id FROM categories WHERE name = 'Mercancías')),
    ('Buey',                       NULL,  1500, NULL, TRUE, (SELECT id FROM categories WHERE name = 'Mercancías')),
    ('Oro (1 lb)',                 NULL,  5000, 1.00, TRUE, (SELECT id FROM categories WHERE name = 'Mercancías')),
    ('Platino (1 lb)',             NULL, 50000, 1.00, TRUE, (SELECT id FROM categories WHERE name = 'Mercancías'));

-- ============================================================================
-- 10. COMIDA, BEBIDA Y ALOJAMIENTO (20 ítems -> ItemType.GENERAL)
-- ============================================================================
INSERT INTO items (name, description, price, weight, enable, category_id) VALUES
    -- Alimentos
    ('Banquete (por persona)',           NULL, 1000, NULL, TRUE, (SELECT id FROM categories WHERE name = 'Alimentos')),
    ('Carne, trozo',                     NULL,   30, NULL, TRUE, (SELECT id FROM categories WHERE name = 'Alimentos')),
    ('Pan, hogaza',                      NULL,    2, NULL, TRUE, (SELECT id FROM categories WHERE name = 'Alimentos')),
    ('Queso, trozo',                     NULL,   10, NULL, TRUE, (SELECT id FROM categories WHERE name = 'Alimentos')),
    -- Cerveza
    ('Cerveza (galón)',                  NULL,   20, NULL, TRUE, (SELECT id FROM categories WHERE name = 'Cerveza')),
    ('Cerveza (jarra)',                  NULL,    4, NULL, TRUE, (SELECT id FROM categories WHERE name = 'Cerveza')),
    -- Comidas (por día)
    ('Comida miserable (por día)',       NULL,    3, NULL, TRUE, (SELECT id FROM categories WHERE name = 'Comidas (por día)')),
    ('Comida pobre (por día)',           NULL,    6, NULL, TRUE, (SELECT id FROM categories WHERE name = 'Comidas (por día)')),
    ('Comida modesta (por día)',         NULL,   30, NULL, TRUE, (SELECT id FROM categories WHERE name = 'Comidas (por día)')),
    ('Comida cómoda (por día)',          NULL,   50, NULL, TRUE, (SELECT id FROM categories WHERE name = 'Comidas (por día)')),
    ('Comida lujosa (por día)',          NULL,   80, NULL, TRUE, (SELECT id FROM categories WHERE name = 'Comidas (por día)')),
    ('Comida aristocrática (por día)',   NULL,  200, NULL, TRUE, (SELECT id FROM categories WHERE name = 'Comidas (por día)')),
    -- Estancia en posada (por día)
    ('Estancia miserable (por día)',     NULL,    7, NULL, TRUE, (SELECT id FROM categories WHERE name = 'Estancia en posada (por día)')),
    ('Estancia pobre (por día)',         NULL,   10, NULL, TRUE, (SELECT id FROM categories WHERE name = 'Estancia en posada (por día)')),
    ('Estancia modesta (por día)',       NULL,   50, NULL, TRUE, (SELECT id FROM categories WHERE name = 'Estancia en posada (por día)')),
    ('Estancia cómoda (por día)',        NULL,   80, NULL, TRUE, (SELECT id FROM categories WHERE name = 'Estancia en posada (por día)')),
    ('Estancia lujosa (por día)',        NULL,  200, NULL, TRUE, (SELECT id FROM categories WHERE name = 'Estancia en posada (por día)')),
    ('Estancia aristocrática (por día)', NULL,  400, NULL, TRUE, (SELECT id FROM categories WHERE name = 'Estancia en posada (por día)')),
    -- Vino
    ('Vino común (jarra)',               NULL,   20, NULL, TRUE, (SELECT id FROM categories WHERE name = 'Vino')),
    ('Vino de calidad (botella)',        NULL, 1000, NULL, TRUE, (SELECT id FROM categories WHERE name = 'Vino'));