-- liquibase formatted sql logicalFilePath:db/changelog/migrations/20250813_2_create-customers-table.sql
-- changeset mbeentjes:20250813_2_create-customers-table

create table customers
(
    id           bigint generated always as IDENTITY PRIMARY KEY,
    name         VARCHAR(255) not null,
    address      VARCHAR(255) not null,
    house_number INT          not null,
    postal_code  VARCHAR(255) not null,
    city         VARCHAR(255) not null,
    email        VARCHAR(255) not null,
    phone_number VARCHAR(255) not null
);
