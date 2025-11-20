-- 01-init-schemas.sql
-- Script de inicialización: crea los schemas requeridos por los microservicios

CREATE SCHEMA IF NOT EXISTS clientes;
CREATE SCHEMA IF NOT EXISTS camiones;
CREATE SCHEMA IF NOT EXISTS contenedores;
CREATE SCHEMA IF NOT EXISTS rutas;

-- Opcional: crear extensiones útiles si faltan (puede comentarse si no se desea)
-- CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
