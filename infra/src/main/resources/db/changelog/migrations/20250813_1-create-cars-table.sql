-- liquibase formatted sql logicalFilePath:db/changelog/migrations/20250813_1-create-cars-table.sql
-- changeset mbeentjes:20250813_1-create-cars-table

create table cars
(
    id              bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    make            VARCHAR(255)     not null,
    model           VARCHAR(255)     not null,
    version         VARCHAR(255)     not null,
    number_of_doors INT              not null,
    co2_emission    INT              null default null,
    gross_price     DOUBLE PRECISION not null,
    nett_price      DOUBLE PRECISION not null,
    horse_power     INT              not null
);
