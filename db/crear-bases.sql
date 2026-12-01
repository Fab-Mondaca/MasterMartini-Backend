
CREATE DATABASE IF NOT EXISTS mm_usuarios   CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
CREATE DATABASE IF NOT EXISTS mm_contenidos CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
CREATE DATABASE IF NOT EXISTS mm_guardados  CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
CREATE DATABASE IF NOT EXISTS mm_intereses  CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

CREATE USER IF NOT EXISTS 'mm_usuarios'@'localhost'   IDENTIFIED BY 'CLAVE_usuarios';
CREATE USER IF NOT EXISTS 'mm_contenidos'@'localhost' IDENTIFIED BY 'CLAVE_contenidos';
CREATE USER IF NOT EXISTS 'mm_guardados'@'localhost'  IDENTIFIED BY 'CLAVE_guardados';
CREATE USER IF NOT EXISTS 'mm_intereses'@'localhost'  IDENTIFIED BY 'CLAVE_intereses';

GRANT ALL PRIVILEGES ON mm_usuarios.*   TO 'mm_usuarios'@'localhost';
GRANT ALL PRIVILEGES ON mm_contenidos.* TO 'mm_contenidos'@'localhost';
GRANT ALL PRIVILEGES ON mm_guardados.*  TO 'mm_guardados'@'localhost';
GRANT ALL PRIVILEGES ON mm_intereses.*  TO 'mm_intereses'@'localhost';
FLUSH PRIVILEGES;

SHOW DATABASES LIKE 'mm_%';
SELECT user, host FROM mysql.user WHERE user LIKE 'mm_%';

