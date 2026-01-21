CREATE DATABASE IF NOT EXISTS worldmap CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

CREATE USER IF NOT EXISTS 'worldmap_user'@'%' IDENTIFIED BY 'worldmap_pass';

GRANT ALL PRIVILEGES ON worldmap.* TO 'worldmap_user'@'%';

FLUSH PRIVILEGES;