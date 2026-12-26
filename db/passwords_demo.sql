-- Tablas de ejemplo para revisar como se guardan las contrasenas.
-- Personas y contrasenas inventadas: ana y luis usan Verano2026, marta usa hola y admin usa admin123.
-- Crea su propia base, passwords_demo, y si ya existe la vuelve a crear. No toca la base springsecurity del curso.

DROP DATABASE IF EXISTS passwords_demo;
CREATE DATABASE passwords_demo;
USE passwords_demo;

-- MALA 1. Texto plano. Quien abre la tabla ya entro a todas las cuentas.
CREATE TABLE mala_1_texto_plano (
  id INT PRIMARY KEY,
  correo VARCHAR(100) NOT NULL,
  contrasena VARCHAR(255) NOT NULL
);
INSERT INTO mala_1_texto_plano (id, correo, contrasena) VALUES
  (1, 'ana@ejemplo.mx', 'Verano2026'),
  (2, 'luis@ejemplo.mx', 'Verano2026'),
  (3, 'marta@ejemplo.mx', 'hola'),
  (4, 'admin@ejemplo.mx', 'admin123');

-- MALA 2. Base64. No es proteccion, es otra forma de escribir lo mismo.
-- Pruebalo: SELECT correo, FROM_BASE64(contrasena) FROM mala_2_base64;
CREATE TABLE mala_2_base64 (
  id INT PRIMARY KEY,
  correo VARCHAR(100) NOT NULL,
  contrasena VARCHAR(255) NOT NULL
);
INSERT INTO mala_2_base64 (id, correo, contrasena) VALUES
  (1, 'ana@ejemplo.mx', 'VmVyYW5vMjAyNg=='),
  (2, 'luis@ejemplo.mx', 'VmVyYW5vMjAyNg=='),
  (3, 'marta@ejemplo.mx', 'aG9sYQ=='),
  (4, 'admin@ejemplo.mx', 'YWRtaW4xMjM=');

-- MALA 3. Cifrada con AES y la llave en la misma base. Quien se lleva la base se lleva la llave.
-- Pruebalo: SELECT correo, AES_DECRYPT(FROM_BASE64(contrasena), (SELECT llave FROM mala_3_llave)) FROM mala_3_cifrada;
CREATE TABLE mala_3_llave (llave VARCHAR(16) NOT NULL);
INSERT INTO mala_3_llave (llave) VALUES ('llave-de-ejemplo');
CREATE TABLE mala_3_cifrada (
  id INT PRIMARY KEY,
  correo VARCHAR(100) NOT NULL,
  contrasena VARCHAR(255) NOT NULL
);
INSERT INTO mala_3_cifrada (id, correo, contrasena) VALUES
  (1, 'ana@ejemplo.mx', 'BTCN+NRRN/KcmYCSuuCLMQ=='),
  (2, 'luis@ejemplo.mx', 'BTCN+NRRN/KcmYCSuuCLMQ=='),
  (3, 'marta@ejemplo.mx', 'l9miMM1wuZ0GY17FPyEtEQ=='),
  (4, 'admin@ejemplo.mx', 'eRXOuBhJPypzDwIx89/dfQ==');

-- MALA 4. MD5 sin sal. Ana y Luis se ven iguales. Copia un hash en un buscador y aparece la contrasena.
CREATE TABLE mala_4_md5 (
  id INT PRIMARY KEY,
  correo VARCHAR(100) NOT NULL,
  contrasena VARCHAR(255) NOT NULL
);
INSERT INTO mala_4_md5 (id, correo, contrasena) VALUES
  (1, 'ana@ejemplo.mx', 'a7b173584e29b29ef56c1fdf1a6f8fd6'),
  (2, 'luis@ejemplo.mx', 'a7b173584e29b29ef56c1fdf1a6f8fd6'),
  (3, 'marta@ejemplo.mx', '4d186321c1a7f0f354b297e8914ab240'),
  (4, 'admin@ejemplo.mx', '0192023a7bbd73250516f069df18b500');

-- MALA 5. SHA-256 con la misma sal para todos ('UNAM'). Ana y Luis siguen iguales, y es muy rapido de probar.
CREATE TABLE mala_5_sal_fija (
  id INT PRIMARY KEY,
  correo VARCHAR(100) NOT NULL,
  contrasena VARCHAR(255) NOT NULL
);
INSERT INTO mala_5_sal_fija (id, correo, contrasena) VALUES
  (1, 'ana@ejemplo.mx', '1e822539f0e424f7634efc1b41997f942ff18c8dbde53eca448b049860ebe774'),
  (2, 'luis@ejemplo.mx', '1e822539f0e424f7634efc1b41997f942ff18c8dbde53eca448b049860ebe774'),
  (3, 'marta@ejemplo.mx', '8fa03b206827880d83a954a519e7e00f6d61c2fdbeb7b4f53d1fb184ae70fb9d'),
  (4, 'admin@ejemplo.mx', '669ce27aa9b6ee851cd831cd941e18bf563a9e49033e7ffc437eeb8ac2e2b8bb');

