-- Table des utilisateurs
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    first_name VARCHAR(50),
    last_name VARCHAR(50),
    enabled BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Table des rôles
CREATE TABLE roles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(255)
);

-- Table de liaison users-roles
CREATE TABLE user_roles (
    user_id BIGINT,
    role_id BIGINT,
    PRIMARY KEY (user_id, role_id),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE
);

-- Table des devises
CREATE TABLE currencies (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(3) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    symbol VARCHAR(10),
    exchange_rate DECIMAL(15,6) DEFAULT 1.0,
    is_base_currency BOOLEAN DEFAULT FALSE,
    active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Table des pays
CREATE TABLE countries (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(3) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    currency_id BIGINT,
    active BOOLEAN DEFAULT TRUE,
    FOREIGN KEY (currency_id) REFERENCES currencies(id)
);

-- Table des unités de mesure
CREATE TABLE units (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(10) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(255),
    active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Table des catégories de produits
CREATE TABLE categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(20) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    parent_id BIGINT NULL,
    active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (parent_id) REFERENCES categories(id)
);

-- Table des produits
CREATE TABLE products (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    category_id BIGINT,
    unit_id BIGINT,
    purchase_price DECIMAL(15,2),
    sale_price DECIMAL(15,2),
    current_stock DECIMAL(15,3) DEFAULT 0,
    min_stock DECIMAL(15,3) DEFAULT 0,
    max_stock DECIMAL(15,3) DEFAULT 0,
    active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (category_id) REFERENCES categories(id),
    FOREIGN KEY (unit_id) REFERENCES units(id)
);

-- Table des fournisseurs
CREATE TABLE suppliers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL,
    contact_email VARCHAR(100),
    contact_phone VARCHAR(20),
    address TEXT,
    country_id BIGINT,
    active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (country_id) REFERENCES countries(id)
);

-- Table des clients
CREATE TABLE clients (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL,
    contact_email VARCHAR(100),
    contact_phone VARCHAR(20),
    address TEXT,
    country_id BIGINT,
    active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (country_id) REFERENCES countries(id)
);

-- Données initiales pour les rôles
INSERT INTO roles (name, description) VALUES 
('ROLE_ADMIN', 'Administrateur système'),
('ROLE_USER', 'Utilisateur standard'),
('ROLE_MANAGER', 'Gestionnaire');

-- Données initiales pour les devises
INSERT INTO currencies (code, name, symbol, is_base_currency) VALUES 
('EUR', 'Euro', '€', TRUE),
('USD', 'US Dollar', '$', FALSE),
('GBP', 'British Pound', '£', FALSE),
('JPY', 'Japanese Yen', '¥', FALSE),
('MAD', 'Moroccan Dirham', 'DH', FALSE);

-- Données initiales pour les pays
INSERT INTO countries (code, name, currency_id) VALUES 
('FR', 'France', 1),
('US', 'United States', 2),
('GB', 'United Kingdom', 3),
('JP', 'Japan', 4),
('MA', 'Morocco', 5);

-- Données initiales pour les unités de mesure
INSERT INTO units (code, name, description) VALUES 
('PCE', 'Pièce', 'Unité par pièce'),
('KG', 'Kilogramme', 'Unité de poids'),
('M', 'Mètre', 'Unité de longueur'),
('L', 'Litre', 'Unité de volume'),
('M2', 'Mètre carré', 'Unité de surface');

-- Données initiales pour les catégories
INSERT INTO categories (code, name, description) VALUES 
('IT', 'Informatique', 'Produits informatiques et électroniques'),
('OFFICE', 'Bureau', 'Fournitures de bureau'),
('RAW', 'Matières premières', 'Matières premières pour production');

-- Données initiales pour les utilisateurs (mot de passe: "password" crypté)
INSERT INTO users (username, email, password, first_name, last_name, enabled) VALUES 
('admin', 'admin@segular.com', '$2a$10$ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789ABCDEFGHIJK', 'Admin', 'System', TRUE),
('user', 'user@segular.com', '$2a$10$ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789ABCDEFGHIJK', 'John', 'Doe', TRUE);

-- Attribution des rôles aux utilisateurs
INSERT INTO user_roles (user_id, role_id) VALUES 
(1, 1), -- admin a ROLE_ADMIN
(1, 2), -- admin a ROLE_USER
(2, 2); -- user a ROLE_USER