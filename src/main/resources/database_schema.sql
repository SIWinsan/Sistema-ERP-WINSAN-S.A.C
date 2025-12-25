-- Script de inicialización de la base de datos WINSAN
-- Sistema de Gestión Integral para Soluciones Industriales WINSAN S.A.C.

-- Crear base de datos
CREATE DATABASE IF NOT EXISTS winsan_db 
CHARACTER SET utf8mb4 
COLLATE utf8mb4_unicode_ci;

USE winsan_db;

-- Tabla de Trabajadores
CREATE TABLE IF NOT EXISTS Trabajador (
    id_trabajador INT AUTO_INCREMENT PRIMARY KEY,
    dni VARCHAR(8) NOT NULL UNIQUE,
    nombres VARCHAR(100) NOT NULL,
    apellidos VARCHAR(100) NOT NULL,
    cargo ENUM('Mecánico', 'Soldador', 'Pintor', 'Operario', 'Ayudante') NOT NULL,
    fecha_contratacion DATE NOT NULL,
    estado ENUM('Activo', 'Inactivo') DEFAULT 'Activo',
    sueldo_base DECIMAL(8,2) NOT NULL,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_dni (dni),
    INDEX idx_estado (estado),
    INDEX idx_cargo (cargo)
);

-- Tabla de EPP (Equipos de Protección Personal)
CREATE TABLE IF NOT EXISTS EPP (
    id_epp INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    descripcion TEXT,
    stock_total INT NOT NULL DEFAULT 0,
    stock_disponible INT NOT NULL DEFAULT 0,
    stock_entregado INT NOT NULL DEFAULT 0,
    unidad_medida VARCHAR(20) DEFAULT 'Unidad',
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_nombre (nombre),
    INDEX idx_stock_disponible (stock_disponible)
);

-- Tabla de Asignación de EPP
CREATE TABLE IF NOT EXISTS AsignacionEPP (
    id_asignacion INT AUTO_INCREMENT PRIMARY KEY,
    id_trabajador INT NOT NULL,
    id_epp INT NOT NULL,
    tipo_operacion ENUM('Entrega', 'Cambio', 'Devolución') NOT NULL,
    cantidad INT NOT NULL,
    fecha_entrega DATE NOT NULL,
    observaciones TEXT,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_trabajador) REFERENCES Trabajador(id_trabajador) ON DELETE CASCADE,
    FOREIGN KEY (id_epp) REFERENCES EPP(id_epp) ON DELETE CASCADE,
    INDEX idx_trabajador (id_trabajador),
    INDEX idx_epp (id_epp),
    INDEX idx_fecha_entrega (fecha_entrega)
);

-- Tabla de Asistencia
CREATE TABLE IF NOT EXISTS Asistencia (
    id_asistencia INT AUTO_INCREMENT PRIMARY KEY,
    id_trabajador INT NOT NULL,
    fecha DATE NOT NULL,
    hora_ingreso TIME NOT NULL,
    hora_salida TIME,
    lugar_trabajo ENUM('Taller', 'Backus') NOT NULL,
    detalle_labor TEXT,
    horas_trabajadas DECIMAL(4,2),
    horas_extras_25 DECIMAL(4,2) DEFAULT 0,
    horas_extras_35 DECIMAL(4,2) DEFAULT 0,
    es_feriado_domingo BOOLEAN DEFAULT FALSE,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (id_trabajador) REFERENCES Trabajador(id_trabajador) ON DELETE CASCADE,
    UNIQUE KEY unique_trabajador_fecha (id_trabajador, fecha),
    INDEX idx_fecha (fecha),
    INDEX idx_trabajador_fecha (id_trabajador, fecha)
);

-- Tabla de Pagos
CREATE TABLE IF NOT EXISTS Pago (
    id_pago INT AUTO_INCREMENT PRIMARY KEY,
    id_trabajador INT NOT NULL,
    periodo VARCHAR(7) NOT NULL, -- MM/YYYY
    fecha_pago DATE NOT NULL,
    sueldo_neto DECIMAL(10,2) NOT NULL DEFAULT 0,
    adelantos DECIMAL(10,2) NOT NULL DEFAULT 0,
    prestamos DECIMAL(10,2) NOT NULL DEFAULT 0,
    descuentos DECIMAL(10,2) NOT NULL DEFAULT 0,
    bonos DECIMAL(10,2) NOT NULL DEFAULT 0,
    cts DECIMAL(10,2) NOT NULL DEFAULT 0,
    gratificaciones DECIMAL(10,2) NOT NULL DEFAULT 0,
    vacaciones DECIMAL(10,2) NOT NULL DEFAULT 0,
    liquidacion DECIMAL(10,2) NOT NULL DEFAULT 0,
    observaciones TEXT,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_trabajador) REFERENCES Trabajador(id_trabajador) ON DELETE CASCADE,
    UNIQUE KEY unique_trabajador_periodo (id_trabajador, periodo),
    INDEX idx_periodo (periodo),
    INDEX idx_fecha_pago (fecha_pago)
);

