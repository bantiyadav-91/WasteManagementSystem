-- Waste Management System
-- Database: waste_management_db
-- Academic sample for a BCA final-year project.
-- People, phone numbers and the town of Greenfield are fictitious.
-- Passwords are stored as SHA-256 hashes of the prefix
-- WMS-ACADEMIC-SALT-v1: followed by the password.
-- Sample logins (also printed in the user manual):
--   admin / Admin@123       role Admin    status Active
--   staff / Staff@123       role Staff    status Active
--   inspector / Inspect@123 role Staff    status Inactive

CREATE DATABASE IF NOT EXISTS waste_management_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE waste_management_db;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS waste_collections;
DROP TABLE IF EXISTS collection_areas;
DROP TABLE IF EXISTS waste_categories;
DROP TABLE IF EXISTS users;
SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE users (
    user_id INT NOT NULL AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL,
    password_hash CHAR(64) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    role ENUM('Admin', 'Staff') NOT NULL,
    status ENUM('Active', 'Inactive') NOT NULL DEFAULT 'Active',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (user_id),
    UNIQUE KEY uq_users_username (username)
) ENGINE=InnoDB;

CREATE TABLE waste_categories (
    category_id INT NOT NULL AUTO_INCREMENT,
    category_name VARCHAR(80) NOT NULL,
    description VARCHAR(255) NULL,
    waste_type ENUM('Biodegradable', 'Non-Biodegradable', 'Hazardous', 'Mixed') NOT NULL,
    recycling_status ENUM('Recyclable', 'Partially Recyclable', 'Non-Recyclable') NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (category_id),
    UNIQUE KEY uq_category_name (category_name)
) ENGINE=InnoDB;

CREATE TABLE collection_areas (
    area_id INT NOT NULL AUTO_INCREMENT,
    area_name VARCHAR(100) NOT NULL,
    location VARCHAR(150) NOT NULL,
    ward_number VARCHAR(20) NOT NULL,
    responsible_person VARCHAR(100) NOT NULL,
    contact_number VARCHAR(15) NOT NULL,
    status ENUM('Active', 'Inactive') NOT NULL DEFAULT 'Active',
    PRIMARY KEY (area_id),
    KEY idx_area_name (area_name)
) ENGINE=InnoDB;

