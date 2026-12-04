-- ============================================================================
-- V2: Datos semilla base del catálogo D&D 5e
-- ============================================================================

-- 1. Clases de ítem
INSERT INTO item_classes (name) VALUES
    ('Armas'),
    ('Armaduras'),
    ('Equipo de aventura'),
    ('Monturas y vehículos');

-- 2. Tipos de daño (13 oficiales de D&D 5e)
INSERT INTO damage_types (name) VALUES
    ('Cortante'),
    ('Perforante'),
    ('Contundente'),
    ('Fuego'),
    ('Frío'),
    ('Relámpago'),
    ('Trueno'),
    ('Ácido'),
    ('Veneno'),
    ('Necrótico'),
    ('Radiante'),
    ('Psíquico'),
    ('Fuerza');

-- 3. Categorías base
INSERT INTO categories (name, enable, item_class_id) VALUES
    ('Armas cuerpo a cuerpo simples',   TRUE, (SELECT id FROM item_classes WHERE name = 'Armas')),
    ('Armas cuerpo a cuerpo marciales', TRUE, (SELECT id FROM item_classes WHERE name = 'Armas')),
    ('Armas a distancia marciales',     TRUE, (SELECT id FROM item_classes WHERE name = 'Armas')),
    ('Armadura ligera',                 TRUE, (SELECT id FROM item_classes WHERE name = 'Armaduras')),
    ('Armadura media',                  TRUE, (SELECT id FROM item_classes WHERE name = 'Armaduras')),
    ('Armadura pesada',                 TRUE, (SELECT id FROM item_classes WHERE name = 'Armaduras')),
    ('Consumibles',                     TRUE, (SELECT id FROM item_classes WHERE name = 'Equipo de aventura')),
    ('Suministros de exploración',      TRUE, (SELECT id FROM item_classes WHERE name = 'Equipo de aventura')),
    ('Monturas',                        TRUE, (SELECT id FROM item_classes WHERE name = 'Monturas y vehículos')),
    ('Vehículos terrestres',            TRUE, (SELECT id FROM item_classes WHERE name = 'Monturas y vehículos'));

-- 4. Ítems generales (General)
INSERT INTO items (name, description, price, weight, enable, category_id) VALUES
    (
        'Poción de curación',
        'Recupera 2d4 + 2 puntos de golpe al beberla como acción.',
        5000,
        0.50,
        TRUE,
        (SELECT id FROM categories WHERE name = 'Consumibles')
    ),
    (
        'Cuerda de cáñamo (15 m)',
        'Cuerda resistente con 2 puntos de golpe; puede romperse con una prueba de Fuerza CD 17.',
        100,
        10.00,
        TRUE,
        (SELECT id FROM categories WHERE name = 'Suministros de exploración')
    );

-- 5. Armas (Weapon)
WITH new_item AS (
    INSERT INTO items (name, description, price, weight, enable, category_id)
    VALUES (
        'Daga',
        'Hoja corta fácil de ocultar y equilibrada para lanzarse.',
        200,
        1.00,
        TRUE,
        (SELECT id FROM categories WHERE name = 'Armas cuerpo a cuerpo simples')
    )
    RETURNING id
)
INSERT INTO weapons (item_id, damage_dice, damage_type_id, properties)
SELECT id, '1d4', (SELECT id FROM damage_types WHERE name = 'Perforante'), 'Sutil, ligera, arrojadiza (20/60)'
FROM new_item;

WITH new_item AS (
    INSERT INTO items (name, description, price, weight, enable, category_id)
    VALUES (
        'Espada larga',
        'Espada versátil de hoja recta, estándar entre guerreros y paladines.',
        1500,
        3.00,
        TRUE,
        (SELECT id FROM categories WHERE name = 'Armas cuerpo a cuerpo marciales')
    )
    RETURNING id
)
INSERT INTO weapons (item_id, damage_dice, damage_type_id, properties)
SELECT id, '1d8', (SELECT id FROM damage_types WHERE name = 'Cortante'), 'Versátil (1d10)'
FROM new_item;

WITH new_item AS (
    INSERT INTO items (name, description, price, weight, enable, category_id)
    VALUES (
        'Arco largo',
        'Arco de gran alcance diseñado para combates a distancia.',
        5000,
        2.00,
        TRUE,
        (SELECT id FROM categories WHERE name = 'Armas a distancia marciales')
    )
    RETURNING id
)
INSERT INTO weapons (item_id, damage_dice, damage_type_id, properties)
SELECT id, '1d8', (SELECT id FROM damage_types WHERE name = 'Perforante'), 'Munición (150/600), pesada, a dos manos'
FROM new_item;

-- 6. Armaduras (Armor)
WITH new_item AS (
    INSERT INTO items (name, description, price, weight, enable, category_id)
    VALUES (
        'Armadura de cuero',
        'Peto y hombreras de cuero endurecido que permiten gran movilidad.',
        1000,
        10.00,
        TRUE,
        (SELECT id FROM categories WHERE name = 'Armadura ligera')
    )
    RETURNING id
)
INSERT INTO armors (item_id, armor_class, strength_requirement, stealth_disadvantage)
SELECT id, 11, NULL, FALSE
FROM new_item;

WITH new_item AS (
    INSERT INTO items (name, description, price, weight, enable, category_id)
    VALUES (
        'Cota de malla',
        'Anillos de metal entrelazados sobre una capa acolchada.',
        7500,
        55.00,
        TRUE,
        (SELECT id FROM categories WHERE name = 'Armadura pesada')
    )
    RETURNING id
)
INSERT INTO armors (item_id, armor_class, strength_requirement, stealth_disadvantage)
SELECT id, 16, 13, TRUE
FROM new_item;

-- 7. Opciones de viaje (TravelOption)
WITH new_item AS (
    INSERT INTO items (name, description, price, weight, enable, category_id)
    VALUES (
        'Caballo de monta',
        'Montura adiestrada para viajes largos por caminos y campo abierto.',
        7500,
        0.00,
        TRUE,
        (SELECT id FROM categories WHERE name = 'Monturas')
    )
    RETURNING id
)
INSERT INTO travel_options (item_id, speed, carrying_capacity)
SELECT id, '60 pies', 480
FROM new_item;

WITH new_item AS (
    INSERT INTO items (name, description, price, weight, enable, category_id)
    VALUES (
        'Carreta',
        'Vehículo ligero de dos ruedas para transporte de carga.',
        1500,
        200.00,
        TRUE,
        (SELECT id FROM categories WHERE name = 'Vehículos terrestres')
    )
    RETURNING id
)
INSERT INTO travel_options (item_id, speed, carrying_capacity)
SELECT id, 'Según animal de tiro', 400
FROM new_item;