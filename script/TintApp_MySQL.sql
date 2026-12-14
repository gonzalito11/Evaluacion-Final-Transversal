CREATE DATABASE IF NOT EXISTS tintapp_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE tintapp_db;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS tatuaje_cover_up;
DROP TABLE IF EXISTS tatuaje_caricatura;
DROP TABLE IF EXISTS tatuaje_realista;
DROP TABLE IF EXISTS tatuaje;
DROP TABLE IF EXISTS cliente;
SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE cliente (
                         rut_cliente VARCHAR(20) PRIMARY KEY,
                         nombre VARCHAR(80) NOT NULL,
                         apellido VARCHAR(80) NOT NULL,
                         nombre_completo VARCHAR(165) NOT NULL,
                         telefono VARCHAR(20) NOT NULL,
                         correo VARCHAR(120) NOT NULL,
                         fecha_registro DATE NOT NULL
) ENGINE=InnoDB;

CREATE TABLE tatuaje (
                         id_tatuaje VARCHAR(20) PRIMARY KEY,
                         rut_cliente VARCHAR(20) NOT NULL,
                         tipo_tatuaje VARCHAR(20) NOT NULL,
                         descripcion VARCHAR(250) NOT NULL,
                         zona_corporal VARCHAR(100) NOT NULL,
                         fecha_registro DATE NOT NULL,
                         tamano VARCHAR(20) NOT NULL,
                         recargo_tamano INT NOT NULL DEFAULT 0,
                         con_color TINYINT(1) NOT NULL DEFAULT 0,
                         recargo_color INT NOT NULL DEFAULT 0,
                         sesiones_estimadas INT NOT NULL DEFAULT 1,
                         sesiones_realizadas INT NOT NULL DEFAULT 0,
                         recargo_sesiones INT NOT NULL DEFAULT 0,
                         necesita_otra_sesion TINYINT(1) NOT NULL DEFAULT 0,
                         estado INT NOT NULL DEFAULT 0,
                         CONSTRAINT chk_tamano_valido CHECK (tamano IN ('Pequeño', 'Mediano', 'Grande')),
                         CONSTRAINT chk_recargos_comunes CHECK (
                             recargo_tamano >= 0 AND recargo_color >= 0 AND recargo_sesiones >= 0
                             ),
                         CONSTRAINT chk_sesiones_validas CHECK (
                             sesiones_estimadas >= 1 AND sesiones_realizadas >= 0
                             ),
                         CONSTRAINT chk_estado_tatuaje CHECK (estado BETWEEN 0 AND 4),
                         CONSTRAINT fk_tatuaje_cliente_rut FOREIGN KEY (rut_cliente)
                             REFERENCES cliente (rut_cliente)
                             ON UPDATE CASCADE
                             ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE tatuaje_realista (
                                  id_tatuaje VARCHAR(20) PRIMARY KEY,
                                  nivel_realismo INT NOT NULL,
                                  tipo_referencia VARCHAR(30) NOT NULL,
                                  recargo_realismo INT NOT NULL DEFAULT 0,
                                  CONSTRAINT chk_nivel_realismo CHECK (nivel_realismo BETWEEN 1 AND 3),
                                  CONSTRAINT chk_recargo_realismo CHECK (recargo_realismo >= 0),
                                  CONSTRAINT fk_realista_tatuaje FOREIGN KEY (id_tatuaje)
                                      REFERENCES tatuaje (id_tatuaje)
                                      ON UPDATE CASCADE
                                      ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE tatuaje_caricatura (
                                    id_tatuaje VARCHAR(20) PRIMARY KEY,
                                    diseno_personalizado TINYINT(1) NOT NULL DEFAULT 0,
                                    estilo_caricatura VARCHAR(20) NOT NULL,
                                    recargo_diseno INT NOT NULL DEFAULT 0,
                                    CONSTRAINT chk_estilo_caricatura CHECK (estilo_caricatura IN ('Anime', 'Cartoon', 'Cómic')),
                                    CONSTRAINT chk_recargo_diseno CHECK (recargo_diseno >= 0),
                                    CONSTRAINT fk_caricatura_tatuaje FOREIGN KEY (id_tatuaje)
                                        REFERENCES tatuaje (id_tatuaje)
                                        ON UPDATE CASCADE
                                        ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE tatuaje_cover_up (
                                  id_tatuaje VARCHAR(20) PRIMARY KEY,
                                  tatuaje_por_cubrir VARCHAR(250) NOT NULL,
                                  requiere_aclarado TINYINT(1) NOT NULL DEFAULT 0,
                                  precio_aclarado INT NOT NULL DEFAULT 0,
                                  dificultad_cobertura INT NOT NULL DEFAULT 1,
                                  CONSTRAINT chk_precio_aclarado CHECK (precio_aclarado >= 0),
                                  CONSTRAINT chk_dificultad_cobertura CHECK (dificultad_cobertura BETWEEN 1 AND 3),
                                  CONSTRAINT fk_coverup_tatuaje FOREIGN KEY (id_tatuaje)
                                      REFERENCES tatuaje (id_tatuaje)
                                      ON UPDATE CASCADE
                                      ON DELETE CASCADE
) ENGINE=InnoDB;
