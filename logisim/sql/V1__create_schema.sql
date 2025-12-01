-- Flyway migration: V1__create_schema.sql

CREATE TABLE IF NOT EXISTS projects (
    id bigserial PRIMARY KEY,
    name varchar(255) NOT NULL,
    created_at timestamptz DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS circuits (
    id bigserial PRIMARY KEY,
    project_id bigint NOT NULL REFERENCES projects (id) ON DELETE CASCADE,
    name varchar(255) NOT NULL,
    data text,
    created_at timestamptz DEFAULT NOW()
);