-- Tabla de Adelantos
CREATE TABLE IF NOT EXISTS Adelanto (
    id_adelanto INT AUTO_INCREMENT PRIMARY KEY,
    id_trabajador INT NOT NULL,
    fecha_adelanto DATE NOT NULL,
    monto DECIMAL(8,2) NOT NULL,
    periodo_descuento VARCHAR(7) NOT NULL, -- MM/YYYY
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_trabajador) REFERENCES Trabajador(id_trabajador) ON DELETE CASCADE,
    INDEX idx_trabajador (id_trabajador),
    INDEX idx_fecha_adelanto (fecha_adelanto),
    INDEX idx_periodo_descuento (periodo_descuento)
);

-- Tabla de Préstamos
CREATE TABLE IF NOT EXISTS Prestamo (
    id_prestamo INT AUTO_INCREMENT PRIMARY KEY,
    id_trabajador INT NOT NULL,
    fecha_prestamo DATE NOT NULL,
    monto_total DECIMAL(10,2) NOT NULL,
    monto_pagado DECIMAL(10,2) NOT NULL DEFAULT 0,
    cuotas INT NOT NULL,
    cuotas_pagadas INT NOT NULL DEFAULT 0,
    estado ENUM('Pendiente', 'Pagado') DEFAULT 'Pendiente',
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (id_trabajador) REFERENCES Trabajador(id_trabajador) ON DELETE CASCADE,
    INDEX idx_trabajador (id_trabajador),
    INDEX idx_estado (estado),
    INDEX idx_fecha_prestamo (fecha_prestamo)
);

-- Tabla de Alimentación
CREATE TABLE IF NOT EXISTS Alimentacion (
    id_alimentacion INT AUTO_INCREMENT PRIMARY KEY,
    id_trabajador INT NOT NULL,
    fecha DATE NOT NULL,
    desayuno BOOLEAN DEFAULT FALSE,
    almuerzo BOOLEAN DEFAULT FALSE,
    cena BOOLEAN DEFAULT FALSE,
    proveedor_habitual BOOLEAN DEFAULT TRUE,
    observaciones TEXT,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_trabajador) REFERENCES Trabajador(id_trabajador) ON DELETE CASCADE,
    UNIQUE KEY unique_trabajador_fecha_alimentacion (id_trabajador, fecha),
    INDEX idx_fecha_alimentacion (fecha)
);

-- Tabla de Exámenes Médicos Ocupacionales (EMO)
CREATE TABLE IF NOT EXISTS EMO (
    id_emo INT AUTO_INCREMENT PRIMARY KEY,
    id_trabajador INT NOT NULL,
    fecha_examen DATE NOT NULL,
    fecha_vencimiento DATE NOT NULL,
    estado ENUM('Apto', 'No Apto', 'Con Restricción') NOT NULL,
    restricciones TEXT,
    observaciones TEXT,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_trabajador) REFERENCES Trabajador(id_trabajador) ON DELETE CASCADE,
    INDEX idx_trabajador_emo (id_trabajador),
    INDEX idx_fecha_vencimiento (fecha_vencimiento)
);

-- Tabla de Antecedentes
CREATE TABLE IF NOT EXISTS Antecedente (
    id_antecedente INT AUTO_INCREMENT PRIMARY KEY,
    id_trabajador INT NOT NULL,
    tipo ENUM('Policial', 'Penal', 'Judicial') NOT NULL,
    fecha_emision DATE NOT NULL,
    fecha_vencimiento DATE NOT NULL,
    numero_documento VARCHAR(50),
    observaciones TEXT,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_trabajador) REFERENCES Trabajador(id_trabajador) ON DELETE CASCADE,
    INDEX idx_trabajador_antecedente (id_trabajador),
    INDEX idx_tipo (tipo),
    INDEX idx_fecha_vencimiento_antecedente (fecha_vencimiento)
);

-- Tabla de Seguros
CREATE TABLE IF NOT EXISTS Seguro (
    id_seguro INT AUTO_INCREMENT PRIMARY KEY,
    id_trabajador INT NOT NULL,
    tipo ENUM('SCTR Pensión', 'SCTR Salud', 'Vida Ley') NOT NULL,
    fecha_inclusion DATE NOT NULL,
    fecha_retiro DATE,
    estado ENUM('Incluido', 'Retirado') DEFAULT 'Incluido',
    beneficiarios TEXT, -- Para Seguro Vida Ley
    observaciones TEXT,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (id_trabajador) REFERENCES Trabajador(id_trabajador) ON DELETE CASCADE,
    INDEX idx_trabajador_seguro (id_trabajador),
    INDEX idx_tipo_seguro (tipo),
    INDEX idx_estado_seguro (estado)
);

