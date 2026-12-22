-- Demo data. Runs on every start, but every INSERT is guarded by
-- "WHERE NOT EXISTS (SELECT 1 FROM app_user)", so it only does something on the FIRST start
-- (empty database). Users are inserted last on purpose.
-- Appointment dates are relative to the day of the first start, so the dashboard has data "today".
-- DEMO ONLY: admin/admin123 and staff/staff123. Change them before using this for real.

INSERT INTO service_type (name, description, price, duration_minutes, active)
SELECT v.name, v.description, v.price, v.duration_minutes, v.active
FROM (VALUES
    ('Bath', 'Shampoo, conditioner, drying and brushing', 60.00, 60, TRUE),
    ('Grooming', 'Hygienic or breed-standard haircut', 85.00, 90, TRUE),
    ('Bath & Grooming', 'Full package: bath plus haircut', 130.00, 120, TRUE),
    ('Vaccine', 'Annual vaccine applied by our vet', 95.00, 30, TRUE),
    ('Nail trimming', 'Nail cut and file', 25.00, 30, TRUE),
    ('Hydration treatment', 'Deep coat hydration (seasonal)', 70.00, 45, FALSE)
) AS v(name, description, price, duration_minutes, active)
WHERE NOT EXISTS (SELECT 1 FROM app_user);

INSERT INTO tutor (name, phone, email, address)
SELECT v.name, v.phone, v.email, v.address
FROM (VALUES
    ('Ana Souza', '(11) 98765-4321', 'ana.souza@example.com', 'Rua Augusta, 1200 - Consolação'),
    ('Bruno Lima', '(11) 97654-3210', 'bruno.lima@example.com', 'Av. Paulista, 900 - Bela Vista'),
    ('Carla Mendes', '(11) 96543-2109', 'carla.mendes@example.com', 'Rua Oscar Freire, 350 - Jardins'),
    ('Diego Rocha', '(11) 95432-1098', 'diego.rocha@example.com', 'Rua Vergueiro, 2100 - Vila Mariana'),
    ('Eduarda Alves', '(11) 94321-0987', 'eduarda.alves@example.com', NULL),
    ('Felipe Costa', '(11) 93210-9876', NULL, 'Rua Teodoro Sampaio, 700 - Pinheiros'),
    ('Gabriela Nunes', '(11) 92109-8765', 'gabriela.nunes@example.com', NULL),
    ('Henrique Dias', '(11) 91098-7654', 'henrique.dias@example.com', 'Av. Santo Amaro, 1500 - Brooklin'),
    ('Isabela Martins', '(11) 99887-6655', 'isabela.martins@example.com', NULL),
    ('João Pereira', '(11) 98776-5544', NULL, NULL),
    ('Karina Lopes', '(11) 97665-4433', 'karina.lopes@example.com', 'Rua Haddock Lobo, 400 - Cerqueira César'),
    ('Lucas Ferreira', '(11) 96554-3322', 'lucas.ferreira@example.com', NULL)
) AS v(name, phone, email, address)
WHERE NOT EXISTS (SELECT 1 FROM app_user);

INSERT INTO pet (name, species, breed, birth_date, weight_kg, tutor_id)
SELECT v.name, v.species, v.breed, CAST(v.birth_date AS DATE), v.weight_kg, t.id
FROM (VALUES
    ('Thor', 'DOG', 'Golden Retriever', '2020-03-14', 32.50, 'Ana Souza'),
    ('Luna', 'CAT', 'Siamese', '2021-07-02', 4.20, 'Ana Souza'),
    ('Mel', 'DOG', 'Shih Tzu', '2019-11-20', 6.80, 'Bruno Lima'),
    ('Bob', 'DOG', 'Beagle', '2022-01-09', 11.30, 'Carla Mendes'),
    ('Pipoca', 'RABBIT', 'Mini Lop', '2023-05-30', 1.60, 'Carla Mendes'),
    ('Nina', 'CAT', 'Persian', '2018-09-12', 3.90, 'Diego Rocha'),
    ('Kiwi', 'BIRD', 'Cockatiel', '2022-10-01', 0.10, 'Diego Rocha'),
    ('Max', 'DOG', 'Border Collie', '2021-02-17', 18.00, 'Henrique Dias')
) AS v(name, species, breed, birth_date, weight_kg, tutor_name)
JOIN tutor t ON t.name = v.tutor_name
WHERE NOT EXISTS (SELECT 1 FROM app_user);

-- minutes_from_today_midnight: 600 = today 10:00, -1440 = yesterday 00:00, 2010 = tomorrow 09:30
INSERT INTO appointment (pet_id, service_type_id, start_at, status, price, notes)
SELECT p.id, s.id, DATEADD('MINUTE', v.minutes_from_today_midnight, CAST(CURRENT_DATE AS TIMESTAMP)),
       v.status, s.price, v.notes
FROM (VALUES
    ('Thor', 'Bath', 540, 'DONE', NULL),
    ('Luna', 'Grooming', 630, 'SCHEDULED', 'Gets nervous with the dryer'),
    ('Mel', 'Vaccine', 840, 'SCHEDULED', NULL),
    ('Bob', 'Bath & Grooming', 960, 'SCHEDULED', NULL),
    ('Max', 'Nail trimming', 2010, 'SCHEDULED', NULL),
    ('Nina', 'Bath', 4380, 'SCHEDULED', NULL),
    ('Luna', 'Bath', -780, 'DONE', NULL),
    ('Bob', 'Bath', -6300, 'CANCELED', 'Tutor canceled by phone'),
    ('Mel', 'Bath', -28200, 'DONE', NULL),
    ('Thor', 'Bath & Grooming', -49860, 'DONE', NULL),
    ('Luna', 'Vaccine', -56730, 'DONE', NULL),
    ('Max', 'Bath', -57000, 'DONE', NULL),
    ('Bob', 'Grooming', -93000, 'DONE', NULL),
    ('Nina', 'Bath', -100110, 'DONE', NULL),
    ('Pipoca', 'Nail trimming', -101340, 'DONE', NULL),
    ('Thor', 'Vaccine', -136260, 'DONE', NULL),
    ('Mel', 'Grooming', -140460, 'DONE', NULL)
) AS v(pet_name, service_name, minutes_from_today_midnight, status, notes)
JOIN pet p ON p.name = v.pet_name
JOIN service_type s ON s.name = v.service_name
WHERE NOT EXISTS (SELECT 1 FROM app_user);

-- Passwords are BCrypt hashes of the demo passwords (admin123 / staff123)
INSERT INTO app_user (username, password, role, enabled)
SELECT v.username, v.password, v.role, TRUE
FROM (VALUES
    ('admin', '$2a$10$XVNUiNCxF..tslQpDCbE6Oa01CJjWRYBeCL11i6H/7xuQsmIAgJV2', 'ADMIN'),
    ('staff', '$2a$10$ls1bmMihogALduD63EykluhgIilIf6zvxVdi5cvjDFsVq2cQIuBGC', 'STAFF')
) AS v(username, password, role)
WHERE NOT EXISTS (SELECT 1 FROM app_user);