CREATE TABLE waste_collections (
    collection_id INT NOT NULL AUTO_INCREMENT,
    collection_date DATE NOT NULL,
    area_id INT NOT NULL,
    category_id INT NOT NULL,
    quantity_kg DECIMAL(10,2) NOT NULL,
    collector_name VARCHAR(100) NOT NULL,
    collection_status ENUM('Pending', 'Collected', 'Processed') NOT NULL,
    remarks VARCHAR(255) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (collection_id),
    KEY idx_collections_date (collection_date),
    KEY idx_collections_status (collection_status),
    CONSTRAINT fk_collections_area
        FOREIGN KEY (area_id) REFERENCES collection_areas (area_id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_collections_category
        FOREIGN KEY (category_id) REFERENCES waste_categories (category_id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT chk_quantity_positive CHECK (quantity_kg > 0)
) ENGINE=InnoDB;

INSERT INTO users (username, password_hash, full_name, role, status, created_at) VALUES
('admin', 'de828849b9a47f5461b1f1a9a4ac4ad5f738867833a4d911a8974f0a198ec786', 'System Administrator', 'Admin', 'Active', '2026-04-15 09:00:00'),
('staff', 'f95d2bdf9a5b84c576e05eaddb1b5f40d8394b6b2aae4a5c1d0e54b7697056bc', 'Collection Supervisor', 'Staff', 'Active', '2026-04-15 09:00:00'),
('inspector', 'cc03d3fe02cf4fb2ab311cdc8c64909f5163e6ffbc02d07a5e7a706f16be7d63', 'Field Inspector', 'Staff', 'Inactive', '2026-04-15 09:00:00');

INSERT INTO waste_categories (category_id, category_name, description, waste_type, recycling_status) VALUES
(1, 'Organic Waste', 'Food scraps, garden waste and other biodegradable matter sent for composting.', 'Biodegradable', 'Recyclable'),
(2, 'Plastic Waste', 'Bottles, bags and packaging plastic separated for partial recycling.', 'Non-Biodegradable', 'Partially Recyclable'),
(3, 'Paper Waste', 'Newspapers, cartons and office paper collected in dry form.', 'Biodegradable', 'Recyclable'),
(4, 'Glass Waste', 'Bottles and broken glass stored separately for recycling.', 'Non-Biodegradable', 'Recyclable'),
(5, 'Metal Waste', 'Cans, foil and small scrap metal sent to a recycler.', 'Non-Biodegradable', 'Recyclable'),
(6, 'Electronic Waste', 'Small discarded electrical items held for authorised e-waste handling.', 'Hazardous', 'Partially Recyclable'),
(7, 'Hazardous Waste', 'Household hazardous items such as paint cans and used batteries.', 'Hazardous', 'Non-Recyclable'),
(8, 'General Waste', 'Mixed residual waste that remains after segregation.', 'Mixed', 'Non-Recyclable');

INSERT INTO collection_areas (area_id, area_name, location, ward_number, responsible_person, contact_number, status) VALUES
(1, 'Ward 1', 'Gandhi Nagar', '1', 'Ramesh Kumar', '9876500101', 'Active'),
(2, 'Ward 2', 'Shastri Colony', '2', 'Sunita Devi', '9876500102', 'Active'),
(3, 'Ward 3', 'Nehru Park Road', '3', 'Amit Singh', '9876500103', 'Active'),
(4, 'Residential Area A', 'Green Valley', '4', 'Priya Sharma', '9876500104', 'Active'),
(5, 'Market Area', 'Central Market', '5', 'Vijay Yadav', '9876500105', 'Active'),
(6, 'Commercial Area', 'Station Road', '6', 'Neha Gupta', '9876500106', 'Active');

INSERT INTO waste_collections (collection_date, area_id, category_id, quantity_kg, collector_name, collection_status, remarks) VALUES
('2026-05-04', 1, 1, 229.00, 'Imran Sheikh', 'Processed', 'Wet waste sent for composting'),
('2026-05-08', 2, 1, 207.00, 'Geeta Kumari', 'Processed', 'Wet waste sent for composting'),
('2026-05-12', 3, 8, 171.00, 'Prakash Oraon', 'Processed', 'Residual waste weighed at the ward office'),
('2026-05-16', 4, 1, 193.00, 'Suman Toppo', 'Processed', 'Wet waste sent for composting'),
('2026-05-20', 5, 1, 243.00, 'Abdul Qadir', 'Processed', 'Wet waste sent for composting'),
('2026-05-24', 6, 3, 157.00, 'Lalita Bai', 'Processed', 'Paper kept dry and bundled'),
('2026-06-04', 1, 8, 257.00, 'Imran Sheikh', 'Processed', 'Residual waste weighed at the ward office'),
('2026-06-08', 2, 2, 233.00, 'Geeta Kumari', 'Processed', 'Dry plastic separated for recycling'),
('2026-06-12', 3, 1, 193.00, 'Prakash Oraon', 'Processed', 'Wet waste sent for composting'),
('2026-06-16', 4, 8, 217.00, 'Suman Toppo', 'Processed', 'Residual waste weighed at the ward office'),
('2026-06-20', 5, 2, 273.00, 'Abdul Qadir', 'Processed', 'Dry plastic separated for recycling'),
('2026-06-24', 6, 2, 177.00, 'Lalita Bai', 'Processed', 'Dry plastic separated for recycling'),
('2026-07-04', 1, 2, 286.00, 'Imran Sheikh', 'Collected', 'Dry plastic separated for recycling'),
('2026-07-08', 2, 6, 7.00, 'Geeta Kumari', 'Collected', 'E-waste held for authorised pickup'),
('2026-07-08', 2, 8, 252.00, 'Prakash Oraon', 'Collected', 'Residual waste weighed at the ward office'),
('2026-07-12', 3, 2, 214.00, 'Suman Toppo', 'Collected', 'Dry plastic separated for recycling'),
('2026-07-16', 4, 3, 241.00, 'Abdul Qadir', 'Collected', 'Paper kept dry and bundled'),
('2026-07-20', 5, 8, 204.00, 'Lalita Bai', 'Collected', 'Residual waste weighed at the ward office'),
('2026-07-20', 5, 4, 100.00, 'Imran Sheikh', 'Collected', 'Glass stored in a separate bin'),
('2026-07-24', 6, 8, 196.00, 'Geeta Kumari', 'Collected', 'Residual waste weighed at the ward office'),
('2026-08-04', 1, 6, 86.00, 'Prakash Oraon', 'Collected', 'E-waste held for authorised pickup'),
('2026-08-04', 1, 3, 158.00, 'Suman Toppo', 'Collected', 'Paper kept dry and bundled'),
('2026-08-08', 2, 5, 221.00, 'Abdul Qadir', 'Collected', 'Metal cans sent to the recycler'),
('2026-08-12', 3, 3, 183.00, 'Lalita Bai', 'Collected', 'Paper kept dry and bundled'),
('2026-08-16', 4, 1, 206.00, 'Imran Sheikh', 'Collected', 'Wet waste sent for composting'),
('2026-08-20', 5, 1, 258.00, 'Geeta Kumari', 'Collected', 'Wet waste sent for composting'),
('2026-08-24', 6, 3, 168.00, 'Prakash Oraon', 'Collected', 'Paper kept dry and bundled'),
('2026-09-04', 1, 4, 308.00, 'Suman Toppo', 'Collected', 'Glass stored in a separate bin'),
('2026-09-08', 2, 1, 107.00, 'Abdul Qadir', 'Collected', 'Wet waste sent for composting'),
('2026-09-08', 2, 3, 173.00, 'Lalita Bai', 'Collected', 'Paper kept dry and bundled'),
('2026-09-12', 3, 4, 232.00, 'Imran Sheikh', 'Collected', 'Glass stored in a separate bin'),
('2026-09-16', 4, 2, 260.00, 'Geeta Kumari', 'Collected', 'Dry plastic separated for recycling'),
('2026-09-18', 2, 7, 18.00, 'Suman Toppo', 'Pending', 'Awaiting authorised hazardous pickup'),
('2026-09-20', 5, 1, 288.00, 'Prakash Oraon', 'Collected', 'Wet waste sent for composting'),
('2026-09-20', 5, 3, 40.00, 'Suman Toppo', 'Collected', 'Paper kept dry and bundled'),
('2026-09-24', 6, 6, 212.00, 'Abdul Qadir', 'Collected', 'E-waste held for authorised pickup'),
('2026-10-04', 1, 1, 276.00, 'Lalita Bai', 'Collected', 'Wet waste sent for composting'),
('2026-10-08', 2, 1, 250.00, 'Imran Sheikh', 'Collected', 'Wet waste sent for composting'),
('2026-10-12', 3, 6, 5.00, 'Geeta Kumari', 'Collected', 'E-waste held for authorised pickup'),
('2026-10-12', 3, 7, 190.00, 'Prakash Oraon', 'Collected', 'Hazardous items stored apart from mixed waste'),
('2026-10-12', 3, 5, 12.00, 'Suman Toppo', 'Collected', 'Metal cans sent to the recycler'),
('2026-10-16', 4, 8, 233.00, 'Abdul Qadir', 'Collected', 'Residual waste weighed at the ward office'),
('2026-10-20', 5, 5, 57.00, 'Lalita Bai', 'Collected', 'Metal cans sent to the recycler'),
('2026-10-20', 5, 2, 237.00, 'Imran Sheikh', 'Collected', 'Dry plastic separated for recycling'),
('2026-10-24', 6, 5, 190.00, 'Geeta Kumari', 'Collected', 'Metal cans sent to the recycler'),
('2026-10-27', 6, 6, 22.00, 'Abdul Qadir', 'Pending', 'Stored at the ward office for e-waste day'),
('2026-10-28', 5, 2, 80.00, 'Geeta Kumari', 'Pending', 'Market closed early, partial load left'),
('2026-10-28', 1, 1, 95.00, 'Imran Sheikh', 'Pending', 'Vehicle breakdown, route rescheduled'),
('2026-10-29', 4, 3, 45.00, 'Lalita Bai', 'Pending', 'Lane blocked, collection not completed'),
('2026-10-29', 3, 8, 70.00, 'Prakash Oraon', 'Pending', 'Afternoon trip postponed because of rain'),
('2026-10-30', 2, 1, 110.00, 'Suman Toppo', 'Pending', 'Waiting for the composting vehicle'),
('2026-10-31', 5, 1, 130.00, 'Geeta Kumari', 'Pending', 'Festival-week load still at the market');

-- Useful demonstration queries
-- Dashboard kilogram total (completed records only):
-- SELECT COALESCE(SUM(quantity_kg), 0) FROM waste_collections
-- WHERE collection_status IN ('Collected', 'Processed');

