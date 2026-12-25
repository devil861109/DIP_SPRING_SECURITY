-- Base de datos del curso (pasos 6 en adelante).
-- Ejecutar una vez:  mariadb -u root -p < db/springsecurity.sql
CREATE DATABASE IF NOT EXISTS springsecurity CHARACTER SET utf8mb4;
USE springsecurity;

CREATE TABLE IF NOT EXISTS sec_role (
  usr_id            BIGINT      NOT NULL AUTO_INCREMENT PRIMARY KEY,
  usr_role_name     VARCHAR(30) NOT NULL,
  usr_id_status     INT         NOT NULL,
  usr_created_by    BIGINT      NOT NULL,
  usr_created_date  TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
  usr_modified_by   BIGINT      NOT NULL,
  usr_modified_date TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS sec_user (
  use_id            BIGINT      NOT NULL AUTO_INCREMENT PRIMARY KEY,
  use_first_name    VARCHAR(20) NOT NULL,
  use_last_name     VARCHAR(20) NOT NULL,
  use_email         VARCHAR(45) NOT NULL UNIQUE,
  use_passwd        VARCHAR(64) NOT NULL,
  use_id_status     INT         NOT NULL,
  use_created_by    BIGINT      NOT NULL,
  use_created_date  TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
  use_modified_by   BIGINT      NOT NULL,
  use_modified_date TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS sec_user_role_relation (
  urr_id_user      BIGINT NOT NULL,
  urr_id_user_role BIGINT NOT NULL,
  PRIMARY KEY (urr_id_user, urr_id_user_role),
  FOREIGN KEY (urr_id_user)      REFERENCES sec_user (use_id),
  FOREIGN KEY (urr_id_user_role) REFERENCES sec_role (usr_id)
);

-- El registro de usuarios asigna el rol con id 1, por eso USER va primero.
INSERT IGNORE INTO sec_role (usr_id, usr_role_name, usr_id_status, usr_created_by, usr_modified_by) VALUES
  (1, 'USER', 1, 1, 1),
  (2, 'ADMIN', 1, 1, 1);

-- Usuarios de practica. Contrasenas: "user" y "admin".
INSERT IGNORE INTO sec_user (use_id, use_first_name, use_last_name, use_email, use_passwd, use_id_status, use_created_by, use_modified_by) VALUES
  (1, 'Usuario', 'Curso', 'user@unam.mx',  '$2a$11$XZ7CiY9QZJw3hgwLfHC82u138L7DTtiYrDaYm1syzUsiVkA7pLoU6', 1, 1, 1),
  (2, 'Admin',   'Curso', 'admin@unam.mx', '$2a$11$J/wCyWmK/dBjoW1fwZhGie56Z13AGEfm6Rp/LLWa3/mj0.jLCxBH6', 1, 1, 1);

INSERT IGNORE INTO sec_user_role_relation (urr_id_user, urr_id_user_role) VALUES (1, 1), (2, 2);