-- Insertar datos iniciales de EPP por cargo
INSERT INTO EPP (nombre, descripcion, stock_total, stock_disponible, unidad_medida) VALUES
-- EPP para Mecánicos
('Casco de Seguridad', 'Casco de protección industrial', 50, 50, 'Unidad'),
('Guantes de Mecánico', 'Guantes resistentes para trabajo mecánico', 100, 100, 'Par'),
('Lentes de Seguridad', 'Lentes de protección transparentes', 80, 80, 'Unidad'),
('Zapatos de Seguridad', 'Zapatos con punta de acero', 60, 60, 'Par'),
('Overol', 'Overol de trabajo industrial', 40, 40, 'Unidad'),

-- EPP para Soldadores
('Careta de Soldar', 'Careta con filtro para soldadura', 25, 25, 'Unidad'),
('Guantes de Soldador', 'Guantes resistentes al calor', 50, 50, 'Par'),
('Mandil de Cuero', 'Mandil de protección para soldadura', 30, 30, 'Unidad'),
('Respirador', 'Respirador para humos de soldadura', 35, 35, 'Unidad'),

-- EPP para Pintores
('Mascarilla para Pintura', 'Mascarilla con filtros para vapores', 40, 40, 'Unidad'),
('Guantes de Nitrilo', 'Guantes resistentes a químicos', 200, 200, 'Par'),
('Tyvek', 'Traje desechable para pintura', 100, 100, 'Unidad'),

-- EPP General
('Tapones Auditivos', 'Protección auditiva', 500, 500, 'Par'),
('Arnés de Seguridad', 'Arnés para trabajo en altura', 20, 20, 'Unidad'),
('Chaleco Reflectivo', 'Chaleco de alta visibilidad', 60, 60, 'Unidad');

-- Insertar trabajadores de ejemplo
INSERT INTO Trabajador (dni, nombres, apellidos, cargo, fecha_contratacion, sueldo_base) VALUES
('12345678', 'Juan Carlos', 'Pérez García', 'Mecánico', '2023-01-15', 80.00),
('87654321', 'María Elena', 'Rodríguez López', 'Soldador', '2023-02-20', 85.00),
('11223344', 'Pedro Antonio', 'Martínez Silva', 'Pintor', '2023-03-10', 75.00),
('44332211', 'Ana Lucía', 'González Torres', 'Operario', '2023-04-05', 70.00),
('55667788', 'Carlos Miguel', 'Hernández Ruiz', 'Ayudante', '2023-05-12', 65.00);

-- Crear usuario para la aplicación
CREATE USER IF NOT EXISTS 'winsan_user'@'localhost' IDENTIFIED BY 'winsan_pass';
GRANT ALL PRIVILEGES ON winsan_db.* TO 'winsan_user'@'localhost';
FLUSH PRIVILEGES;

-- Crear vistas útiles para reportes
CREATE VIEW vista_trabajadores_activos AS
SELECT 
    t.id_trabajador,
    t.dni,
    CONCAT(t.nombres, ' ', t.apellidos) AS nombre_completo,
    t.cargo,
    t.fecha_contratacion,
    t.sueldo_base,
    DATEDIFF(CURDATE(), t.fecha_contratacion) AS dias_antiguedad
FROM Trabajador t
WHERE t.estado = 'Activo';

CREATE VIEW vista_stock_epp AS
SELECT 
    e.id_epp,
    e.nombre,
    e.stock_total,
    e.stock_disponible,
    e.stock_entregado,
    ROUND((e.stock_disponible / e.stock_total) * 100, 2) AS porcentaje_disponible,
    CASE 
        WHEN (e.stock_disponible / e.stock_total) * 100 < 5 THEN 'CRÍTICO'
        WHEN (e.stock_disponible / e.stock_total) * 100 < 20 THEN 'BAJO'
        ELSE 'NORMAL'
    END AS estado_stock
FROM EPP e
WHERE e.stock_total > 0;

CREATE VIEW vista_asistencia_mensual AS
SELECT 
    t.id_trabajador,
    CONCAT(t.nombres, ' ', t.apellidos) AS nombre_completo,
    t.cargo,
    DATE_FORMAT(a.fecha, '%Y-%m') AS periodo,
    COUNT(*) AS dias_trabajados,
    SUM(a.horas_trabajadas) AS total_horas_trabajadas,
    SUM(a.horas_extras_25 + a.horas_extras_35) AS total_horas_extras
