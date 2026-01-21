CREATE DATABASE IF NOT EXISTS worldmap CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE worldmap;

CREATE TABLE IF NOT EXISTS users (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(50) NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL,
  home_country CHAR(2) NULL,
  theme_color CHAR(7) NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS pins (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  country_code CHAR(2) NOT NULL,
  status VARCHAR(10) NOT NULL,
  priority VARCHAR(10) NOT NULL,
  notes VARCHAR(500) NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_pins_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
  CONSTRAINT uq_pins_user_country UNIQUE (user_id, country_code),
  INDEX idx_pins_country_code (country_code),
  INDEX idx_pins_user_id (user_id)
) ENGINE=InnoDB;