-- Digital Printing Order and Costing System
CREATE DATABASE IF NOT EXISTS printing_db CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE printing_db;

CREATE TABLE users (
    id INT(11) AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    role VARCHAR(10) NOT NULL DEFAULT 'STAFF',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    is_archived TINYINT(4) NOT NULL DEFAULT 0
) ENGINE=InnoDB;

CREATE TABLE customers (
    id INT(11) AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    contact_number VARCHAR(20),
    is_archived TINYINT(4) NOT NULL DEFAULT 0
) ENGINE=InnoDB;

CREATE TABLE services (
    id INT(11) AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    base_price DECIMAL(10,2) NOT NULL,
    base_cost DECIMAL(10,2) NOT NULL,
    is_archived TINYINT(4) NOT NULL DEFAULT 0
) ENGINE=InnoDB;

CREATE TABLE service_options (
    id INT(11) AUTO_INCREMENT PRIMARY KEY,
    service_id INT(11) NOT NULL,
    option_type VARCHAR(20) NOT NULL,   -- SIZE, MATERIAL, PRINT_TYPE
    name VARCHAR(50) NOT NULL,
    add_price DECIMAL(10,2) NOT NULL DEFAULT 0,
    add_cost DECIMAL(10,2) NOT NULL DEFAULT 0,
    is_archived TINYINT(4) NOT NULL DEFAULT 0,
    FOREIGN KEY (service_id) REFERENCES services(id)
) ENGINE=InnoDB;

CREATE TABLE orders (
    id INT(11) AUTO_INCREMENT PRIMARY KEY,
    customer_id INT(11) NOT NULL,
    user_id INT(11) NOT NULL,
    service_id INT(11) NOT NULL,
    size_option_id INT(11) NOT NULL,
    material_option_id INT(11) NOT NULL,
    print_option_id INT(11) NOT NULL,
    quantity INT(11) NOT NULL,
    unit_price DECIMAL(10,2) NOT NULL,
    unit_cost DECIMAL(10,2) NOT NULL,
    total_amount DECIMAL(10,2) NOT NULL,
    status VARCHAR(10) NOT NULL DEFAULT 'PENDING',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    is_archived TINYINT(4) NOT NULL DEFAULT 0,
    FOREIGN KEY (customer_id) REFERENCES customers(id),
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (service_id) REFERENCES services(id),
    FOREIGN KEY (size_option_id) REFERENCES service_options(id),
    FOREIGN KEY (material_option_id) REFERENCES service_options(id),
    FOREIGN KEY (print_option_id) REFERENCES service_options(id)
) ENGINE=InnoDB;

CREATE TABLE payments (
    id INT(11) AUTO_INCREMENT PRIMARY KEY,
    order_id INT(11) NOT NULL,
    user_id INT(11) NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    paid_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (order_id) REFERENCES orders(id),
    FOREIGN KEY (user_id) REFERENCES users(id)
) ENGINE=InnoDB;

-- Sample data (replace with your real prices)
INSERT INTO services (id, name, base_price, base_cost) VALUES
(1, 'T-Shirt', 150.00, 100.00),
(2, 'Mug', 150.00, 90.00),
(3, 'Sticker', 3.00, 1.50);

INSERT INTO service_options (service_id, option_type, name, add_price, add_cost) VALUES
(1, 'SIZE', 'Large', 0, 0),
(1, 'MATERIAL', 'Cotton', 0, 0),
(1, 'PRINT_TYPE', 'DTF', 50.00, 30.00),
(2, 'SIZE', '11oz', 0, 0),
(2, 'MATERIAL', 'Ceramic', 0, 0),
(2, 'PRINT_TYPE', 'Sublimation', 0, 0),
(3, 'SIZE', '2x2 in', 0, 0),
(3, 'MATERIAL', 'Vinyl', 0, 0),
(3, 'PRINT_TYPE', 'Print and Cut', 0, 0);
