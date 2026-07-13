-- Sample seed data. All demo users share the password: Password123
-- (BCrypt hash below corresponds to that plaintext password)

INSERT INTO users (username, email, password, full_name, role, enabled, created_date)
SELECT * FROM (SELECT 'admin' AS username, 'admin@svbec.edu' AS email,
    '$2b$10$38UWMfT9E/AteDpCOv2fOe9w8sPvNTZ4B9Hhc4wd3BSsxvAIW4yl.' AS password,
    'System Administrator' AS full_name, 'ADMIN' AS role, true AS enabled, NOW() AS created_date) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'admin');

INSERT INTO users (username, email, password, full_name, role, enabled, created_date)
SELECT * FROM (SELECT 'auditor1' AS username, 'auditor1@svbec.edu' AS email,
    '$2b$10$38UWMfT9E/AteDpCOv2fOe9w8sPvNTZ4B9Hhc4wd3BSsxvAIW4yl.' AS password,
    'Priya Auditor' AS full_name, 'AUDITOR' AS role, true AS enabled, NOW() AS created_date) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'auditor1');

INSERT INTO users (username, email, password, full_name, role, enabled, created_date)
SELECT * FROM (SELECT 'tech1' AS username, 'tech1@svbec.edu' AS email,
    '$2b$10$38UWMfT9E/AteDpCOv2fOe9w8sPvNTZ4B9Hhc4wd3BSsxvAIW4yl.' AS password,
    'Harini Technician' AS full_name, 'TECHNICIAN' AS role, true AS enabled, NOW() AS created_date) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'tech1');

INSERT INTO devices (serial_number, device_type, manufacturer, model, capacity_gb, location, asset_owner, status, registered_by, created_date)
SELECT * FROM (SELECT 'SN-SSD-0001' AS serial_number, 'SSD' AS device_type, 'Samsung' AS manufacturer,
    '870 EVO' AS model, 1000.0 AS capacity_gb, 'Karur Campus - Lab 3' AS location, 'IT Department' AS asset_owner,
    'REGISTERED' AS status, (SELECT id FROM users WHERE username = 'tech1') AS registered_by, NOW() AS created_date) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM devices WHERE serial_number = 'SN-SSD-0001');

INSERT INTO devices (serial_number, device_type, manufacturer, model, capacity_gb, location, asset_owner, status, registered_by, created_date)
SELECT * FROM (SELECT 'SN-HDD-0002' AS serial_number, 'HDD' AS device_type, 'Seagate' AS manufacturer,
    'Barracuda' AS model, 2000.0 AS capacity_gb, 'Karur Campus - Server Room' AS location, 'Admin Office' AS asset_owner,
    'REGISTERED' AS status, (SELECT id FROM users WHERE username = 'tech1') AS registered_by, NOW() AS created_date) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM devices WHERE serial_number = 'SN-HDD-0002');

INSERT INTO devices (serial_number, device_type, manufacturer, model, capacity_gb, location, asset_owner, status, registered_by, created_date)
SELECT * FROM (SELECT 'SN-LAP-0003' AS serial_number, 'LAPTOP' AS device_type, 'Dell' AS manufacturer,
    'Latitude 5420' AS model, 512.0 AS capacity_gb, 'Karur Campus - Faculty Room' AS location, 'Faculty' AS asset_owner,
    'REGISTERED' AS status, (SELECT id FROM users WHERE username = 'tech1') AS registered_by, NOW() AS created_date) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM devices WHERE serial_number = 'SN-LAP-0003');