-- MALA 6. Columna corta. bcrypt mide 60 y aqui solo caben 50: el hash quedo cortado y nadie puede entrar.
CREATE TABLE mala_6_columna_corta (
  id INT PRIMARY KEY,
  correo VARCHAR(100) NOT NULL,
  contrasena VARCHAR(50) NOT NULL
);
INSERT INTO mala_6_columna_corta (id, correo, contrasena) VALUES
  (1, 'ana@ejemplo.mx', '$2a$11$l1khO3ff51cLrw97MdGXnOFe1iBLfUGeD/hLSUH7EMq'),
  (2, 'luis@ejemplo.mx', '$2a$11$MGULfORVxxYb419kL3FpaOHm85UwIFTP5DJifDbQ63o'),
  (3, 'marta@ejemplo.mx', '$2a$11$U8CxK4sVmSK5sI9aOIZKjuY/mlBztzZ1PvFsVXyxlQb'),
  (4, 'admin@ejemplo.mx', '$2a$11$hHuuMK8GuvRHd181AYFekOYLCqlSZY9nV6Qh0zUeooE');

-- MALA 7. bcrypt con costo 4. El algoritmo es bueno, pero el costo es el minimo: se prueba 128 veces mas rapido que con 11.
CREATE TABLE mala_7_costo_bajo (
  id INT PRIMARY KEY,
  correo VARCHAR(100) NOT NULL,
  contrasena VARCHAR(255) NOT NULL
);
INSERT INTO mala_7_costo_bajo (id, correo, contrasena) VALUES
  (1, 'ana@ejemplo.mx', '$2a$04$yybfJv8F/LckDajqdQQn2uXLAphvD8.annW0yqS..Lal9jno.Klym'),
  (2, 'luis@ejemplo.mx', '$2a$04$8hYtgbYGwT5QlYmCA7is6uGVjp9xckxJeUzDcqhnEJN9T8zhBo8pK'),
  (3, 'marta@ejemplo.mx', '$2a$04$PQcYFDQ9nMDCRTE7CvaL4exqonU6/agYp4/h4/9k1RgI9tX7tORam'),
  (4, 'admin@ejemplo.mx', '$2a$04$HpYyy8WdKaz1wQosOW6SNOz055daAjM/PejMBegx6O5Cx3Q8i/.XK');

-- BUENA 1. bcrypt con costo medido. Ana y Luis ya no se parecen: cada hash trae su sal.
CREATE TABLE buena_1_bcrypt (
  id INT PRIMARY KEY,
  correo VARCHAR(100) NOT NULL,
  contrasena VARCHAR(255) NOT NULL
);
INSERT INTO buena_1_bcrypt (id, correo, contrasena) VALUES
  (1, 'ana@ejemplo.mx', '$2a$11$iRXgaEScC6NaKqLxys2hBOcKc8mnonH6L6Fj6Rr/wZZd2dMrGcLyW'),
  (2, 'luis@ejemplo.mx', '$2a$11$xYLzpDjb0drizlRA8tj/OuGaddzXFRj2xZanI/v7KkJP0/uyNbpAu'),
  (3, 'marta@ejemplo.mx', '$2a$11$dpBZgo3wf7J1oY0OZYCaZuKZZDe94Ed1avw4s5ywRgmUdARCcrMP.'),
  (4, 'admin@ejemplo.mx', '$2a$11$k82QBxknROqWPElALAEkEOCROoqK66RoW2T/aAswlX3elaLQ/808O');

-- BUENA 2. Con prefijo. Cada fila dice que algoritmo la hizo, y pueden convivir varios.
CREATE TABLE buena_2_con_prefijo (
  id INT PRIMARY KEY,
  correo VARCHAR(100) NOT NULL,
  contrasena VARCHAR(255) NOT NULL
);
INSERT INTO buena_2_con_prefijo (id, correo, contrasena) VALUES
  (1, 'ana@ejemplo.mx', '{bcrypt}$2a$11$p0lzRJsHqSj9PmS.Dl57V.XR/d51hmB9LehAv62fMEzeyzm/IRyHu'),
  (2, 'luis@ejemplo.mx', '{argon2}$argon2id$v=19$m=19456,t=2,p=1$6z1LzUbmpQjaO8BsQr4dgA$IFFDkisfS45nW65eq9OftQzWVT03AljTe4CRm35q8KU'),
  (3, 'marta@ejemplo.mx', '{pbkdf2}a753c5b07937ada5f1134da5b944507e89bbd6b04fb31fc59f1082676d39da68c0cb6db5955ce89aed006d9c8b13ad9c'),
  (4, 'admin@ejemplo.mx', '{scrypt}$110801$QGmKwnJQp1AtEMD/9foGNw==$plAljfvLbtjWFp8tg4uNdZ+ynFUl/6jl3baB/f2WMYo=');

