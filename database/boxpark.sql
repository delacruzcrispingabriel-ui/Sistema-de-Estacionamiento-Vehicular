-- BoxPark · MySQL 8.4 · esquema y datos universitarios de demostración.
-- Ejecutar con una cuenta que pueda crear bases y tablas.
-- La cuenta MySQL de la aplicación se configura por separado.
CREATE DATABASE IF NOT EXISTS boxpark CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE boxpark;

CREATE TABLE IF NOT EXISTS employees (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(32) NOT NULL UNIQUE,
    display_name VARCHAR(90) NOT NULL,
    password_hash VARCHAR(180) NOT NULL,
    role ENUM('ADMIN','OPERATOR') NOT NULL DEFAULT 'OPERATOR',
    enabled BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS rates (
    vehicle_type VARCHAR(20) PRIMARY KEY,
    hourly DECIMAL(8,2) NOT NULL CHECK (hourly > 0)
);

CREATE TABLE IF NOT EXISTS vehicles (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    plate VARCHAR(12) NOT NULL UNIQUE,
    vehicle_type VARCHAR(20) NOT NULL,
    make VARCHAR(50) NOT NULL,
    model VARCHAR(50) NOT NULL,
    color VARCHAR(40) NOT NULL,
    notes VARCHAR(250) NOT NULL DEFAULT '',
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    FOREIGN KEY (vehicle_type) REFERENCES rates(vehicle_type)
);

CREATE TABLE IF NOT EXISTS spots (
    code VARCHAR(8) PRIMARY KEY,
    size ENUM('MOTO','REGULAR','AMPLIA') NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS stays (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    vehicle_id BIGINT NOT NULL,
    plate VARCHAR(12) NOT NULL,
    vehicle_type VARCHAR(20) NOT NULL,
    spot_code VARCHAR(8) NOT NULL,
    entered_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    exited_at DATETIME(6),
    hourly DECIMAL(8,2) NOT NULL CHECK (hourly > 0),
    entered_by BIGINT NOT NULL,
    active_vehicle BIGINT GENERATED ALWAYS AS (IF(exited_at IS NULL, vehicle_id, NULL)) STORED UNIQUE,
    active_spot VARCHAR(8) GENERATED ALWAYS AS (IF(exited_at IS NULL, spot_code, NULL)) STORED UNIQUE,
    FOREIGN KEY (vehicle_id) REFERENCES vehicles(id),
    FOREIGN KEY (spot_code) REFERENCES spots(code),
    FOREIGN KEY (entered_by) REFERENCES employees(id),
    INDEX idx_stays_entered (entered_at),
    CHECK (exited_at IS NULL OR exited_at >= entered_at)
);

CREATE TABLE IF NOT EXISTS payments (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    stay_id BIGINT NOT NULL UNIQUE,
    total DECIMAL(10,2) NOT NULL CHECK (total >= 0),
    tendered DECIMAL(10,2) NOT NULL,
    method ENUM('Efectivo','Yape','Plin','Tarjeta') NOT NULL,
    paid_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    paid_by BIGINT NOT NULL,
    FOREIGN KEY (stay_id) REFERENCES stays(id),
    FOREIGN KEY (paid_by) REFERENCES employees(id),
    INDEX idx_payments_paid (paid_at),
    CHECK (tendered >= total)
);

CREATE TABLE IF NOT EXISTS shifts (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    employee_id BIGINT NOT NULL,
    started_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    ended_at DATETIME(6),
    active_employee BIGINT GENERATED ALWAYS AS (IF(ended_at IS NULL, employee_id, NULL)) STORED UNIQUE,
    FOREIGN KEY (employee_id) REFERENCES employees(id),
    CHECK (ended_at IS NULL OR ended_at >= started_at)
);

INSERT INTO rates (vehicle_type,hourly) VALUES
('Moto',1.00),('Auto',1.00),('Taxi',1.00),('Miniván',1.00),('Camioneta',1.00)
ON DUPLICATE KEY UPDATE vehicle_type=rates.vehicle_type;

INSERT INTO spots (code,size,enabled) VALUES
('A-01','MOTO',TRUE),('A-02','MOTO',TRUE),('A-03','MOTO',TRUE),
('A-04','REGULAR',TRUE),('A-05','REGULAR',TRUE),('A-06','REGULAR',TRUE),
('B-01','REGULAR',TRUE),('B-02','REGULAR',TRUE),('B-03','REGULAR',TRUE),
('B-04','REGULAR',TRUE),('B-05','REGULAR',TRUE),('B-06','REGULAR',TRUE),
('C-01','REGULAR',TRUE),('C-02','REGULAR',TRUE),('C-03','REGULAR',TRUE),
('C-04','REGULAR',TRUE),('C-05','AMPLIA',TRUE),('C-06','AMPLIA',TRUE),
('D-01','REGULAR',TRUE),('D-02','REGULAR',TRUE),('D-03','AMPLIA',TRUE),
('D-04','AMPLIA',TRUE),('D-05','AMPLIA',TRUE),('D-06','AMPLIA',FALSE)
ON DUPLICATE KEY UPDATE code=spots.code;

INSERT INTO vehicles (plate,vehicle_type,make,model,color,notes) VALUES
('ABC-123','Auto','Toyota','Corolla','Gris','Vehículo de demostración'),
('TAX-204','Taxi','Kia','Soluto','Blanco','Vehículo de demostración'),
('MOT-315','Moto','Honda','CB125F','Negro','Vehículo de demostración'),
('VAN-409','Miniván','Hyundai','Staria','Plata','Vehículo de demostración')
ON DUPLICATE KEY UPDATE plate=vehicles.plate;

-- Cuentas web de demostración. Cambiar las contraseñas al reutilizar la base.
INSERT INTO employees (username,display_name,password_hash,role) VALUES ('admin','Alex Morales','79ddbd07931c1a316b1ba6cc961b9ec1:c630a53ce1b6091d976f6ba199c77a20de09a75d8a2fdad382f6d11584edd286','ADMIN') ON DUPLICATE KEY UPDATE username=employees.username;
INSERT INTO employees (username,display_name,password_hash,role) VALUES ('operador','Valeria Rojas','e60e4f0ff8c9cbb55681ac4cc934707f:3c5bdc3711dddd3311305ad6cac139d56fd9d13c1c3402ad8e8ef200c52ca219','OPERATOR') ON DUPLICATE KEY UPDATE username=employees.username;

-- Personal adicional de demostración. La contraseña inicial es Turno!2026.
INSERT INTO employees (username,display_name,password_hash,role) VALUES
('lucia.paredes','Lucía Paredes','d8f3d5bfc34cb3066ac1504edfddaa9f:91c9744a979b9d4d38a1c23d827ef4819211b6494acf572e5c70418da1b32e56','OPERATOR'),
('mateo.salas','Mateo Salas','75a2ca57a80cce9616c3f0d341050f12:3d7fc4bc20336b8fae6cc6d101ffb99212ba16b5dd37f94156d48ae2733b6831','OPERATOR'),
('camila.torres','Camila Torres','d80ff41f7cbcd562f9c2314a84abfeb5:211a316f3fc4720e10cc4ccb63e3e72afb621f8640cd18324df37541709688f6','OPERATOR'),
('diego.ramirez','Diego Ramírez','230ae9b8a4a5619102237b748eed07b9:ad40c50c6b455bb1c7e173b8b6e55cbde9bbaacd5450398edaf32ecf5c77e054','OPERATOR'),
('sofia.medina','Sofía Medina','62d7226b70cafd2c4c6a489a246f5095:f5be945cbf0e9cfa9d3fb35c515bb94929aaf252015fd3f5771fac2ae3e29e41','OPERATOR'),
('andres.vega','Andrés Vega','5557e042ee7de4fa012502ecd744d1c9:5ee73cf774a97db10e47b3aabb730954a11314173ec604e88948e9b6d47d92dd','OPERATOR')
ON DUPLICATE KEY UPDATE username=employees.username;