FROM Trabajador t
JOIN Asistencia a ON t.id_trabajador = a.id_trabajador
WHERE t.estado = 'Activo'
GROUP BY t.id_trabajador, DATE_FORMAT(a.fecha, '%Y-%m');

-- Procedimientos almacenados útiles
DELIMITER //

CREATE PROCEDURE sp_calcular_pago_mensual(
    IN p_id_trabajador INT,
    IN p_periodo VARCHAR(7)
)
BEGIN
    DECLARE v_sueldo_base DECIMAL(8,2);
    DECLARE v_dias_trabajados INT;
    DECLARE v_horas_extras_25 DECIMAL(8,2);
    DECLARE v_horas_extras_35 DECIMAL(8,2);
    DECLARE v_sueldo_bruto DECIMAL(10,2);
    
    -- Obtener sueldo base
    SELECT sueldo_base INTO v_sueldo_base
    FROM Trabajador 
    WHERE id_trabajador = p_id_trabajador;
    
    -- Calcular días trabajados en el período
    SELECT COUNT(*) INTO v_dias_trabajados
    FROM Asistencia 
    WHERE id_trabajador = p_id_trabajador 
    AND DATE_FORMAT(fecha, '%m/%Y') = p_periodo;
    
    -- Calcular horas extras
    SELECT 
        COALESCE(SUM(horas_extras_25), 0),
        COALESCE(SUM(horas_extras_35), 0)
    INTO v_horas_extras_25, v_horas_extras_35
    FROM Asistencia 
    WHERE id_trabajador = p_id_trabajador 
    AND DATE_FORMAT(fecha, '%m/%Y') = p_periodo;
    
    -- Calcular sueldo bruto
    SET v_sueldo_bruto = (v_sueldo_base * v_dias_trabajados) + 
                        (v_sueldo_base * v_horas_extras_25 * 0.25) +
                        (v_sueldo_base * v_horas_extras_35 * 0.35);
    
    SELECT 
        p_id_trabajador as id_trabajador,
        p_periodo as periodo,
        v_dias_trabajados as dias_trabajados,
        v_horas_extras_25 as horas_extras_25,
        v_horas_extras_35 as horas_extras_35,
        v_sueldo_bruto as sueldo_bruto;
END //

DELIMITER ;

-- Triggers para mantener consistencia en stock de EPP
DELIMITER //

CREATE TRIGGER tr_asignacion_epp_after_insert
AFTER INSERT ON AsignacionEPP
FOR EACH ROW
BEGIN
    IF NEW.tipo_operacion IN ('Entrega', 'Cambio') THEN
        UPDATE EPP 
        SET stock_disponible = stock_disponible - NEW.cantidad,
            stock_entregado = stock_entregado + NEW.cantidad
        WHERE id_epp = NEW.id_epp;
    ELSEIF NEW.tipo_operacion = 'Devolución' THEN
        UPDATE EPP 
        SET stock_disponible = stock_disponible + NEW.cantidad,
            stock_entregado = stock_entregado - NEW.cantidad
        WHERE id_epp = NEW.id_epp;
    END IF;
END //

DELIMITER ;

-- Índices adicionales para optimización
CREATE INDEX idx_asistencia_periodo ON Asistencia (DATE_FORMAT(fecha, '%Y-%m'));
CREATE INDEX idx_pago_periodo ON Pago (periodo);
CREATE INDEX idx_trabajador_estado ON Trabajador (estado);

-- Comentarios en las tablas
ALTER TABLE Trabajador COMMENT = 'Tabla principal de trabajadores de la empresa';
ALTER TABLE EPP COMMENT = 'Catálogo de Equipos de Protección Personal';
ALTER TABLE AsignacionEPP COMMENT = 'Registro de entrega, cambio y devolución de EPP';
ALTER TABLE Asistencia COMMENT = 'Control de asistencia y horas trabajadas';
ALTER TABLE Pago COMMENT = 'Registro de pagos y remuneraciones';
ALTER TABLE Adelanto COMMENT = 'Adelantos de quincena otorgados';
ALTER TABLE Prestamo COMMENT = 'Préstamos a trabajadores';
ALTER TABLE Alimentacion COMMENT = 'Control de alimentación diaria';
ALTER TABLE EMO COMMENT = 'Exámenes Médicos Ocupacionales';
ALTER TABLE Antecedente COMMENT = 'Antecedentes policiales, penales y judiciales';
ALTER TABLE Seguro COMMENT = 'Seguros SCTR y Vida Ley';