-- BUENA 3. A media migracion. Ana y Marta ya entraron y tienen bcrypt. Luis y admin siguen en MD5 hasta que entren.
-- Cuantos faltan: SELECT COUNT(*) FROM buena_3_migracion WHERE contrasena NOT LIKE '{bcrypt}%';
CREATE TABLE buena_3_migracion (
  id INT PRIMARY KEY,
  correo VARCHAR(100) NOT NULL,
  contrasena VARCHAR(255) NOT NULL,
  migrada_en DATETIME NULL
);
INSERT INTO buena_3_migracion (id, correo, contrasena, migrada_en) VALUES
  (1, 'ana@ejemplo.mx', '{bcrypt}$2a$11$DBfacCBVokrJD1dKKlQiMOh0dMyrFIExqL4onfYsG6jxm4CnDcp42', '2026-12-01 09:00:00'),
  (2, 'luis@ejemplo.mx', 'a7b173584e29b29ef56c1fdf1a6f8fd6', NULL),
  (3, 'marta@ejemplo.mx', '{bcrypt}$2a$11$M5Hq7T5.ZqlArppvTpa0iegbrcs.p/l7QfH/KUhd33SCaS6OYmPOa', '2026-12-01 09:00:00'),
  (4, 'admin@ejemplo.mx', '0192023a7bbd73250516f069df18b500', NULL);

-- BUENA 4. bcrypt con pepper. El pepper no esta en la base: vive en una variable de entorno.
-- La version dice con cual se hizo, por si un dia hay que cambiarlo. Ver PepperPasswordEncoder.
CREATE TABLE buena_4_pepper (
  id INT PRIMARY KEY,
  correo VARCHAR(100) NOT NULL,
  contrasena VARCHAR(255) NOT NULL,
  version_pepper INT NOT NULL
);
INSERT INTO buena_4_pepper (id, correo, contrasena, version_pepper) VALUES
  (1, 'ana@ejemplo.mx', '$2a$11$yfwfurbDMFIZBWH9PAubnO3T3PdkRc8qHsL1pxCt1q4.IsfIqIJuy', 1),
  (2, 'luis@ejemplo.mx', '$2a$11$iJMRYfDFlT856QSPij31CeiOronJJZiWMGrda7RHharyYW5CgRKoO', 1),
  (3, 'marta@ejemplo.mx', '$2a$11$DT6XnLOtfkFLNJGCD3NldeOTcH0zK1KRq9TeyYeyovfrohp.rjMc2', 1),
  (4, 'admin@ejemplo.mx', '$2a$11$ddFFN6wSLwBIhfpQnQdZNuyA4xC5NGa7q74mohf.bUhzYGT0.MN6O', 1);

-- BUENA 5. Con lo que la rodea: cuando cambio, si debe cambiarla, intentos fallidos y bloqueo temporal.
CREATE TABLE buena_5_completa (
  id INT PRIMARY KEY,
  correo VARCHAR(100) NOT NULL,
  contrasena VARCHAR(255) NOT NULL,
  cambiada_en DATETIME NOT NULL,
  debe_cambiar BOOLEAN NOT NULL,
  intentos_fallidos INT NOT NULL,
  bloqueada_hasta DATETIME NULL
);
INSERT INTO buena_5_completa (id, correo, contrasena, cambiada_en, debe_cambiar, intentos_fallidos, bloqueada_hasta) VALUES
  (1, 'ana@ejemplo.mx', '{bcrypt}$2a$11$JYe.2Ta9w3Dxugsjo0.3Xu/PLw7V0Yu/uSO2B8vGBeHX/qpzSMHGG', '2026-11-03 10:00:00', FALSE, 0, NULL),
  (2, 'luis@ejemplo.mx', '{bcrypt}$2a$11$qapXE/1.W2tNI0lbH/ZHB.OY523fdgC6pjj4mXhJKh4vq/49kx2cG', '2026-10-20 18:30:00', FALSE, 2, NULL),
  (3, 'marta@ejemplo.mx', '{bcrypt}$2a$11$1dfxC7HQpgNC29YMazWozOc68dg2RnH8SaunCVGKqoeavdWHPCNlq', '2026-12-05 08:15:00', TRUE, 0, NULL),
  (4, 'admin@ejemplo.mx', '{bcrypt}$2a$11$nJCY00QTTqHwhOMhsK39J..Mw77XIACgUa7Kpiw3jkI.yhLpo/m0m', '2026-12-01 12:00:00', FALSE, 5, '2026-12-26 18:00:00');
